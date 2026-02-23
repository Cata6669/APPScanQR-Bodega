package com.example.qrlector;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;
import android.widget.LinearLayout;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.qrlector.database.DatabaseHelper;
import com.example.qrlector.models.Producto;
import com.google.android.material.textfield.TextInputEditText;
import java.util.List;

public class GestionProductosActivity extends AppCompatActivity {
    
    private RecyclerView recyclerView;
    private ProductosAdapter adapter;
    private DatabaseHelper db;
    private ActivityResultLauncher<Intent> escanerLauncher;
    private String codigoEscaneado = null;
    private LinearLayout emptyState;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gestion_productos);
        
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        
        db = new DatabaseHelper(this);
        
        // Configurar RecyclerView
        emptyState = findViewById(R.id.emptyStateProductos);
        recyclerView = findViewById(R.id.recyclerViewProductos);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        cargarProductos();
        
        // Configurar launcher para escaneo
        escanerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult result) {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        Intent data = result.getData();
                        if (data != null) {
                            codigoEscaneado = data.getStringExtra("codigo");
                            mostrarDialogoProducto(null, codigoEscaneado);
                        }
                    }
                }
            }
        );
        
        Button btnEscanearAgregar = findViewById(R.id.btnEscanearAgregar);
        Button btnAgregarManual = findViewById(R.id.btnAgregarManual);
        
        btnEscanearAgregar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(GestionProductosActivity.this, ActivityEscanear.class);
                escanerLauncher.launch(intent);
            }
        });
        
        btnAgregarManual.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mostrarDialogoProducto(null, null);
            }
        });
    }
    
    private void cargarProductos() {
        List<Producto> productos = db.obtenerTodosLosProductos();
        
        if (productos.isEmpty()) {
            emptyState.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            emptyState.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
        
        adapter = new ProductosAdapter(productos, new ProductosAdapter.OnProductoListener() {
            @Override
            public void onEditar(Producto producto) {
                mostrarDialogoProducto(producto, null);
            }
            
            @Override
            public void onEliminar(Producto producto) {
                new AlertDialog.Builder(GestionProductosActivity.this)
                    .setTitle("Eliminar Producto")
                    .setMessage("¿Estás seguro de eliminar " + producto.getNombre() + "?")
                    .setPositiveButton("Eliminar", (dialog, which) -> {
                        db.eliminarProducto(producto.getId());
                        Toast.makeText(GestionProductosActivity.this, 
                            getString(R.string.producto_eliminado), Toast.LENGTH_SHORT).show();
                        cargarProductos();
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
            }
        });
        recyclerView.setAdapter(adapter);
    }
    
    private void mostrarDialogoProducto(Producto producto, String codigoBarras) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_agregar_producto, null);
        
        TextInputEditText etCodigo = view.findViewById(R.id.etCodigoBarras);
        TextInputEditText etNombre = view.findViewById(R.id.etNombre);
        TextInputEditText etPrecio = view.findViewById(R.id.etPrecio);
        TextInputEditText etCantidad = view.findViewById(R.id.etCantidad);
        Button btnGuardar = view.findViewById(R.id.btnGuardar);
        Button btnCancelar = view.findViewById(R.id.btnCancelar);
        
        if (producto != null) {
            // Modo edición
            etCodigo.setText(producto.getCodigoBarras());
            etCodigo.setEnabled(false); // No permitir cambiar código
            etNombre.setText(producto.getNombre());
            etPrecio.setText(String.valueOf(producto.getPrecio()));
            etCantidad.setText(String.valueOf(producto.getCantidad()));
        } else if (codigoBarras != null) {
            // Escaneo
            etCodigo.setText(codigoBarras);
        }
        
        builder.setView(view);
        AlertDialog dialog = builder.create();
        
        btnGuardar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String codigo = etCodigo.getText().toString().trim();
                String nombre = etNombre.getText().toString().trim();
                String precioStr = etPrecio.getText().toString().trim();
                String cantidadStr = etCantidad.getText().toString().trim();
                
                if (codigo.isEmpty() || nombre.isEmpty() || precioStr.isEmpty() || cantidadStr.isEmpty()) {
                    Toast.makeText(GestionProductosActivity.this, 
                        getString(R.string.error_campos_vacios), Toast.LENGTH_SHORT).show();
                    return;
                }
                
                double precio = Double.parseDouble(precioStr);
                int cantidad = Integer.parseInt(cantidadStr);
                
                if (producto != null) {
                    // Actualizar
                    producto.setNombre(nombre);
                    producto.setPrecio(precio);
                    producto.setCantidad(cantidad);
                    db.actualizarProducto(producto);
                    Toast.makeText(GestionProductosActivity.this, 
                        getString(R.string.producto_actualizado), Toast.LENGTH_SHORT).show();
                } else {
                    // Agregar nuevo
                    if (db.existeProducto(codigo)) {
                        Toast.makeText(GestionProductosActivity.this, 
                            getString(R.string.error_codigo_duplicado), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Producto nuevoProducto = new Producto(0, codigo, nombre, precio, cantidad);
                    db.agregarProducto(nuevoProducto);
                    Toast.makeText(GestionProductosActivity.this, 
                        getString(R.string.producto_agregado), Toast.LENGTH_SHORT).show();
                }
                
                cargarProductos();
                dialog.dismiss();
            }
        });
        
        btnCancelar.setOnClickListener(v -> dialog.dismiss());
        
        dialog.show();
    }
    
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}

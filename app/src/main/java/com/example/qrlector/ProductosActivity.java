package com.example.qrlector;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.qrlector.database.DatabaseHelper;
import com.example.qrlector.models.Producto;

import java.util.List;

public class ProductosActivity extends AppCompatActivity {
    
    private DatabaseHelper db;
    private ListView lvProductos;
    private Button btnEscanearProducto, btnAgregarManual, btnVolver;
    private ArrayAdapter<Producto> adapter;
    private List<Producto> listaProductos;
    private ActivityResultLauncher<Intent> escanerLauncher;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_productos);
        
        db = new DatabaseHelper(this);
        
        lvProductos = findViewById(R.id.lvProductos);
        btnEscanearProducto = findViewById(R.id.btnEscanearProducto);
        btnAgregarManual = findViewById(R.id.btnAgregarManual);
        btnVolver = findViewById(R.id.btnVolverProductos);
        
        // Configurar el launcher para escanear
        escanerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult result) {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        Intent data = result.getData();
                        if (data != null) {
                            String codigo = data.getStringExtra("codigo");
                            procesarCodigoEscaneado(codigo);
                        }
                    }
                }
            }
        );
        
        cargarProductos();
        
        btnEscanearProducto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                escanearProducto();
            }
        });
        
        btnAgregarManual.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mostrarDialogoAgregarProducto(null);
            }
        });
        
        btnVolver.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        
        // Click largo para editar o eliminar
        lvProductos.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                Producto producto = listaProductos.get(position);
                mostrarDialogoOpciones(producto);
                return true;
            }
        });
    }
    
    private void escanearProducto() {
        Intent i = new Intent(ProductosActivity.this, ActivityEscanear.class);
        escanerLauncher.launch(i);
    }
    
    private void procesarCodigoEscaneado(String codigo) {
        // Verificar si el producto ya existe
        Producto productoExistente = db.obtenerProductoPorCodigo(codigo);
        
        if (productoExistente != null) {
            // Producto ya existe, incrementar cantidad
            db.incrementarCantidad(productoExistente.getId(), 1);
            Toast.makeText(this, "Producto agregado: " + productoExistente.getNombre() + 
                          " (Cantidad: " + (productoExistente.getCantidad() + 1) + ")", 
                          Toast.LENGTH_SHORT).show();
            cargarProductos();
        } else {
            // Producto nuevo, pedir información
            mostrarDialogoAgregarProducto(codigo);
        }
    }
    
    private void mostrarDialogoAgregarProducto(final String codigoBarras) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_producto, null);
        
        final EditText etCodigoBarras = dialogView.findViewById(R.id.etCodigoBarras);
        final EditText etNombre = dialogView.findViewById(R.id.etNombreProducto);
        final EditText etPrecio = dialogView.findViewById(R.id.etPrecioProducto);
        final EditText etCantidad = dialogView.findViewById(R.id.etCantidadProducto);
        
        if (codigoBarras != null && !codigoBarras.isEmpty()) {
            etCodigoBarras.setText(codigoBarras);
            etCodigoBarras.setEnabled(false);
        }
        
        builder.setView(dialogView)
                .setTitle("Nuevo Producto")
                .setPositiveButton("Guardar", (dialog, which) -> {
                    String codigo = etCodigoBarras.getText().toString().trim();
                    String nombre = etNombre.getText().toString().trim();
                    String precioStr = etPrecio.getText().toString().trim();
                    String cantidadStr = etCantidad.getText().toString().trim();
                    
                    if (codigo.isEmpty() || nombre.isEmpty() || precioStr.isEmpty() || cantidadStr.isEmpty()) {
                        Toast.makeText(this, "Complete todos los campos", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    
                    double precio = Double.parseDouble(precioStr);
                    int cantidad = Integer.parseInt(cantidadStr);
                    
                    Producto nuevoProducto = new Producto(codigo, nombre, precio, cantidad);
                    long resultado = db.agregarProducto(nuevoProducto);
                    
                    if (resultado != -1) {
                        Toast.makeText(this, "Producto guardado exitosamente", Toast.LENGTH_SHORT).show();
                        cargarProductos();
                    } else {
                        Toast.makeText(this, "Error: El código de barras ya existe", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
    
    private void mostrarDialogoOpciones(final Producto producto) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(producto.getNombre())
                .setItems(new String[]{"Editar", "Eliminar"}, (dialog, which) -> {
                    if (which == 0) {
                        mostrarDialogoEditarProducto(producto);
                    } else {
                        confirmarEliminar(producto);
                    }
                })
                .show();
    }
    
    private void mostrarDialogoEditarProducto(final Producto producto) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_producto, null);
        
        final EditText etCodigoBarras = dialogView.findViewById(R.id.etCodigoBarras);
        final EditText etNombre = dialogView.findViewById(R.id.etNombreProducto);
        final EditText etPrecio = dialogView.findViewById(R.id.etPrecioProducto);
        final EditText etCantidad = dialogView.findViewById(R.id.etCantidadProducto);
        
        etCodigoBarras.setText(producto.getCodigoBarras());
        etCodigoBarras.setEnabled(false);
        etNombre.setText(producto.getNombre());
        etPrecio.setText(String.valueOf(producto.getPrecio()));
        etCantidad.setText(String.valueOf(producto.getCantidad()));
        
        builder.setView(dialogView)
                .setTitle("Editar Producto")
                .setPositiveButton("Actualizar", (dialog, which) -> {
                    String nombre = etNombre.getText().toString().trim();
                    String precioStr = etPrecio.getText().toString().trim();
                    String cantidadStr = etCantidad.getText().toString().trim();
                    
                    if (nombre.isEmpty() || precioStr.isEmpty() || cantidadStr.isEmpty()) {
                        Toast.makeText(this, "Complete todos los campos", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    
                    producto.setNombre(nombre);
                    producto.setPrecio(Double.parseDouble(precioStr));
                    producto.setCantidad(Integer.parseInt(cantidadStr));
                    
                    int resultado = db.actualizarProducto(producto);
                    if (resultado > 0) {
                        Toast.makeText(this, "Producto actualizado", Toast.LENGTH_SHORT).show();
                        cargarProductos();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
    
    private void confirmarEliminar(final Producto producto) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Eliminar Producto")
                .setMessage("¿Está seguro de eliminar " + producto.getNombre() + "?")
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    db.eliminarProducto(producto.getId());
                    Toast.makeText(this, "Producto eliminado", Toast.LENGTH_SHORT).show();
                    cargarProductos();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
    
    private void cargarProductos() {
        listaProductos = db.obtenerTodosLosProductos();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, listaProductos);
        lvProductos.setAdapter(adapter);
    }
}

package com.example.qrlector;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.qrlector.database.DatabaseHelper;
import com.example.qrlector.models.ItemBoleta;
import com.example.qrlector.models.Producto;
import com.example.qrlector.models.Venta;
import com.google.android.material.textfield.TextInputEditText;
import org.json.JSONArray;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class BoletasActivity extends AppCompatActivity {
    
    private RecyclerView recyclerView;
    private BoletaAdapter adapter;
    private List<ItemBoleta> itemsBoleta;
    private DatabaseHelper db;
    private TextView tvTotal;
    private TextInputEditText etCliente;
    private ActivityResultLauncher<Intent> escanerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_boletas);
        
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        
        db = new DatabaseHelper(this);
        itemsBoleta = new ArrayList<>();
        
        recyclerView = findViewById(R.id.recyclerViewBoleta);
        tvTotal = findViewById(R.id.tvTotal);
        etCliente = findViewById(R.id.etCliente);
        Button btnEscanear = findViewById(R.id.btnEscanearProducto);
        Button btnGenerar = findViewById(R.id.btnGenerarBoleta);
        
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new BoletaAdapter(itemsBoleta, new BoletaAdapter.OnItemBoletaListener() {
            @Override
            public void onCantidadChanged(ItemBoleta item, int nuevaCantidad) {
                item.setCantidad(nuevaCantidad);
                actualizarTotal();
                adapter.notifyDataSetChanged();
            }
            
            @Override
            public void onEliminar(ItemBoleta item) {
                itemsBoleta.remove(item);
                actualizarTotal();
                adapter.notifyDataSetChanged();
            }
        });
        recyclerView.setAdapter(adapter);
        
        // Configurar launcher para escaneo
        escanerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult result) {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        Intent data = result.getData();
                        if (data != null) {
                            String codigo = data.getStringExtra("codigo");
                            agregarProductoPorCodigo(codigo);
                        }
                    }
                }
            }
        );
        
        btnEscanear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(BoletasActivity.this, ActivityEscanear.class);
                escanerLauncher.launch(intent);
            }
        });
        
        btnGenerar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                generarBoleta();
            }
        });
    }
    
    private void agregarProductoPorCodigo(String codigo) {
        Producto producto = db.obtenerProductoPorCodigo(codigo);
        
        if (producto == null) {
            Toast.makeText(this, "Producto no encontrado. Regístralo primero.", 
                Toast.LENGTH_LONG).show();
            return;
        }
        
        if (producto.getCantidad() <= 0) {
            Toast.makeText(this, getString(R.string.stock_insuficiente), 
                Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Verificar si el producto ya está en la boleta
        for (ItemBoleta item : itemsBoleta) {
            if (item.getProducto().getId() == producto.getId()) {
                if (item.getCantidad() < producto.getCantidad()) {
                    item.setCantidad(item.getCantidad() + 1);
                    actualizarTotal();
                    adapter.notifyDataSetChanged();
                    return;
                } else {
                    Toast.makeText(this, getString(R.string.stock_insuficiente), 
                        Toast.LENGTH_SHORT).show();
                    return;
                }
            }
        }
        
        // Agregar nuevo producto
        itemsBoleta.add(new ItemBoleta(producto, 1));
        actualizarTotal();
        adapter.notifyDataSetChanged();
        
        Toast.makeText(this, "Producto agregado a la boleta", Toast.LENGTH_SHORT).show();
    }
    
    private void actualizarTotal() {
        double total = 0;
        for (ItemBoleta item : itemsBoleta) {
            total += item.getSubtotal();
        }
        tvTotal.setText("$" + String.format("%.2f", total));
    }
    
    private void generarBoleta() {
        if (itemsBoleta.isEmpty()) {
            Toast.makeText(this, "Agrega productos a la boleta", Toast.LENGTH_SHORT).show();
            return;
        }
        
        String cliente = etCliente.getText().toString().trim();
        if (cliente.isEmpty()) {
            cliente = "Cliente General";
        }
        
        // Verificar stock disponible
        for (ItemBoleta item : itemsBoleta) {
            Producto producto = db.obtenerProductoPorCodigo(item.getProducto().getCodigoBarras());
            if (producto.getCantidad() < item.getCantidad()) {
                Toast.makeText(this, "Stock insuficiente para " + producto.getNombre(), 
                    Toast.LENGTH_LONG).show();
                return;
            }
        }
        
        // Descontar productos del stock
        for (ItemBoleta item : itemsBoleta) {
            Producto producto = item.getProducto();
            int nuevaCantidad = producto.getCantidad() - item.getCantidad();
            producto.setCantidad(nuevaCantidad);
            db.actualizarProducto(producto);
        }
        
        // Mostrar confirmación
        double total = 0;
        for (ItemBoleta item : itemsBoleta) {
            total += item.getSubtotal();
        }
        
        String fecha = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());
        
        final String clienteFinal = cliente;
        final double totalFinal = total;
        final String fechaFinal = fecha;
        
        StringBuilder detalles = new StringBuilder();
        detalles.append("Cliente: ").append(cliente).append("\n");
        detalles.append("Fecha: ").append(fecha).append("\n\n");
        detalles.append("Productos:\n");
        for (ItemBoleta item : itemsBoleta) {
            detalles.append(item.getProducto().getNombre())
                    .append(" x").append(item.getCantidad())
                    .append(" - $").append(String.format("%.2f", item.getSubtotal()))
                    .append("\n");
        }
        detalles.append("\nTotal: $").append(String.format("%.2f", total));
        
        new AlertDialog.Builder(this)
            .setTitle("Boleta Generada")
            .setMessage(detalles.toString())
            .setPositiveButton("Aceptar", (dialog, which) -> {
                // Guardar venta en la base de datos
                try {
                    JSONArray productosJson = new JSONArray();
                    for (ItemBoleta item : itemsBoleta) {
                        JSONObject productoJson = new JSONObject();
                        productoJson.put("nombre", item.getProducto().getNombre());
                        productoJson.put("precio", item.getProducto().getPrecio());
                        productoJson.put("cantidad", item.getCantidad());
                        productosJson.put(productoJson);
                    }
                    
                    Venta venta = new Venta(clienteFinal, totalFinal, fechaFinal, productosJson.toString());
                    db.agregarVenta(venta);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                
                itemsBoleta.clear();
                adapter.notifyDataSetChanged();
                etCliente.setText("");
                actualizarTotal();
                Toast.makeText(BoletasActivity.this, 
                    getString(R.string.boleta_generada), Toast.LENGTH_SHORT).show();
            })
            .show();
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

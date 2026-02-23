package com.example.qrlector;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.qrlector.database.DatabaseHelper;
import com.example.qrlector.models.ItemBoleta;
import com.example.qrlector.models.Venta;
import com.example.qrlector.models.Producto;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class DetalleVentaActivity extends AppCompatActivity {
    
    private DatabaseHelper db;
    private TextView tvId, tvFecha, tvCliente, tvTotal;
    private RecyclerView recyclerProductos;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalle_venta);
        
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        
        db = new DatabaseHelper(this);
        
        tvId = findViewById(R.id.tvDetalleIdVenta);
        tvFecha = findViewById(R.id.tvDetalleFechaVenta);
        tvCliente = findViewById(R.id.tvDetalleClienteVenta);
        tvTotal = findViewById(R.id.tvDetalleTotalVenta);
        recyclerProductos = findViewById(R.id.recyclerDetalleProductos);
        
        recyclerProductos.setLayoutManager(new LinearLayoutManager(this));
        
        int ventaId = getIntent().getIntExtra("venta_id", -1);
        if (ventaId != -1) {
            cargarDetalleVenta(ventaId);
        }
    }
    
    private void cargarDetalleVenta(int ventaId) {
        Venta venta = db.obtenerVentaPorId(ventaId);
        
        if (venta != null) {
            tvId.setText("Venta #" + String.format("%04d", venta.getId()));
            tvFecha.setText("Fecha: " + venta.getFecha());
            tvCliente.setText("Cliente: " + (venta.getCliente() != null && !venta.getCliente().isEmpty() 
                ? venta.getCliente() : "Cliente General"));
            tvTotal.setText(String.format("$%.2f", venta.getTotal()));
            
            // Parsear productos
            List<ItemBoleta> items = new ArrayList<>();
            try {
                JSONArray productosJson = new JSONArray(venta.getProductos());
                for (int i = 0; i < productosJson.length(); i++) {
                    JSONObject prod = productosJson.getJSONObject(i);
                    Producto producto = new Producto(
                        "",
                        prod.getString("nombre"),
                        prod.getDouble("precio"),
                        0
                    );
                    ItemBoleta item = new ItemBoleta(
                        producto,
                        prod.getInt("cantidad")
                    );
                    items.add(item);
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
            
            BoletaAdapter adapter = new BoletaAdapter(items, new BoletaAdapter.OnItemBoletaListener() {
                @Override
                public void onCantidadChanged(ItemBoleta item, int nuevaCantidad) {
                    // No permitir editar en detalle
                }
                
                @Override
                public void onEliminar(ItemBoleta item) {
                    // No permitir eliminar en detalle
                }
            });
            recyclerProductos.setAdapter(adapter);
        }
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

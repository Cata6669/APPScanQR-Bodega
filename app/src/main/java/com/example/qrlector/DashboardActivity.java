package com.example.qrlector;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.qrlector.database.DatabaseHelper;
import com.example.qrlector.models.Producto;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DashboardActivity extends AppCompatActivity {
    
    private DatabaseHelper db;
    private TextView tvTotalVentas, tvTotalProductos, tvTotalStock, tvTotalCategorias;
    private TextView tvFechaHoy, tvSinBajoStock;
    private RecyclerView recyclerBajoStock;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);
        
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        
        db = new DatabaseHelper(this);
        
        // Inicializar vistas
        tvFechaHoy = findViewById(R.id.tvFechaHoy);
        tvTotalVentas = findViewById(R.id.tvTotalVentas);
        tvTotalProductos = findViewById(R.id.tvTotalProductos);
        tvTotalStock = findViewById(R.id.tvTotalStock);
        tvTotalCategorias = findViewById(R.id.tvTotalCategorias);
        tvSinBajoStock = findViewById(R.id.tvSinBajoStock);
        recyclerBajoStock = findViewById(R.id.recyclerBajoStock);
        
        Button btnNuevaVenta = findViewById(R.id.btnNuevaVenta);
        Button btnGestionarProductos = findViewById(R.id.btnGestionarProductos);
        Button btnVerStock = findViewById(R.id.btnVerStock);
        
        // Configurar fecha
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE, dd 'de' MMMM 'de' yyyy", 
            new Locale("es", "ES"));
        tvFechaHoy.setText(sdf.format(new Date()));
        
        // Cargar estadísticas
        cargarEstadisticas();
        
        // Configurar listeners
        btnNuevaVenta.setOnClickListener(v -> {
            Intent intent = new Intent(this, BoletasActivity.class);
            startActivity(intent);
        });
        
        btnGestionarProductos.setOnClickListener(v -> {
            Intent intent = new Intent(this, GestionProductosActivity.class);
            startActivity(intent);
        });
        
        btnVerStock.setOnClickListener(v -> {
            Intent intent = new Intent(this, StockActivity.class);
            startActivity(intent);
        });
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        cargarEstadisticas();
    }
    
    private void cargarEstadisticas() {
        // Cargar totales
        double totalVentas = db.obtenerTotalVentas();
        int totalProductos = db.obtenerTotalProductos();
        int totalStock = db.obtenerTotalStock();
        int totalCategorias = db.obtenerTodasLasCategorias().size();
        
        tvTotalVentas.setText(String.format("$%.2f", totalVentas));
        tvTotalProductos.setText(String.valueOf(totalProductos));
        tvTotalStock.setText(String.valueOf(totalStock));
        tvTotalCategorias.setText(String.valueOf(totalCategorias));
        
        // Cargar productos con bajo stock
        List<Producto> productosBajoStock = db.obtenerProductosBajoStock(10);
        
        if (productosBajoStock.isEmpty()) {
            recyclerBajoStock.setVisibility(View.GONE);
            tvSinBajoStock.setVisibility(View.VISIBLE);
        } else {
            recyclerBajoStock.setVisibility(View.VISIBLE);
            tvSinBajoStock.setVisibility(View.GONE);
            
            recyclerBajoStock.setLayoutManager(new LinearLayoutManager(this));
            ProductosAdapter adapter = new ProductosAdapter(productosBajoStock, 
                new ProductosAdapter.OnProductoListener() {
                    @Override
                    public void onEditar(Producto producto) {
                        // No hacer nada en el dashboard
                    }
                    
                    @Override
                    public void onEliminar(Producto producto) {
                        // No hacer nada en el dashboard
                    }
                });
            recyclerBajoStock.setAdapter(adapter);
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

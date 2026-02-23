package com.example.qrlector;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.qrlector.database.DatabaseHelper;
import com.example.qrlector.models.Producto;
import java.util.List;

public class StockActivity extends AppCompatActivity {
    
    private DatabaseHelper db;
    private RecyclerView recyclerView;
    private ProductosAdapter adapter;
    private TextView tvTotalItems, tvStockTotal, tvBajoStock;
    private LinearLayout emptyState;
    private Button btnFiltroTodos, btnFiltroBajoStock;
    private boolean mostrarSoloBajoStock = false;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stock);
        
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        
        db = new DatabaseHelper(this);
        
        // Inicializar vistas
        tvTotalItems = findViewById(R.id.tvTotalItems);
        tvStockTotal = findViewById(R.id.tvStockTotal);
        tvBajoStock = findViewById(R.id.tvBajoStock);
        recyclerView = findViewById(R.id.recyclerViewStock);
        emptyState = findViewById(R.id.emptyStateStock);
        btnFiltroTodos = findViewById(R.id.btnFiltroTodos);
        btnFiltroBajoStock = findViewById(R.id.btnFiltroBajoStock);
        
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        // Configurar filtros
        btnFiltroTodos.setOnClickListener(v -> {
            mostrarSoloBajoStock = false;
            actualizarEstiloFiltros();
            cargarProductos();
        });
        
        btnFiltroBajoStock.setOnClickListener(v -> {
            mostrarSoloBajoStock = true;
            actualizarEstiloFiltros();
            cargarProductos();
        });
        
        cargarEstadisticas();
        cargarProductos();
    }
    
    private void actualizarEstiloFiltros() {
        if (mostrarSoloBajoStock) {
            btnFiltroBajoStock.setBackgroundColor(getResources().getColor(android.R.color.holo_blue_light));
            btnFiltroTodos.setBackgroundColor(getResources().getColor(android.R.color.transparent));
        } else {
            btnFiltroTodos.setBackgroundColor(getResources().getColor(android.R.color.holo_blue_light));
            btnFiltroBajoStock.setBackgroundColor(getResources().getColor(android.R.color.transparent));
        }
    }
    
    private void cargarEstadisticas() {
        int totalItems = db.obtenerTotalProductos();
        int stockTotal = db.obtenerTotalStock();
        int bajoStock = db.obtenerProductosBajoStock(10).size();
        
        tvTotalItems.setText(String.valueOf(totalItems));
        tvStockTotal.setText(String.valueOf(stockTotal));
        tvBajoStock.setText(String.valueOf(bajoStock));
    }
    
    private void cargarProductos() {
        List<Producto> productos;
        
        if (mostrarSoloBajoStock) {
            productos = db.obtenerProductosBajoStock(10);
        } else {
            productos = db.obtenerTodosLosProductos();
        }
        
        if (productos.isEmpty()) {
            emptyState.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            emptyState.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
            
            adapter = new ProductosAdapter(productos, new ProductosAdapter.OnProductoListener() {
                @Override
                public void onEditar(Producto producto) {
                    // Solo mostrar, no editar desde aquí
                }
                
                @Override
                public void onEliminar(Producto producto) {
                    // No permitir eliminar desde stock
                }
            });
            recyclerView.setAdapter(adapter);
        }
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        cargarEstadisticas();
        cargarProductos();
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

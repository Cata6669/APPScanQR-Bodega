package com.example.qrlector;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.qrlector.database.DatabaseHelper;
import com.example.qrlector.models.Venta;
import java.util.List;

public class VentasActivity extends AppCompatActivity {
    
    private DatabaseHelper db;
    private RecyclerView recyclerView;
    private VentasAdapter adapter;
    private LinearLayout emptyState;
    private TextView tvTotalVendido, tvNumVentas;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ventas);
        
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        
        db = new DatabaseHelper(this);
        
        tvTotalVendido = findViewById(R.id.tvTotalVendido);
        tvNumVentas = findViewById(R.id.tvNumVentas);
        emptyState = findViewById(R.id.emptyStateVentas);
        recyclerView = findViewById(R.id.recyclerViewVentas);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        cargarVentas();
    }
    
    private void cargarVentas() {
        List<Venta> ventas = db.obtenerTodasLasVentas();
        
        double totalVendido = 0;
        for (Venta venta : ventas) {
            totalVendido += venta.getTotal();
        }
        
        tvTotalVendido.setText(String.format("$%.2f", totalVendido));
        tvNumVentas.setText(ventas.size() + " venta" + (ventas.size() != 1 ? "s" : ""));
        
        if (ventas.isEmpty()) {
            emptyState.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            emptyState.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
            adapter = new VentasAdapter(ventas);
            recyclerView.setAdapter(adapter);
        }
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        cargarVentas();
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

package com.example.qrlector;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.qrlector.database.DatabaseHelper;
import com.example.qrlector.models.Producto;
import java.util.ArrayList;
import java.util.List;

public class BuscarProductoActivity extends AppCompatActivity {
    
    private RecyclerView recyclerView;
    private ProductosAdapter adapter;
    private DatabaseHelper db;
    private EditText etBuscar;
    private TextView tvResultados;
    private List<Producto> todosLosProductos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_buscar_producto);
        
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        
        db = new DatabaseHelper(this);
        
        etBuscar = findViewById(R.id.etBuscar);
        tvResultados = findViewById(R.id.tvResultados);
        Button btnBuscar = findViewById(R.id.btnBuscar);
        recyclerView = findViewById(R.id.recyclerViewResultados);
        
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        // Cargar todos los productos inicialmente
        todosLosProductos = db.obtenerTodosLosProductos();
        mostrarResultados(todosLosProductos);
        
        // Búsqueda en tiempo real
        etBuscar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                buscarProductos(s.toString());
            }
            
            @Override
            public void afterTextChanged(Editable s) {}
        });
        
        btnBuscar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                buscarProductos(etBuscar.getText().toString());
            }
        });
    }
    
    private void buscarProductos(String query) {
        if (query.trim().isEmpty()) {
            mostrarResultados(todosLosProductos);
            return;
        }
        
        List<Producto> resultados = new ArrayList<>();
        String queryLower = query.toLowerCase();
        
        for (Producto producto : todosLosProductos) {
            if (producto.getNombre().toLowerCase().contains(queryLower) ||
                producto.getCodigoBarras().toLowerCase().contains(queryLower)) {
                resultados.add(producto);
            }
        }
        
        mostrarResultados(resultados);
    }
    
    private void mostrarResultados(List<Producto> productos) {
        tvResultados.setText("Resultados: " + productos.size() + " producto(s)");
        
        adapter = new ProductosAdapter(productos, new ProductosAdapter.OnProductoListener() {
            @Override
            public void onEditar(Producto producto) {
                // En modo búsqueda, solo mostramos información
            }
            
            @Override
            public void onEliminar(Producto producto) {
                // En modo búsqueda, solo mostramos información
            }
        }, false); // false para no mostrar botones de edición
        recyclerView.setAdapter(adapter);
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

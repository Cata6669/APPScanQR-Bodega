package com.example.qrlector;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.qrlector.database.DatabaseHelper;
import com.example.qrlector.models.Compra;
import com.google.android.material.textfield.TextInputEditText;
import org.json.JSONArray;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ComprasActivity extends AppCompatActivity {
    
    private DatabaseHelper db;
    private RecyclerView recyclerView;
    private ComprasAdapter adapter;
    private LinearLayout emptyState;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_compras);
        
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        
        db = new DatabaseHelper(this);
        emptyState = findViewById(R.id.emptyStateCompras);
        recyclerView = findViewById(R.id.recyclerViewCompras);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        Button btnNuevaCompra = findViewById(R.id.btnNuevaCompra);
        btnNuevaCompra.setOnClickListener(v -> mostrarDialogoNuevaCompra());
        
        cargarCompras();
    }
    
    private void cargarCompras() {
        List<Compra> compras = db.obtenerTodasLasCompras();
        
        if (compras.isEmpty()) {
            emptyState.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            emptyState.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
            adapter = new ComprasAdapter(compras);
            recyclerView.setAdapter(adapter);
        }
    }
    
    private void mostrarDialogoNuevaCompra() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_producto, null);
        
        TextInputEditText etProveedor = dialogView.findViewById(R.id.etCodigoBarras);
        TextInputEditText etTotal = dialogView.findViewById(R.id.etPrecioProducto);
        
        // Reutilizar el dialog_item cambiando los hints
        etProveedor.setHint("Proveedor");
        etTotal.setHint("Total");
        etTotal.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | 
                            android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        
        AlertDialog dialog = new AlertDialog.Builder(this)
            .setTitle("Nueva Compra")
            .setView(dialogView)
            .setPositiveButton("Guardar", null)
            .setNegativeButton("Cancelar", null)
            .create();
        
        dialog.setOnShowListener(d -> {
            Button btnPositivo = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            btnPositivo.setOnClickListener(v -> {
                String proveedor = etProveedor.getText().toString().trim();
                String totalStr = etTotal.getText().toString().trim();
                
                if (proveedor.isEmpty()) {
                    etProveedor.setError("Ingresa el proveedor");
                    return;
                }
                
                if (totalStr.isEmpty()) {
                    etTotal.setError("Ingresa el total");
                    return;
                }
                
                double total = Double.parseDouble(totalStr);
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
                String fecha = sdf.format(new Date());
                
                // Mock de productos
                JSONArray productos = new JSONArray();
                
                Compra compra = new Compra(proveedor, total, fecha, productos.toString());
                db.agregarCompra(compra);
                
                Toast.makeText(this, "Compra registrada", Toast.LENGTH_SHORT).show();
                cargarCompras();
                dialog.dismiss();
            });
        });
        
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

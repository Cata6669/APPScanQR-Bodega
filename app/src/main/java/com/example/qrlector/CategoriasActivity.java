package com.example.qrlector;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.qrlector.database.DatabaseHelper;
import com.example.qrlector.models.Categoria;
import com.google.android.material.textfield.TextInputEditText;
import java.util.List;

public class CategoriasActivity extends AppCompatActivity {
    
    private RecyclerView recyclerView;
    private CategoriasAdapter adapter;
    private DatabaseHelper db;
    private LinearLayout emptyState;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_categorias);
        
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        
        db = new DatabaseHelper(this);
        emptyState = findViewById(R.id.emptyStateCategorias);
        recyclerView = findViewById(R.id.recyclerViewCategorias);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        cargarCategorias();
        
        Button btnAgregar = findViewById(R.id.btnAgregarCategoria);
        btnAgregar.setOnClickListener(v -> mostrarDialogoCategoria(null));
    }
    
    private void cargarCategorias() {
        List<Categoria> categorias = db.obtenerTodasLasCategorias();
        
        if (categorias.isEmpty()) {
            emptyState.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            emptyState.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
        
        adapter = new CategoriasAdapter(categorias, new CategoriasAdapter.OnCategoriaListener() {
            @Override
            public void onEditar(Categoria categoria) {
                mostrarDialogoCategoria(categoria);
            }
            
            @Override
            public void onEliminar(Categoria categoria) {
                new AlertDialog.Builder(CategoriasActivity.this)
                    .setTitle("Eliminar Categoría")
                    .setMessage("¿Estás seguro de eliminar " + categoria.getNombre() + "?")
                    .setPositiveButton("Eliminar", (dialog, which) -> {
                        db.eliminarCategoria(categoria.getId());
                        Toast.makeText(CategoriasActivity.this, 
                            "Categoría eliminada", Toast.LENGTH_SHORT).show();
                        cargarCategorias();
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
            }
        });
        
        recyclerView.setAdapter(adapter);
    }
    
    private void mostrarDialogoCategoria(Categoria categoria) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_categoria, null);
        
        TextView tvTitulo = dialogView.findViewById(R.id.tvTituloDialogo);
        TextInputEditText etNombre = dialogView.findViewById(R.id.etNombreCategoria);
        TextInputEditText etDescripcion = dialogView.findViewById(R.id.etDescripcionCategoria);
        
        if (categoria != null) {
            tvTitulo.setText("Editar Categoría");
            etNombre.setText(categoria.getNombre());
            etDescripcion.setText(categoria.getDescripcion());
        } else {
            tvTitulo.setText("Agregar Categoría");
        }
        
        AlertDialog dialog = new AlertDialog.Builder(this)
            .setView(dialogView)
            .create();
        
        Button btnGuardar = dialogView.findViewById(R.id.btnGuardarCategoria);
        Button btnCancelar = dialogView.findViewById(R.id.btnCancelarCategoria);
        
        btnGuardar.setOnClickListener(v -> {
            String nombre = etNombre.getText().toString().trim();
            String descripcion = etDescripcion.getText().toString().trim();
            
            if (TextUtils.isEmpty(nombre)) {
                etNombre.setError("Ingresa un nombre");
                return;
            }
            
            if (categoria == null) {
                // Agregar nueva categoría
                Categoria nuevaCategoria = new Categoria(nombre, descripcion);
                db.agregarCategoria(nuevaCategoria);
                Toast.makeText(this, "Categoría agregada", Toast.LENGTH_SHORT).show();
            } else {
                // Actualizar categoría existente
                categoria.setNombre(nombre);
                categoria.setDescripcion(descripcion);
                db.actualizarCategoria(categoria);
                Toast.makeText(this, "Categoría actualizada", Toast.LENGTH_SHORT).show();
            }
            
            cargarCategorias();
            dialog.dismiss();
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

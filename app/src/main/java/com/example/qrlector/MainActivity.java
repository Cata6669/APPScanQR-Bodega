package com.example.qrlector;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import com.example.qrlector.database.DatabaseHelper;
import com.example.qrlector.models.Producto;
import com.google.android.material.navigation.NavigationView;
import android.widget.Button;

public class MainActivity extends AppCompatActivity 
        implements NavigationView.OnNavigationItemSelectedListener {
    
    private static final int CODIGO_PERMISOS_CAMARA = 1;
    private boolean permisoCamaraConcedido = false, permisoSolicitadoDesdeBoton = false;
    private TextView tvCodigoLeido, tvNombreProducto, tvPrecioProducto, tvCantidadProducto;
    private LinearLayout layoutInfoProducto;
    private ActivityResultLauncher<Intent> escanerLauncher;
    private DatabaseHelper db;
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private Toolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        db = new DatabaseHelper(this);
        
        // Configurar Toolbar
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        
        // Configurar Navigation Drawer
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);
        
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
            this, drawerLayout, toolbar,
            R.string.navigation_drawer_open,
            R.string.navigation_drawer_close
        );
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();
        
        // Marcar el item de inicio como seleccionado
        navigationView.setCheckedItem(R.id.nav_inicio);
        
        // Configurar el launcher para el resultado del escaneo
        escanerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult result) {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        Intent data = result.getData();
                        if (data != null) {
                            String codigo = data.getStringExtra("codigo");
                            buscarYMostrarProducto(codigo);
                        }
                    }
                }
            }
        );
        
        verificarYPedirPermisosDeCamara();

        Button btnEscanear = findViewById(R.id.btnEscanear);
        tvCodigoLeido = findViewById(R.id.tvCodigoLeido);
        tvNombreProducto = findViewById(R.id.tvNombreProducto);
        tvPrecioProducto = findViewById(R.id.tvPrecioProducto);
        tvCantidadProducto = findViewById(R.id.tvCantidadProducto);
        layoutInfoProducto = findViewById(R.id.layoutInfoProducto);
        
        btnEscanear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!permisoCamaraConcedido) {
                    Toast.makeText(MainActivity.this, "Por favor permite que la app acceda a la cámara", Toast.LENGTH_SHORT).show();
                    permisoSolicitadoDesdeBoton = true;
                    verificarYPedirPermisosDeCamara();
                    return;
                }
                escanear();
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        
        MenuItem searchItem = menu.findItem(R.id.action_search);
        SearchView searchView = (SearchView) searchItem.getActionView();
        
        if (searchView != null) {
            searchView.setQueryHint("Buscar producto...");
            searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                @Override
                public boolean onQueryTextSubmit(String query) {
                    buscarYMostrarProducto(query);
                    return true;
                }
                
                @Override
                public boolean onQueryTextChange(String newText) {
                    // Opcionalmente puedes hacer búsqueda en tiempo real aquí
                    return false;
                }
            });
        }
        
        return true;
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        
        if (id == R.id.nav_inicio) {
            // Ya estamos en inicio
        } else if (id == R.id.nav_gestion_productos) {
            Intent intent = new Intent(this, GestionProductosActivity.class);
            startActivity(intent);
        } else if (id == R.id.nav_generar_boletas) {
            Intent intent = new Intent(this, BoletasActivity.class);
            startActivity(intent);
        } else if (id == R.id.nav_buscar) {
            Intent intent = new Intent(this, BuscarProductoActivity.class);
            startActivity(intent);
        } else if (id == R.id.nav_cerrar_sesion) {
            cerrarSesion();
        }
        
        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }
    
    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }

    private void escanear() {
        Intent i = new Intent(MainActivity.this, ActivityEscanear.class);
        escanerLauncher.launch(i);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CODIGO_PERMISOS_CAMARA) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Escanear directamente solo si fue pedido desde el botón
                if (permisoSolicitadoDesdeBoton) {
                    escanear();
                }
                permisoCamaraConcedido = true;
            } else {
                permisoDeCamaraDenegado();
            }
        }
    }

    private void verificarYPedirPermisosDeCamara() {
        int estadoDePermiso = ContextCompat.checkSelfPermission(MainActivity.this, Manifest.permission.CAMERA);
        if (estadoDePermiso == PackageManager.PERMISSION_GRANTED) {
            // En caso de que haya dado permisos ponemos la bandera en true
            // y llamar al método
            permisoCamaraConcedido = true;
        } else {
            // Si no, pedimos permisos. Ahora mira onRequestPermissionsResult
            ActivityCompat.requestPermissions(MainActivity.this,
                    new String[]{Manifest.permission.CAMERA},
                    CODIGO_PERMISOS_CAMARA);
        }
    }


    private void permisoDeCamaraDenegado() {
        // Esto se llama cuando el usuario hace click en "Denegar" o
        // cuando lo denegó anteriormente
        Toast.makeText(MainActivity.this, "No puedes escanear si no das permiso", Toast.LENGTH_SHORT).show();
    }
    
    private void cerrarSesion() {
        Toast.makeText(MainActivity.this, "Sesión cerrada", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
    
    private void buscarYMostrarProducto(String consulta) {
        // Primero intentar buscar por código exacto
        Producto producto = db.obtenerProductoPorCodigo(consulta);
        
        // Si no se encuentra por código, buscar por nombre o código parcial
        if (producto == null) {
            java.util.List<Producto> resultados = db.buscarProductos(consulta);
            if (resultados != null && !resultados.isEmpty()) {
                producto = resultados.get(0); // Mostrar el primer resultado
            }
        }
        
        if (producto != null) {
            // Producto encontrado - Mostrar información
            layoutInfoProducto.setVisibility(View.VISIBLE);
            tvCodigoLeido.setText("Código: " + producto.getCodigoBarras());
            tvNombreProducto.setText(producto.getNombre());
            tvPrecioProducto.setText("Precio: $" + String.format("%.2f", producto.getPrecio()));
            tvCantidadProducto.setText("Stock: " + producto.getCantidad() + " unidades");
            
            Toast.makeText(this, "Producto encontrado", Toast.LENGTH_SHORT).show();
        } else {
            // Producto no encontrado
            layoutInfoProducto.setVisibility(View.VISIBLE);
            tvCodigoLeido.setText("Búsqueda: " + consulta);
            tvNombreProducto.setText("Producto no encontrado");
            tvPrecioProducto.setText("---");
            tvCantidadProducto.setText("---");
            
            Toast.makeText(this, "Producto no encontrado. Regístralo en Gestionar Productos", Toast.LENGTH_LONG).show();
        }
    }
}
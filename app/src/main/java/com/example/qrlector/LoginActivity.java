package com.example.qrlector;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;
import android.widget.ProgressBar;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class LoginActivity extends AppCompatActivity {
    
    private TextInputEditText etRut, etPassword;
    private TextInputLayout tilRut, tilPassword;
    private Button btnLogin;
    private ProgressBar progressBar;
    private Toolbar toolbar;
    
    // Credenciales de prueba (puedes cambiarlas)
    private static final String RUT_VALIDO = "12345678-9";
    private static final String PASSWORD_VALIDA = "1234";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        
        // Configurar Toolbar
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        
        etRut = findViewById(R.id.etRut);
        etPassword = findViewById(R.id.etPassword);
        tilRut = findViewById(R.id.tilRut);
        tilPassword = findViewById(R.id.tilPassword);
        btnLogin = findViewById(R.id.btnLogin);
        progressBar = findViewById(R.id.progressBar);
        
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                validarLogin();
            }
        });
    }
    
    private void validarLogin() {
        String rut = etRut.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        
        // Limpiar errores previos
        tilRut.setError(null);
        tilPassword.setError(null);
        tilRut.setErrorEnabled(false);
        tilPassword.setErrorEnabled(false);
        
        // Validar que los campos no estén vacíos
        if (TextUtils.isEmpty(rut)) {
            tilRut.setError("Ingresa tu RUT");
            tilRut.setErrorEnabled(true);
            etRut.requestFocus();
            return;
        }
        
        // Validar formato básico de RUT
        if (!validarFormatoRut(rut)) {
            tilRut.setError("RUT inválido. Formato: 12345678-9");
            tilRut.setErrorEnabled(true);
            etRut.requestFocus();
            return;
        }
        
        if (TextUtils.isEmpty(password)) {
            tilPassword.setError("Ingresa tu contraseña");
            tilPassword.setErrorEnabled(true);
            etPassword.requestFocus();
            return;
        }
        
        // Validar longitud de contraseña
        if (password.length() < 4) {
            tilPassword.setError("La contraseña debe tener al menos 4 caracteres");
            tilPassword.setErrorEnabled(true);
            etPassword.requestFocus();
            return;
        }
        
        // Mostrar progreso
        progressBar.setVisibility(View.VISIBLE);
        btnLogin.setEnabled(false);
        
        // Simular verificación (en producción sería una llamada al servidor)
        etRut.postDelayed(new Runnable() {
            @Override
            public void run() {
                progressBar.setVisibility(View.GONE);
                btnLogin.setEnabled(true);
                
                // Validar credenciales
                if (rut.equals(RUT_VALIDO) && password.equals(PASSWORD_VALIDA)) {
                    // Login exitoso
                    Toast.makeText(LoginActivity.this, "✅ Bienvenido", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                    startActivity(intent);
                    finish(); // Cerrar LoginActivity para que no pueda volver con el botón atrás
                } else {
                    // Login fallido
                    tilPassword.setError("RUT o contraseña incorrectos");
                    tilPassword.setErrorEnabled(true);
                    Toast.makeText(LoginActivity.this, "❌ Credenciales incorrectas", Toast.LENGTH_SHORT).show();
                }
            }
        }, 1000);
    }
    
    private boolean validarFormatoRut(String rut) {
        // Validación básica de formato RUT chileno: 12345678-9
        if (!rut.matches("\\d{7,8}-[0-9kK]")) {
            return false;
        }
        return true;
    }
}
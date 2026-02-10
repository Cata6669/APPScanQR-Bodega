package com.example.qrlector;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.textfield.TextInputEditText;

public class LoginActivity extends AppCompatActivity {
    
    private TextInputEditText etRut, etPassword;
    private Button btnLogin;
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
        btnLogin = findViewById(R.id.btnLogin);
        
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
        
        // Validar que los campos no estén vacíos
        if (TextUtils.isEmpty(rut)) {
            etRut.setError("Ingresa tu RUT");
            etRut.requestFocus();
            return;
        }
        
        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Ingresa tu contraseña");
            etPassword.requestFocus();
            return;
        }
        
        // Validar credenciales
        if (rut.equals(RUT_VALIDO) && password.equals(PASSWORD_VALIDA)) {
            // Login exitoso
            Toast.makeText(LoginActivity.this, "Bienvenido", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            startActivity(intent);
            finish(); // Cerrar LoginActivity para que no pueda volver con el botón atrás
        } else {
            // Login fallido
            Toast.makeText(LoginActivity.this, "RUT o contraseña incorrectos", Toast.LENGTH_SHORT).show();
        }
    }
}

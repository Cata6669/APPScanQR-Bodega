package com.example.qrlector;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;


import androidx.appcompat.app.AppCompatActivity;

import com.google.zxing.ResultPoint;
import com.journeyapps.barcodescanner.BarcodeCallback;
import com.journeyapps.barcodescanner.BarcodeResult;
import com.journeyapps.barcodescanner.DecoratedBarcodeView;

import java.util.List;

public class ActivityEscanear extends AppCompatActivity {
    private DecoratedBarcodeView barcodeView;

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        barcodeView = new DecoratedBarcodeView(this);
        setContentView(barcodeView);
        
        barcodeView.decodeContinuous(new BarcodeCallback() {
            @Override
            public void barcodeResult(BarcodeResult result) {
                if (result != null && result.getText() != null) {
                    // Obtener código/texto leído
                    String codigo = result.getText();
                    // Preparar un Intent para regresar datos a la actividad que nos llamó
                    Intent intentRegreso = new Intent();
                    intentRegreso.putExtra("codigo", codigo);
                    setResult(Activity.RESULT_OK, intentRegreso);
                    // Cerrar la actividad
                    finish();
                }
            }

            @Override
            public void possibleResultPoints(List<ResultPoint> resultPoints) {
                // Opcional: manejar puntos detectados
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        barcodeView.resume();
    }

    @Override
    public void onPause() {
        super.onPause();
        barcodeView.pause();
    }
}
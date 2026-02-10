package com.example.qrlector;

import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.example.qrlector.models.Boleta;
import com.example.qrlector.models.Factura;
import com.example.qrlector.models.ItemDocumento;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DocumentosActivity extends AppCompatActivity {

    private RadioGroup rgTipoDocumento;
    private EditText etCliente, etRuc, etDireccion;
    private LinearLayout layoutRuc, layoutDireccion;
    private Button btnAgregarItem, btnGenerarPDF, btnVolver;
    private List<ItemDocumento> items = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_documentos);

        rgTipoDocumento = findViewById(R.id.rgTipoDocumento);
        etCliente = findViewById(R.id.etCliente);
        etRuc = findViewById(R.id.etRuc);
        etDireccion = findViewById(R.id.etDireccion);
        layoutRuc = findViewById(R.id.layoutRuc);
        layoutDireccion = findViewById(R.id.layoutDireccion);
        btnAgregarItem = findViewById(R.id.btnAgregarItem);
        btnGenerarPDF = findViewById(R.id.btnGenerarPDF);
        btnVolver = findViewById(R.id.btnVolver);

        rgTipoDocumento.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbBoleta) {
                layoutRuc.setVisibility(View.GONE);
                layoutDireccion.setVisibility(View.GONE);
            } else if (checkedId == R.id.rbFactura) {
                layoutRuc.setVisibility(View.VISIBLE);
                layoutDireccion.setVisibility(View.VISIBLE);
            }
        });

        btnAgregarItem.setOnClickListener(v -> mostrarDialogoAgregarItem());

        btnGenerarPDF.setOnClickListener(v -> generarDocumento());

        btnVolver.setOnClickListener(v -> finish());
    }

    private void mostrarDialogoAgregarItem() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_item, null);
        
        EditText etDescripcion = dialogView.findViewById(R.id.etDescripcion);
        EditText etCantidad = dialogView.findViewById(R.id.etCantidad);
        EditText etPrecio = dialogView.findViewById(R.id.etPrecio);

        builder.setView(dialogView)
                .setTitle("Agregar Item")
                .setPositiveButton("Agregar", (dialog, which) -> {
                    String descripcion = etDescripcion.getText().toString();
                    String cantidadStr = etCantidad.getText().toString();
                    String precioStr = etPrecio.getText().toString();

                    if (descripcion.isEmpty() || cantidadStr.isEmpty() || precioStr.isEmpty()) {
                        Toast.makeText(this, "Complete todos los campos", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int cantidad = Integer.parseInt(cantidadStr);
                    double precio = Double.parseDouble(precioStr);

                    items.add(new ItemDocumento(descripcion, cantidad, precio));
                    Toast.makeText(this, "Item agregado. Total items: " + items.size(), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void generarDocumento() {
        if (etCliente.getText().toString().isEmpty()) {
            Toast.makeText(this, "Ingrese el nombre del cliente", Toast.LENGTH_SHORT).show();
            return;
        }

        if (items.isEmpty()) {
            Toast.makeText(this, "Agregue al menos un item", Toast.LENGTH_SHORT).show();
            return;
        }

        int tipoSeleccionado = rgTipoDocumento.getCheckedRadioButtonId();
        
        if (tipoSeleccionado == R.id.rbBoleta) {
            generarBoleta();
        } else if (tipoSeleccionado == R.id.rbFactura) {
            if (etRuc.getText().toString().isEmpty() || etDireccion.getText().toString().isEmpty()) {
                Toast.makeText(this, "Complete RUC y dirección para factura", Toast.LENGTH_SHORT).show();
                return;
            }
            generarFactura();
        } else {
            Toast.makeText(this, "Seleccione tipo de documento", Toast.LENGTH_SHORT).show();
        }
    }

    private void generarBoleta() {
        Boleta boleta = new Boleta();
        boleta.setCliente(etCliente.getText().toString());
        
        for (ItemDocumento item : items) {
            boleta.agregarItem(item);
        }

        crearPDF(boleta, false);
    }

    private void generarFactura() {
        Factura factura = new Factura();
        factura.setCliente(etCliente.getText().toString());
        factura.setRucCliente(etRuc.getText().toString());
        factura.setDireccionCliente(etDireccion.getText().toString());
        
        for (ItemDocumento item : items) {
            factura.agregarItem(item);
        }

        crearPDF(factura, true);
    }

    private void crearPDF(Object documento, boolean esFactura) {
        PdfDocument pdfDocument = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
        PdfDocument.Page page = pdfDocument.startPage(pageInfo);
        Canvas canvas = page.getCanvas();
        Paint paint = new Paint();

        int y = 50;
        paint.setTextSize(20);
        paint.setFakeBoldText(true);
        
        String titulo = esFactura ? "FACTURA" : "BOLETA DE VENTA";
        canvas.drawText(titulo, 50, y, paint);
        y += 30;

        paint.setTextSize(12);
        paint.setFakeBoldText(false);

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        String numero = "";
        String cliente = "";
        double subtotal = 0;

        if (esFactura) {
            Factura f = (Factura) documento;
            numero = f.getNumero();
            cliente = f.getCliente();
            subtotal = f.getSubtotal();
            
            canvas.drawText("Número: " + numero, 50, y, paint);
            y += 20;
            canvas.drawText("Fecha: " + sdf.format(f.getFecha()), 50, y, paint);
            y += 20;
            canvas.drawText("Cliente: " + cliente, 50, y, paint);
            y += 20;
            canvas.drawText("RUC: " + f.getRucCliente(), 50, y, paint);
            y += 20;
            canvas.drawText("Dirección: " + f.getDireccionCliente(), 50, y, paint);
            y += 30;
        } else {
            Boleta b = (Boleta) documento;
            numero = b.getNumero();
            cliente = b.getCliente();
            subtotal = b.getSubtotal();
            
            canvas.drawText("Número: " + numero, 50, y, paint);
            y += 20;
            canvas.drawText("Fecha: " + sdf.format(b.getFecha()), 50, y, paint);
            y += 20;
            canvas.drawText("Cliente: " + cliente, 50, y, paint);
            y += 30;
        }

        paint.setFakeBoldText(true);
        canvas.drawText("DETALLE", 50, y, paint);
        y += 20;
        paint.setFakeBoldText(false);

        canvas.drawText("Descripción", 50, y, paint);
        canvas.drawText("Cant.", 300, y, paint);
        canvas.drawText("P. Unit.", 370, y, paint);
        canvas.drawText("Total", 470, y, paint);
        y += 20;

        for (ItemDocumento item : items) {
            canvas.drawText(item.getDescripcion(), 50, y, paint);
            canvas.drawText(String.valueOf(item.getCantidad()), 300, y, paint);
            canvas.drawText(String.format(Locale.getDefault(), "%.2f", item.getPrecioUnitario()), 370, y, paint);
            canvas.drawText(String.format(Locale.getDefault(), "%.2f", item.getTotal()), 470, y, paint);
            y += 20;
        }

        y += 20;
        double igv = subtotal * 0.18;
        double total = subtotal + igv;

        canvas.drawText("Subtotal:", 370, y, paint);
        canvas.drawText(String.format(Locale.getDefault(), "S/ %.2f", subtotal), 470, y, paint);
        y += 20;
        canvas.drawText("IGV (18%):", 370, y, paint);
        canvas.drawText(String.format(Locale.getDefault(), "S/ %.2f", igv), 470, y, paint);
        y += 20;
        paint.setFakeBoldText(true);
        canvas.drawText("TOTAL:", 370, y, paint);
        canvas.drawText(String.format(Locale.getDefault(), "S/ %.2f", total), 470, y, paint);

        pdfDocument.finishPage(page);

        String nombreArchivo = (esFactura ? "Factura_" : "Boleta_") + numero.replace(":", "-") + ".pdf";
        File directory = new File(getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "Documentos");
        if (!directory.exists()) {
            directory.mkdirs();
        }

        File file = new File(directory, nombreArchivo);

        try {
            pdfDocument.writeTo(new FileOutputStream(file));
            Toast.makeText(this, "PDF generado exitosamente", Toast.LENGTH_LONG).show();
            
            // Limpiar formulario
            items.clear();
            etCliente.setText("");
            etRuc.setText("");
            etDireccion.setText("");
            
            // Abrir el PDF
            abrirPDF(file);
            
        } catch (IOException e) {
            Toast.makeText(this, "Error al generar PDF: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        } finally {
            pdfDocument.close();
        }
    }

    private void abrirPDF(File file) {
        Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".provider", file);
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(uri, "application/pdf");
        intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NO_HISTORY);
        
        try {
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "No se encontró una aplicación para abrir PDF", Toast.LENGTH_SHORT).show();
        }
    }
}

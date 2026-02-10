package com.example.qrlector.models;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class Boleta {
    private String numero;
    private Date fecha;
    private String cliente;
    private List<ItemDocumento> items;

    public Boleta() {
        this.items = new ArrayList<>();
        this.fecha = new Date();
        this.numero = generarNumero();
    }

    private String generarNumero() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss", Locale.getDefault());
        return "B-" + sdf.format(new Date());
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public String getCliente() {
        return cliente;
    }

    public void setCliente(String cliente) {
        this.cliente = cliente;
    }

    public List<ItemDocumento> getItems() {
        return items;
    }

    public void agregarItem(ItemDocumento item) {
        this.items.add(item);
    }

    public double getSubtotal() {
        double subtotal = 0;
        for (ItemDocumento item : items) {
            subtotal += item.getTotal();
        }
        return subtotal;
    }

    public double getIGV() {
        return getSubtotal() * 0.18;
    }

    public double getTotal() {
        return getSubtotal() + getIGV();
    }
}

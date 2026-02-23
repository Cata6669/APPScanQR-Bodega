package com.example.qrlector.models;

import java.util.Date;

public class Venta {
    private int id;
    private String cliente;
    private double total;
    private String fecha;
    private String productos; // JSON string with products

    public Venta() {
    }

    public Venta(String cliente, double total, String fecha, String productos) {
        this.cliente = cliente;
        this.total = total;
        this.fecha = fecha;
        this.productos = productos;
    }

    public Venta(int id, String cliente, double total, String fecha, String productos) {
        this.id = id;
        this.cliente = cliente;
        this.total = total;
        this.fecha = fecha;
        this.productos = productos;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCliente() {
        return cliente;
    }

    public void setCliente(String cliente) {
        this.cliente = cliente;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public String getProductos() {
        return productos;
    }

    public void setProductos(String productos) {
        this.productos = productos;
    }
}

package com.example.qrlector.models;

public class Compra {
    private int id;
    private String proveedor;
    private double total;
    private String fecha;
    private String productos; // JSON string with products

    public Compra() {
    }

    public Compra(String proveedor, double total, String fecha, String productos) {
        this.proveedor = proveedor;
        this.total = total;
        this.fecha = fecha;
        this.productos = productos;
    }

    public Compra(int id, String proveedor, double total, String fecha, String productos) {
        this.id = id;
        this.proveedor = proveedor;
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

    public String getProveedor() {
        return proveedor;
    }

    public void setProveedor(String proveedor) {
        this.proveedor = proveedor;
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

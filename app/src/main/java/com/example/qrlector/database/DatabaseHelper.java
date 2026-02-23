package com.example.qrlector.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.qrlector.models.Producto;
import com.example.qrlector.models.Categoria;
import com.example.qrlector.models.Venta;
import com.example.qrlector.models.Compra;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    
    private static final String DATABASE_NAME = "productos.db";
    private static final int DATABASE_VERSION = 2;
    
    // Tabla Productos
    private static final String TABLE_PRODUCTOS = "productos";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_CODIGO_BARRAS = "codigo_barras";
    private static final String COLUMN_NOMBRE = "nombre";
    private static final String COLUMN_PRECIO = "precio";
    private static final String COLUMN_CANTIDAD = "cantidad";
    private static final String COLUMN_CATEGORIA_ID = "categoria_id";
    
    // Tabla Categorías
    private static final String TABLE_CATEGORIAS = "categorias";
    private static final String COLUMN_CAT_ID = "id";
    private static final String COLUMN_CAT_NOMBRE = "nombre";
    private static final String COLUMN_CAT_DESCRIPCION = "descripcion";
    
    // Tabla Ventas
    private static final String TABLE_VENTAS = "ventas";
    private static final String COLUMN_VEN_ID = "id";
    private static final String COLUMN_VEN_CLIENTE = "cliente";
    private static final String COLUMN_VEN_TOTAL = "total";
    private static final String COLUMN_VEN_FECHA = "fecha";
    private static final String COLUMN_VEN_PRODUCTOS = "productos";
    
    // Tabla Compras
    private static final String TABLE_COMPRAS = "compras";
    private static final String COLUMN_COM_ID = "id";
    private static final String COLUMN_COM_PROVEEDOR = "proveedor";
    private static final String COLUMN_COM_TOTAL = "total";
    private static final String COLUMN_COM_FECHA = "fecha";
    private static final String COLUMN_COM_PRODUCTOS = "productos";
    
    private static final String CREATE_TABLE_PRODUCTOS = 
        "CREATE TABLE " + TABLE_PRODUCTOS + " (" +
        COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
        COLUMN_CODIGO_BARRAS + " TEXT UNIQUE NOT NULL, " +
        COLUMN_NOMBRE + " TEXT NOT NULL, " +
        COLUMN_PRECIO + " REAL NOT NULL, " +
        COLUMN_CANTIDAD + " INTEGER NOT NULL DEFAULT 0, " +
        COLUMN_CATEGORIA_ID + " INTEGER DEFAULT 0)";
    
    private static final String CREATE_TABLE_CATEGORIAS = 
        "CREATE TABLE " + TABLE_CATEGORIAS + " (" +
        COLUMN_CAT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
        COLUMN_CAT_NOMBRE + " TEXT NOT NULL, " +
        COLUMN_CAT_DESCRIPCION + " TEXT)";
    
    private static final String CREATE_TABLE_VENTAS = 
        "CREATE TABLE " + TABLE_VENTAS + " (" +
        COLUMN_VEN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
        COLUMN_VEN_CLIENTE + " TEXT, " +
        COLUMN_VEN_TOTAL + " REAL NOT NULL, " +
        COLUMN_VEN_FECHA + " TEXT NOT NULL, " +
        COLUMN_VEN_PRODUCTOS + " TEXT NOT NULL)";
    
    private static final String CREATE_TABLE_COMPRAS = 
        "CREATE TABLE " + TABLE_COMPRAS + " (" +
        COLUMN_COM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
        COLUMN_COM_PROVEEDOR + " TEXT, " +
        COLUMN_COM_TOTAL + " REAL NOT NULL, " +
        COLUMN_COM_FECHA + " TEXT NOT NULL, " +
        COLUMN_COM_PRODUCTOS + " TEXT NOT NULL)";
    
    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }
    
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_CATEGORIAS);
        db.execSQL(CREATE_TABLE_PRODUCTOS);
        db.execSQL(CREATE_TABLE_VENTAS);
        db.execSQL(CREATE_TABLE_COMPRAS);
    }
    
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_COMPRAS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_VENTAS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUCTOS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CATEGORIAS);
        onCreate(db);
    }
    
    // Agregar producto
    public long agregarProducto(Producto producto) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_CODIGO_BARRAS, producto.getCodigoBarras());
        values.put(COLUMN_NOMBRE, producto.getNombre());
        values.put(COLUMN_PRECIO, producto.getPrecio());
        values.put(COLUMN_CANTIDAD, producto.getCantidad());
        
        long id = db.insert(TABLE_PRODUCTOS, null, values);
        db.close();
        return id;
    }
    
    // Obtener producto por código de barras
    public Producto obtenerProductoPorCodigo(String codigoBarras) {
        SQLiteDatabase db = this.getReadableDatabase();
        Producto producto = null;
        
        Cursor cursor = db.query(TABLE_PRODUCTOS, 
            new String[]{COLUMN_ID, COLUMN_CODIGO_BARRAS, COLUMN_NOMBRE, COLUMN_PRECIO, COLUMN_CANTIDAD},
            COLUMN_CODIGO_BARRAS + "=?", 
            new String[]{codigoBarras}, 
            null, null, null);
        
        if (cursor != null && cursor.moveToFirst()) {
            producto = new Producto(
                cursor.getInt(0),
                cursor.getString(1),
                cursor.getString(2),
                cursor.getDouble(3),
                cursor.getInt(4)
            );
            cursor.close();
        }
        
        db.close();
        return producto;
    }
    
    // Buscar producto por nombre o código
    public List<Producto> buscarProductos(String consulta) {
        List<Producto> productos = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        String query = "SELECT * FROM " + TABLE_PRODUCTOS + 
                      " WHERE " + COLUMN_NOMBRE + " LIKE ? OR " + COLUMN_CODIGO_BARRAS + " LIKE ?" +
                      " ORDER BY " + COLUMN_NOMBRE;
        
        String searchPattern = "%" + consulta + "%";
        Cursor cursor = db.rawQuery(query, new String[]{searchPattern, searchPattern});
        
        if (cursor.moveToFirst()) {
            do {
                Producto producto = new Producto(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getDouble(3),
                    cursor.getInt(4)
                );
                productos.add(producto);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return productos;
    }
    
    // Obtener todos los productos
    public List<Producto> obtenerTodosLosProductos() {
        List<Producto> productos = new ArrayList<>();
        String query = "SELECT * FROM " + TABLE_PRODUCTOS + " ORDER BY " + COLUMN_NOMBRE;
        
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, null);
        
        if (cursor.moveToFirst()) {
            do {
                Producto producto = new Producto(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getDouble(3),
                    cursor.getInt(4)
                );
                productos.add(producto);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return productos;
    }
    
    // Actualizar producto
    public int actualizarProducto(Producto producto) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NOMBRE, producto.getNombre());
        values.put(COLUMN_PRECIO, producto.getPrecio());
        values.put(COLUMN_CANTIDAD, producto.getCantidad());
        
        int result = db.update(TABLE_PRODUCTOS, values, 
            COLUMN_ID + "=?", 
            new String[]{String.valueOf(producto.getId())});
        
        db.close();
        return result;
    }
    
    // Incrementar cantidad de un producto
    public void incrementarCantidad(int productoId, int cantidad) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("UPDATE " + TABLE_PRODUCTOS + 
                   " SET " + COLUMN_CANTIDAD + " = " + COLUMN_CANTIDAD + " + ? " +
                   " WHERE " + COLUMN_ID + " = ?", 
                   new Object[]{cantidad, productoId});
        db.close();
    }
    
    // Eliminar producto
    public void eliminarProducto(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_PRODUCTOS, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
    }
    
    // Verificar si existe un producto con ese código
    public boolean existeProducto(String codigoBarras) {
        return obtenerProductoPorCodigo(codigoBarras) != null;
    }
    
    // =========================== MÉTODOS PARA CATEGORÍAS ===========================
    
    public long agregarCategoria(Categoria categoria) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_CAT_NOMBRE, categoria.getNombre());
        values.put(COLUMN_CAT_DESCRIPCION, categoria.getDescripcion());
        long id = db.insert(TABLE_CATEGORIAS, null, values);
        db.close();
        return id;
    }
    
    public List<Categoria> obtenerTodasLasCategorias() {
        List<Categoria> categorias = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_CATEGORIAS, null, null, null, null, null, COLUMN_CAT_NOMBRE);
        
        if (cursor.moveToFirst()) {
            do {
                Categoria categoria = new Categoria(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getString(2)
                );
                categorias.add(categoria);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return categorias;
    }
    
    public int actualizarCategoria(Categoria categoria) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_CAT_NOMBRE, categoria.getNombre());
        values.put(COLUMN_CAT_DESCRIPCION, categoria.getDescripcion());
        int result = db.update(TABLE_CATEGORIAS, values, COLUMN_CAT_ID + "=?", 
            new String[]{String.valueOf(categoria.getId())});
        db.close();
        return result;
    }
    
    public void eliminarCategoria(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_CATEGORIAS, COLUMN_CAT_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
    }
    
    // =========================== MÉTODOS PARA VENTAS ===========================
    
    public long agregarVenta(Venta venta) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_VEN_CLIENTE, venta.getCliente());
        values.put(COLUMN_VEN_TOTAL, venta.getTotal());
        values.put(COLUMN_VEN_FECHA, venta.getFecha());
        values.put(COLUMN_VEN_PRODUCTOS, venta.getProductos());
        long id = db.insert(TABLE_VENTAS, null, values);
        db.close();
        return id;
    }
    
    public List<Venta> obtenerTodasLasVentas() {
        List<Venta> ventas = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_VENTAS, null, null, null, null, null, 
            COLUMN_VEN_ID + " DESC");
        
        if (cursor.moveToFirst()) {
            do {
                Venta venta = new Venta(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getDouble(2),
                    cursor.getString(3),
                    cursor.getString(4)
                );
                ventas.add(venta);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return ventas;
    }
    
    public Venta obtenerVentaPorId(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Venta venta = null;
        
        Cursor cursor = db.query(TABLE_VENTAS, null, COLUMN_VEN_ID + "=?", 
            new String[]{String.valueOf(id)}, null, null, null);
        
        if (cursor != null && cursor.moveToFirst()) {
            venta = new Venta(
                cursor.getInt(0),
                cursor.getString(1),
                cursor.getDouble(2),
                cursor.getString(3),
                cursor.getString(4)
            );
            cursor.close();
        }
        
        db.close();
        return venta;
    }
    
    // =========================== MÉTODOS PARA COMPRAS ===========================
    
    public long agregarCompra(Compra compra) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_COM_PROVEEDOR, compra.getProveedor());
        values.put(COLUMN_COM_TOTAL, compra.getTotal());
        values.put(COLUMN_COM_FECHA, compra.getFecha());
        values.put(COLUMN_COM_PRODUCTOS, compra.getProductos());
        long id = db.insert(TABLE_COMPRAS, null, values);
        db.close();
        return id;
    }
    
    public List<Compra> obtenerTodasLasCompras() {
        List<Compra> compras = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_COMPRAS, null, null, null, null, null, 
            COLUMN_COM_ID + " DESC");
        
        if (cursor.moveToFirst()) {
            do {
                Compra compra = new Compra(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getDouble(2),
                    cursor.getString(3),
                    cursor.getString(4)
                );
                compras.add(compra);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return compras;
    }
    
    // =========================== MÉTODOS PARA ESTADÍSTICAS ===========================
    
    public int obtenerTotalProductos() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_PRODUCTOS, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return count;
    }
    
    public int obtenerTotalStock() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(" + COLUMN_CANTIDAD + ") FROM " + TABLE_PRODUCTOS, null);
        int total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return total;
    }
    
    public double obtenerTotalVentas() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(" + COLUMN_VEN_TOTAL + ") FROM " + TABLE_VENTAS, null);
        double total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        db.close();
        return total;
    }
    
    public List<Producto> obtenerProductosBajoStock(int limite) {
        List<Producto> productos = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_PRODUCTOS, null, 
            COLUMN_CANTIDAD + " <= ?", 
            new String[]{String.valueOf(limite)}, 
            null, null, COLUMN_CANTIDAD + " ASC");
        
        if (cursor.moveToFirst()) {
            do {
                Producto producto = new Producto(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getDouble(3),
                    cursor.getInt(4)
                );
                productos.add(producto);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return productos;
    }
}

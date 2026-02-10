package com.example.qrlector.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.qrlector.models.Producto;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    
    private static final String DATABASE_NAME = "productos.db";
    private static final int DATABASE_VERSION = 1;
    
    private static final String TABLE_PRODUCTOS = "productos";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_CODIGO_BARRAS = "codigo_barras";
    private static final String COLUMN_NOMBRE = "nombre";
    private static final String COLUMN_PRECIO = "precio";
    private static final String COLUMN_CANTIDAD = "cantidad";
    
    private static final String CREATE_TABLE_PRODUCTOS = 
        "CREATE TABLE " + TABLE_PRODUCTOS + " (" +
        COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
        COLUMN_CODIGO_BARRAS + " TEXT UNIQUE NOT NULL, " +
        COLUMN_NOMBRE + " TEXT NOT NULL, " +
        COLUMN_PRECIO + " REAL NOT NULL, " +
        COLUMN_CANTIDAD + " INTEGER NOT NULL DEFAULT 0)";
    
    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }
    
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_PRODUCTOS);
    }
    
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUCTOS);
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
}

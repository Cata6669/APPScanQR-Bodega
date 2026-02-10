package com.example.qrlector;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.qrlector.models.Producto;
import java.util.List;

public class ProductosAdapter extends RecyclerView.Adapter<ProductosAdapter.ProductoViewHolder> {
    
    private List<Producto> productos;
    private OnProductoListener listener;
    private boolean mostrarBotones;
    
    public interface OnProductoListener {
        void onEditar(Producto producto);
        void onEliminar(Producto producto);
    }
    
    public ProductosAdapter(List<Producto> productos, OnProductoListener listener) {
        this(productos, listener, true);
    }
    
    public ProductosAdapter(List<Producto> productos, OnProductoListener listener, boolean mostrarBotones) {
        this.productos = productos;
        this.listener = listener;
        this.mostrarBotones = mostrarBotones;
    }
    
    @NonNull
    @Override
    public ProductoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_producto, parent, false);
        return new ProductoViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ProductoViewHolder holder, int position) {
        Producto producto = productos.get(position);
        holder.bind(producto, listener, mostrarBotones);
    }
    
    @Override
    public int getItemCount() {
        return productos.size();
    }
    
    static class ProductoViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvCodigo, tvPrecio, tvCantidad;
        Button btnEditar, btnEliminar;
        
        public ProductoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombreProducto);
            tvCodigo = itemView.findViewById(R.id.tvCodigoProducto);
            tvPrecio = itemView.findViewById(R.id.tvPrecioProducto);
            tvCantidad = itemView.findViewById(R.id.tvCantidadProducto);
            btnEditar = itemView.findViewById(R.id.btnEditar);
            btnEliminar = itemView.findViewById(R.id.btnEliminar);
        }
        
        public void bind(Producto producto, OnProductoListener listener, boolean mostrarBotones) {
            tvNombre.setText(producto.getNombre());
            tvCodigo.setText("Código: " + producto.getCodigoBarras());
            tvPrecio.setText("$" + String.format("%.2f", producto.getPrecio()));
            tvCantidad.setText("Stock: " + producto.getCantidad());
            
            if (mostrarBotones && listener != null) {
                btnEditar.setVisibility(View.VISIBLE);
                btnEliminar.setVisibility(View.VISIBLE);
                btnEditar.setOnClickListener(v -> listener.onEditar(producto));
                btnEliminar.setOnClickListener(v -> listener.onEliminar(producto));
            } else {
                btnEditar.setVisibility(View.GONE);
                btnEliminar.setVisibility(View.GONE);
            }
        }
    }
}

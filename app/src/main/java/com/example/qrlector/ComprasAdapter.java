package com.example.qrlector;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.qrlector.models.Compra;
import org.json.JSONArray;
import org.json.JSONException;
import java.util.List;

public class ComprasAdapter extends RecyclerView.Adapter<ComprasAdapter.CompraViewHolder> {
    
    private List<Compra> compras;
    
    public ComprasAdapter(List<Compra> compras) {
        this.compras = compras;
    }
    
    @NonNull
    @Override
    public CompraViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_compra, parent, false);
        return new CompraViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull CompraViewHolder holder, int position) {
        Compra compra = compras.get(position);
        holder.tvProveedor.setText(compra.getProveedor());
        holder.tvFecha.setText(compra.getFecha());
        holder.tvTotal.setText(String.format("$%.2f", compra.getTotal()));
        
        // Contar productos
        try {
            JSONArray productos = new JSONArray(compra.getProductos());
            int numProductos = productos.length();
            holder.tvNumProductos.setText(numProductos + " producto" + (numProductos != 1 ? "s" : ""));
        } catch (JSONException e) {
            holder.tvNumProductos.setText("0 productos");
        }
    }
    
    @Override
    public int getItemCount() {
        return compras.size();
    }
    
    static class CompraViewHolder extends RecyclerView.ViewHolder {
        TextView tvProveedor, tvFecha, tvTotal, tvNumProductos;
        
        public CompraViewHolder(@NonNull View itemView) {
            super(itemView);
            tvProveedor = itemView.findViewById(R.id.tvProveedorCompra);
            tvFecha = itemView.findViewById(R.id.tvFechaCompra);
            tvTotal = itemView.findViewById(R.id.tvTotalCompra);
            tvNumProductos = itemView.findViewById(R.id.tvNumProductosCompra);
        }
    }
}

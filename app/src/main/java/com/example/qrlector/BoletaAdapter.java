package com.example.qrlector;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.qrlector.models.ItemBoleta;
import java.util.List;

public class BoletaAdapter extends RecyclerView.Adapter<BoletaAdapter.ItemBoletaViewHolder> {
    
    private List<ItemBoleta> items;
    private OnItemBoletaListener listener;
    
    public interface OnItemBoletaListener {
        void onCantidadChanged(ItemBoleta item, int nuevaCantidad);
        void onEliminar(ItemBoleta item);
    }
    
    public BoletaAdapter(List<ItemBoleta> items, OnItemBoletaListener listener) {
        this.items = items;
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public ItemBoletaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_boleta, parent, false);
        return new ItemBoletaViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ItemBoletaViewHolder holder, int position) {
        ItemBoleta item = items.get(position);
        holder.bind(item, listener);
    }
    
    @Override
    public int getItemCount() {
        return items.size();
    }
    
    static class ItemBoletaViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvPrecioUnitario, tvCantidad, tvSubtotal;
        Button btnAumentar, btnDisminuir, btnEliminar;
        
        public ItemBoletaViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombreItemBoleta);
            tvPrecioUnitario = itemView.findViewById(R.id.tvPrecioUnitario);
            tvCantidad = itemView.findViewById(R.id.tvCantidadItem);
            tvSubtotal = itemView.findViewById(R.id.tvSubtotal);
            btnAumentar = itemView.findViewById(R.id.btnAumentar);
            btnDisminuir = itemView.findViewById(R.id.btnDisminuir);
            btnEliminar = itemView.findViewById(R.id.btnEliminarItem);
        }
        
        public void bind(ItemBoleta item, OnItemBoletaListener listener) {
            tvNombre.setText(item.getProducto().getNombre());
            tvPrecioUnitario.setText("$" + String.format("%.2f", item.getProducto().getPrecio()) + " c/u");
            tvCantidad.setText(String.valueOf(item.getCantidad()));
            tvSubtotal.setText("$" + String.format("%.2f", item.getSubtotal()));
            
            btnAumentar.setOnClickListener(v -> {
                int nuevaCantidad = item.getCantidad() + 1;
                if (nuevaCantidad <= item.getProducto().getCantidad()) {
                    listener.onCantidadChanged(item, nuevaCantidad);
                }
            });
            
            btnDisminuir.setOnClickListener(v -> {
                int nuevaCantidad = item.getCantidad() - 1;
                if (nuevaCantidad > 0) {
                    listener.onCantidadChanged(item, nuevaCantidad);
                }
            });
            
            btnEliminar.setOnClickListener(v -> listener.onEliminar(item));
        }
    }
}

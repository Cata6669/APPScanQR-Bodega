package com.example.qrlector;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import com.example.qrlector.models.Venta;
import java.util.List;

public class VentasAdapter extends RecyclerView.Adapter<VentasAdapter.VentaViewHolder> {
    
    private List<Venta> ventas;
    
    public VentasAdapter(List<Venta> ventas) {
        this.ventas = ventas;
    }
    
    @NonNull
    @Override
    public VentaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_venta, parent, false);
        return new VentaViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull VentaViewHolder holder, int position) {
        Venta venta = ventas.get(position);
        holder.tvCliente.setText(venta.getCliente() != null && !venta.getCliente().isEmpty() 
            ? venta.getCliente() : "Cliente General");
        holder.tvFecha.setText(venta.getFecha());
        holder.tvTotal.setText(String.format("$%.2f", venta.getTotal()));
        holder.tvId.setText("#" + String.format("%04d", venta.getId()));
        
        holder.cardVenta.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), DetalleVentaActivity.class);
            intent.putExtra("venta_id", venta.getId());
            v.getContext().startActivity(intent);
        });
    }
    
    @Override
    public int getItemCount() {
        return ventas.size();
    }
    
    static class VentaViewHolder extends RecyclerView.ViewHolder {
        CardView cardVenta;
        TextView tvCliente, tvFecha, tvTotal, tvId;
        
        public VentaViewHolder(@NonNull View itemView) {
            super(itemView);
            cardVenta = itemView.findViewById(R.id.cardVenta);
            tvCliente = itemView.findViewById(R.id.tvClienteVenta);
            tvFecha = itemView.findViewById(R.id.tvFechaVenta);
            tvTotal = itemView.findViewById(R.id.tvTotalVenta);
            tvId = itemView.findViewById(R.id.tvIdVenta);
        }
    }
}

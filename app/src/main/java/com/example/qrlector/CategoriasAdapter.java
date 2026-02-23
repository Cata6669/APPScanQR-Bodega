package com.example.qrlector;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.qrlector.models.Categoria;
import java.util.List;

public class CategoriasAdapter extends RecyclerView.Adapter<CategoriasAdapter.CategoriaViewHolder> {
    
    private List<Categoria> categorias;
    private OnCategoriaListener listener;
    
    public interface OnCategoriaListener {
        void onEditar(Categoria categoria);
        void onEliminar(Categoria categoria);
    }
    
    public CategoriasAdapter(List<Categoria> categorias, OnCategoriaListener listener) {
        this.categorias = categorias;
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public CategoriaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_categoria, parent, false);
        return new CategoriaViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull CategoriaViewHolder holder, int position) {
        Categoria categoria = categorias.get(position);
        holder.tvNombre.setText(categoria.getNombre());
        holder.tvDescripcion.setText(categoria.getDescripcion());
        
        holder.btnEditar.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditar(categoria);
            }
        });
        
        holder.btnEliminar.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEliminar(categoria);
            }
        });
    }
    
    @Override
    public int getItemCount() {
        return categorias.size();
    }
    
    static class CategoriaViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvDescripcion;
        Button btnEditar, btnEliminar;
        
        public CategoriaViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombreCategoria);
            tvDescripcion = itemView.findViewById(R.id.tvDescripcionCategoria);
            btnEditar = itemView.findViewById(R.id.btnEditarCategoria);
            btnEliminar = itemView.findViewById(R.id.btnEliminarCategoria);
        }
    }
}

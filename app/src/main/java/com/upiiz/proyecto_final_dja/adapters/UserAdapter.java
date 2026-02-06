package com.upiiz.proyecto_final_dja.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;


import com.upiiz.proyecto_final_dja.R;
import com.upiiz.proyecto_final_dja.entities.Usuario;

import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.ViewHolder> {

    public interface OnUserClickListener{
        void onUserClick(String uid);
    }
    private List<Usuario> usuarios;
    private LayoutInflater layoutInflater;
    private OnUserClickListener listener;

    public UserAdapter(Context context, List<Usuario> usuarios, OnUserClickListener listener) {
        this.usuarios = usuarios;
        this.listener = listener;
        layoutInflater = LayoutInflater.from(context);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vistaUser = layoutInflater.inflate(R.layout.item_usuario,parent,false);
        return new ViewHolder(vistaUser);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        Usuario u = usuarios.get(position);

        holder.tvNombre.setText(u.getNombre());

        holder.tvPartidas.setText(String.valueOf(u.getNumPartidas()));

        holder.itemView.setOnClickListener(v -> {
            if(listener != null){
                listener.onUserClick(u.getUid());
            }
        });
    }

    @Override
    public int getItemCount() {
        return usuarios.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvPartidas;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombre);
            tvPartidas = itemView.findViewById(R.id.tvPartidas);
        }
    }

    public void setUsuarios(List<Usuario> usuarios){
        this.usuarios = usuarios;
        notifyDataSetChanged();
    }
}

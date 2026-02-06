package com.upiiz.proyecto_final_dja.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;


import com.upiiz.proyecto_final_dja.R;
import com.upiiz.proyecto_final_dja.entities.Partida;

import java.util.List;

public class PartidaAdapter extends RecyclerView.Adapter<PartidaAdapter.ViewHolder> {
    public interface OnPartidaClickListener{
        void onPartidaClick(String uidPartida);
    }
    private List<Partida> partidas;
    private LayoutInflater layoutInflater;
    private OnPartidaClickListener listener;

    public PartidaAdapter(Context context, List<Partida> partidas, OnPartidaClickListener listener) {
        this.partidas = partidas;
        this.listener = listener;
        layoutInflater = LayoutInflater.from(context);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vistaPartida = layoutInflater.inflate(R.layout.item_partida,parent,false);
        return new ViewHolder(vistaPartida);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Partida p = partidas.get(position);
        int index = position+1;
        holder.tvFecha.setText(p.getFecha());
        holder.tvEstado.setText(p.getEstado());
        holder.tvTitulo.setText("Partida "+index);

        holder.itemView.setOnClickListener(v -> {
            if(listener != null){
                listener.onPartidaClick(p.getUid());
            }
        });
    }

    @Override
    public int getItemCount() {
        return partidas.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitulo, tvFecha, tvEstado;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitulo = itemView.findViewById(R.id.tvTitulo);
            tvEstado = itemView.findViewById(R.id.tvEstado);
            tvFecha = itemView.findViewById(R.id.tvFecha);
        }
    }

    public void setPartidas(List<Partida> partidas) {
        this.partidas = partidas;
    }
}

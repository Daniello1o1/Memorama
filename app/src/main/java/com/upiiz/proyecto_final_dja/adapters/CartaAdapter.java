package com.upiiz.proyecto_final_dja.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.upiiz.proyecto_final_dja.R;
import com.upiiz.proyecto_final_dja.entities.Carta;

import java.util.List;

public class CartaAdapter extends RecyclerView.Adapter<CartaAdapter.ViewHolder> {

    private List<Carta> cartas;
    private LayoutInflater inflater;
    private OnCartaClick listener;
    private Context context;

    public interface OnCartaClick {
        void onClick(Carta carta, int position);
    }

    public CartaAdapter(Context ctx, List<Carta> cartas, OnCartaClick listener) {
        this.context = ctx;
        this.cartas = cartas;
        this.listener = listener;
        this.inflater = LayoutInflater.from(ctx);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = inflater.inflate(R.layout.item_carta, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Carta carta = cartas.get(position);
        int imgId = getImageFromName(carta.getIdImagen());
        if (carta.isDescubierta()) {
            holder.imgCarta.setImageResource(imgId);
            holder.imgCarta.animate()
                    .rotationY(90)
                    .setDuration(150)
                    .withEndAction(() -> {
                        holder.imgCarta.setImageResource(imgId);
                        holder.imgCarta.setRotationY(-90);
                        holder.imgCarta.animate()
                                .rotationY(0)
                                .setDuration(150)
                                .start();
                    }).start();
        } else {
            holder.imgCarta.setImageResource(R.drawable.ic_black); // imagen de carta boca abajo
        }

        holder.itemView.setOnClickListener(v -> {
            if (!carta.isDescubierta()) {

                listener.onClick(carta, position);
            }
        });

        holder.itemView.setScaleX(0.95f);
        holder.itemView.setScaleY(0.95f);

        holder.itemView.animate()
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(150)
                .start();


        holder.itemView.setAlpha(
                carta.isDescubierta() ? 0.6f : 1f
        );
    }

    @Override
    public int getItemCount() {
        return cartas.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgCarta;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgCarta = itemView.findViewById(R.id.imCarta);
        }
    }
    private int getImageFromName(String name) {
        return context.getResources().getIdentifier(name, "drawable", context.getPackageName());
    }
}




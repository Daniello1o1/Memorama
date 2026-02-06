package com.upiiz.proyecto_final_dja.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ServerValue;
import com.google.firebase.database.ValueEventListener;
import com.upiiz.proyecto_final_dja.R;
import com.upiiz.proyecto_final_dja.adapters.CartaAdapter;
import com.upiiz.proyecto_final_dja.entities.Carta;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class Memorama extends AppCompatActivity implements View.OnClickListener {

    RecyclerView rvCartas;
    List<Carta> cartas;

    Carta primera = null;
    Carta segunda = null;
    boolean bloqueado = false;

    String turno;

    String myUid;

    String uid1;
    String uid2;

    int puntos1;
    int puntos2;

    String nombre1;
    String nombre2;

    TextView tvTurno, tvP1, tvP2, tvName1, tvName2;
    ImageView imBack;
    CartaAdapter adapter;
    DatabaseReference ref;
    String partidaUid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_memorama);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        cartas = new ArrayList<>();
        partidaUid = getIntent().getStringExtra("PartidaUID");
        Log.d("MEMORAMA", "partidaId recibido: " + partidaUid);

        ref = FirebaseDatabase.getInstance().getReference("partidas").child(partidaUid);
        myUid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        rvCartas = findViewById(R.id.rvCartas);
        tvTurno = findViewById(R.id.tvTurno);
        imBack = findViewById(R.id.imBack);
        tvP1 = findViewById(R.id.tvP1);
        tvP2 = findViewById(R.id.tvP2);
        tvName1 = findViewById(R.id.tvName1);
        tvName2 = findViewById(R.id.tvName2);

        imBack.setOnClickListener(this);


        rvCartas.setLayoutManager(new GridLayoutManager(this, 4));

        adapter = new CartaAdapter(this,cartas,(carta,pos) -> seleccionarCarta(carta));
        rvCartas.setAdapter(adapter);



        cargarPartida();
    }

    private void cargarPartida() {

        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                if (!snapshot.exists()) return;

                turno = snapshot.child("turno").getValue(String.class);

                uid1 = snapshot.child("uid_usuario1").getValue(String.class);
                uid2 = snapshot.child("uid_usuario2").getValue(String.class);

                puntos1 = snapshot.child("puntos1").getValue(Integer.class);
                puntos2 = snapshot.child("puntos2").getValue(Integer.class);

                verificarFinJuego();

                cartas.clear();
                for (DataSnapshot cartaSnap : snapshot.child("cartas").getChildren()) {
                    Carta c = cartaSnap.getValue(Carta.class);
                    c.setId(cartaSnap.getKey());
                    cartas.add(c);
                }

                adapter.notifyDataSetChanged();
                actualizarTurnoUI();

                cargarNombre(uid1, true);
                cargarNombre(uid2, false);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void cargarNombre(String uid, boolean jugador1) {
        FirebaseDatabase.getInstance()
                .getReference("usuarios2")
                .child(uid)
                .child("nombre")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            if (jugador1) nombre1 = snapshot.getValue(String.class);
                            else nombre2 = snapshot.getValue(String.class);
                            actualizarTurnoUI();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }

    private void seleccionarCarta(Carta carta) {
        if(!turno.equals(myUid)){
            Toast.makeText(this, "No es tu turno", Toast.LENGTH_SHORT).show();
            return;
        }
        if (bloqueado || carta.isDescubierta()) return;



        ref.child("cartas")
                .child(carta.getId())
                .child("descubierta")
                .setValue(true);

        if (primera == null) {
            primera = carta;
        } else if (segunda == null && carta != primera) {
            segunda = carta;
            bloquear();
            comparar();
        }
    }
    private void bloquear() {
        bloqueado = true;
    }

    private void desbloquear() {
        bloqueado = false;
    }

    private void comparar() {

        new Handler().postDelayed(() -> {

            if (primera.getId_par() == segunda.getId_par()) {
                String campo = "puntos2";
                if(myUid.equals(uid1)){
                    campo = "puntos1";
                }
                ref.child(campo).setValue(
                        ServerValue.increment(1)
                );

            } else {

                // Voltear cartas en Firebase
                ref.child("cartas").child(primera.getId())
                        .child("descubierta").setValue(false);

                ref.child("cartas").child(segunda.getId())
                        .child("descubierta").setValue(false);

                // Cambiar turno
                String nuevoTurno = uid1;
                if(myUid.equals(uid1)){
                    nuevoTurno = uid2;
                }
                ref.child("turno").setValue(nuevoTurno);
            }

            primera = null;
            segunda = null;
            desbloquear();

        }, 700);
    }


    private void verificarFinJuego() {

        if(puntos1+puntos2 == 8){
            String ganador = "Empate";

            if(puntos1>puntos2){
                ganador = nombre1;
            } else if (puntos2>puntos1) {
                ganador = nombre2;
            }
            ref.child("estado").setValue("Ganador: "+ganador);
            tvTurno.setText("Ganador: "+ganador);

        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        manejarSalida();


    }

    private void manejarSalida() {
        if (primera != null && segunda == null) {

            ref.child("cartas")
                    .child(primera.getId())
                    .child("descubierta")
                    .setValue(false);


            // Tapar la carta localmente
            primera.setDescubierta(false);

            // Cambiar turno en Firebase
            String nuevoTurno = uid1;
            if(myUid.equals(uid1)){
                nuevoTurno = uid2;
            }
            ref.child("turno").setValue(nuevoTurno);

            // Limpiar selección
            primera = null;
        }
    }

    @Override
    public void onClick(View v) {
        if(v.getId()==imBack.getId()){
            finish();
        }
    }

    private void actualizarTurnoUI() {
        tvP1.setText(String.valueOf(puntos1));
        tvP2.setText(String.valueOf(puntos2));
        tvName1.setText(nombre1);
        tvName2.setText(nombre2);
        if(puntos1+puntos2==8) return;
        String mostrarTurno = nombre2;
        if(turno.equals(uid1)){
            mostrarTurno = nombre1;
        }
        tvTurno.setText("Turno: " + mostrarTurno);


    }
}
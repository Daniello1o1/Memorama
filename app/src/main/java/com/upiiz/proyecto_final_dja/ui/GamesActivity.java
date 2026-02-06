package com.upiiz.proyecto_final_dja.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ServerValue;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.messaging.FirebaseMessaging;
import com.upiiz.proyecto_final_dja.R;
import com.upiiz.proyecto_final_dja.adapters.PartidaAdapter;
import com.upiiz.proyecto_final_dja.entities.Carta;
import com.upiiz.proyecto_final_dja.entities.Partida;
import com.upiiz.proyecto_final_dja.entities.Usuario;
import com.upiiz.proyecto_final_dja.network.FcmAuth;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.TimeZone;
import java.util.concurrent.Executors;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class GamesActivity extends AppCompatActivity implements View.OnClickListener {
    RecyclerView rvPartidas;
    ImageView imAddPartida, imBack;
    String myUid;
    String userUid;
    String token;
    String miNombre;
    List<Partida> lisPartidas;
    PartidaAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_games);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        myUid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        lisPartidas = new ArrayList<>();
        userUid = getIntent().getStringExtra("UserUID");
        Log.d("UserID",userUid);
        rvPartidas = findViewById(R.id.rvPartidas);
        imAddPartida = findViewById(R.id.imAddPartida);
        imBack = findViewById(R.id.imBack);
        rvPartidas.setLayoutManager(new LinearLayoutManager(this));

        imAddPartida.setOnClickListener(this);
        imBack.setOnClickListener(this);

        adapter = new PartidaAdapter(this,lisPartidas,uidPartida -> {
            Intent intent = new Intent(this, Memorama.class);
            intent.putExtra("PartidaUID",uidPartida);
            startActivity(intent);
        });
        rvPartidas.setAdapter(adapter);

        cargarPartidas();
    }

    @Override
    public void onClick(View v) {
        if(v.getId()==imBack.getId()){
            finish();
        }
        if(v.getId()==imAddPartida.getId()){
            addPartida(myUid,userUid);
        }
    }

    public void generarCartas(String idPartida) {
        String[] imagenes = {
                "img1", "img2", "img3", "img4", "img5", "img6", "img7", "img8"
        };

        List<Carta> cartas = new ArrayList<>();
        int idPar = 1;

        for (String img : imagenes) {
            cartas.add(new Carta(idPar, img));
            cartas.add(new Carta(idPar, img));
            idPar++;
        }

        Collections.shuffle(cartas);

        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("partidas")
                .child(idPartida)
                .child("cartas");

        ref.setValue(cartas);

    }
    private void cargarPartidas() {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("partidas");

        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {

                lisPartidas.clear();

                for (DataSnapshot snap : snapshot.getChildren()) {
                    Partida p = snap.getValue(Partida.class);
                    if(myUid.equals(p.getUid_usuario1()) || myUid.equals(p.getUid_usuario2())){
                        if(userUid.equals(p.getUid_usuario1()) || userUid.equals(p.getUid_usuario2())){
                            lisPartidas.add(p);
                        }
                    }
                }

                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Log.e("PARTIDAS", "Error: ", error.toException());
            }
        });
    }
    private void addPartida(String uid1, String uid2) {
        TimeZone myTimeZone = TimeZone.getTimeZone("GMT-6");
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("dd-MM-yyyy");
        simpleDateFormat.setTimeZone(myTimeZone);
        String dateTime = simpleDateFormat.format(new Date());

        Partida p = new Partida(uid1,uid2,dateTime,myUid);

        // Guardarlo en Realtime Database
        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("partidas");
        String uid = ref.push().getKey();
        p.setUid(uid);
        ref.child(uid).setValue(p);

        DatabaseReference ref1 = FirebaseDatabase.getInstance()
                .getReference("usuarios2")
                .child(uid1);

        DatabaseReference ref2 = FirebaseDatabase.getInstance()
                .getReference("usuarios2")
                .child(uid2);

        ref1.child("numPartidas").setValue(ServerValue.increment(1));
        ref2.child("numPartidas").setValue(ServerValue.increment(1));

        generarCartas(uid);
        enviarNotificacionCreacion();

        Intent intent = new Intent(this, Memorama.class);
        intent.putExtra("PartidaUID",uid);
        startActivity(intent);
    }
    private void enviarNotificacionCreacion() {

        DatabaseReference refUsuarios = FirebaseDatabase.getInstance()
                .getReference("usuarios2");

        refUsuarios.child(userUid).child("token")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot tokenSnap) {

                        if (!tokenSnap.exists()) return;

                        String token = tokenSnap.getValue(String.class);

                        refUsuarios.child(myUid).child("nombre")
                                .addListenerForSingleValueEvent(new ValueEventListener() {
                                    @Override
                                    public void onDataChange(@NonNull DataSnapshot nombreSnap) {

                                        if (!nombreSnap.exists()) return;

                                        String miNombre = nombreSnap.getValue(String.class);

                                        // 🔥 SOLO UNA VEZ
                                        enviarNotificacion(
                                                token,
                                                "Nuevo juego 🎮",
                                                miNombre + " te retó a una partida"
                                        );
                                    }

                                    @Override public void onCancelled(@NonNull DatabaseError error) {}
                                });
                    }

                    @Override public void onCancelled(@NonNull DatabaseError error) {}
                });
    }

    private void enviarNotificacion(String token, String title, String body) {

        new Thread(() -> {

            try {
                OkHttpClient client = new OkHttpClient();

                // JSON de FCM v1
                JSONObject json = new JSONObject();
                JSONObject message = new JSONObject();
                JSONObject data = new JSONObject();
                data.put("title", title);
                data.put("body", body);

                message.put("token", token);
                message.put("data", data);

                json.put("message", message);

                // MediaType correcto para Java
                MediaType JSON = MediaType.get("application/json; charset=utf-8");

                RequestBody bodyReq = RequestBody.create(
                        json.toString(),
                        JSON
                );

                Request request = new Request.Builder()
                        .url("https://fcm.googleapis.com/v1/projects/155734572412/messages:send")
                        .addHeader("Authorization", "Bearer " + FcmAuth.getAccessToken(GamesActivity.this))
                        .addHeader("Content-Type", "application/json; charset=utf-8")
                        .post(bodyReq)
                        .build();

                Response response = client.newCall(request).execute();

                Log.d("FCM_V1", "Respuesta: " + response.body().string());

            } catch (Exception e) {
                Log.e("FCM_V1", "Error: " + e.getMessage());
            }

        }).start();  // IMPORTANTÍSIMO: evitar NetworkOnMainThreadException
    }

}
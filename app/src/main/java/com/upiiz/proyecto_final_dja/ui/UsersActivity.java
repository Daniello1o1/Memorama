package com.upiiz.proyecto_final_dja.ui;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;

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
import com.google.firebase.database.ValueEventListener;
import com.upiiz.proyecto_final_dja.R;
import com.upiiz.proyecto_final_dja.adapters.UserAdapter;
import com.upiiz.proyecto_final_dja.entities.Usuario;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class UsersActivity extends AppCompatActivity implements View.OnClickListener {
    private FirebaseAuth mAuth;
    ImageView imBack;
    RecyclerView rvUsuarios;
    UserAdapter adapter;
    List<Usuario> listUsuarios;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_users);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        listUsuarios = new ArrayList<>();
        mAuth = FirebaseAuth.getInstance();
        imBack = findViewById(R.id.imBack);
        rvUsuarios = findViewById(R.id.rvUsuarios);
        rvUsuarios.setLayoutManager(new LinearLayoutManager(this));

        imBack.setOnClickListener(this);

        adapter = new UserAdapter(this,listUsuarios,uid -> {
            Intent intent = new Intent(this, GamesActivity.class);
            intent.putExtra("UserUID",uid);
            startActivity(intent);
        });
        rvUsuarios.setAdapter(adapter);

        cargarUsuarios();
    }

    @Override
    public void onClick(View v) {
        if(v.getId()==imBack.getId()){
            cerrarSesion();
        }
    }
    private void cerrarSesion() {
        String uid = mAuth.getCurrentUser().getUid();

        mAuth.signOut();

        SharedPreferences preferences = getSharedPreferences("loginPrefs", MODE_PRIVATE);
        preferences.edit().clear().apply();

        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
    private void cargarUsuarios() {
        String uidActual = FirebaseAuth.getInstance().getCurrentUser().getUid();
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("usuarios2");

        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {

                listUsuarios.clear();

                for (DataSnapshot snap : snapshot.getChildren()) {
                    Usuario u = snap.getValue(Usuario.class);
                    String uid = snap.getKey();

                    if (!uid.equals(uidActual)) {

                        listUsuarios.add(u);
                    }
                }

                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Log.e("USUARIOS", "Error: ", error.toException());
            }
        });
    }


}
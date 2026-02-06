package com.upiiz.proyecto_final_dja.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.messaging.FirebaseMessaging;
import com.upiiz.proyecto_final_dja.R;
import com.upiiz.proyecto_final_dja.entities.Usuario;

public class RegisterActivity extends AppCompatActivity implements View.OnClickListener {
    EditText etName, etUser, etPassword;
    Button btnRegister;
    ImageView btnBack;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        mAuth = FirebaseAuth.getInstance();
        etName = findViewById(R.id.etName);
        etUser = findViewById(R.id.etUser);
        etPassword = findViewById(R.id.etPassword);
        btnBack = findViewById(R.id.btnBack);
        btnRegister = findViewById(R.id.btnRegister);


        btnBack.setOnClickListener(this);
        btnRegister.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        if(v.getId()==btnBack.getId()){
            finish();
        }
        if(v.getId()==btnRegister.getId()){
            String usuario = etUser.getText().toString();
            String password = etPassword.getText().toString();
            String name = etName.getText().toString();
            AddUser(usuario,password,name);
        }
    }

    private void AddUser(String usuario, String password, String nombre) {

        String email = usuario + "@app.com";

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {

                    if (!task.isSuccessful()) {
                        Toast.makeText(this,
                                "Error al registrar: " + task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    String uid = mAuth.getCurrentUser().getUid();

                    // Obtener TOKEN FCM
                    FirebaseMessaging.getInstance().getToken()
                            .addOnCompleteListener(tokenTask -> {

                                if (!tokenTask.isSuccessful()) {
                                    Toast.makeText(this,
                                            "No se pudo obtener el token",
                                            Toast.LENGTH_SHORT).show();
                                    return;
                                }

                                String token = tokenTask.getResult();

                                Usuario nuevoUsuario = new Usuario(
                                        uid,
                                        nombre,
                                        usuario,
                                        token,
                                        0
                                );

                                // Guardarlo en Realtime Database
                                DatabaseReference ref = FirebaseDatabase.getInstance()
                                        .getReference("usuarios2")
                                        .child(uid);

                                ref.setValue(nuevoUsuario);

                                startActivity(new Intent(this, UsersActivity.class));
                                finish();
                            });
                });
    }
}
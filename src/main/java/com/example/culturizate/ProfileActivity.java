package com.example.culturizate;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvProfileEmail;
    private TextView tvProfileAvatar;
    private TextView tvProgress;
    private Button btnBackProfile;

    private FirebaseAuth auth;
    private FirebaseFirestore db;


    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_profile);


        // =========================================================
        // FIREBASE
        // =========================================================

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();


        // =========================================================
        // ELEMENTOS XML
        // =========================================================

        tvProfileEmail =
                findViewById(R.id.tvProfileEmail);

        tvProfileAvatar =
                findViewById(R.id.tvProfileAvatar);

        tvProgress =
                findViewById(R.id.tvProgress);

        btnBackProfile =
                findViewById(R.id.btnBackProfile);


        // =========================================================
        // USUARIO ACTUAL
        // =========================================================

        FirebaseUser user =
                auth.getCurrentUser();

        if (user == null) {

            Toast.makeText(
                    this,
                    "No hay ningún usuario conectado",
                    Toast.LENGTH_LONG
            ).show();

            finish();
            return;
        }


        // =========================================================
        // MOSTRAR EMAIL
        // =========================================================

        String email =
                user.getEmail();

        if (email != null && !email.isEmpty()) {

            tvProfileEmail.setText(email);

            tvProfileAvatar.setText(
                    email.substring(0, 1).toUpperCase()
            );
        }


        // =========================================================
        // BOTÓN VOLVER
        // =========================================================

        btnBackProfile.setOnClickListener(v -> finish());


        // =========================================================
        // CARGAR DATOS
        // =========================================================

        cargarProgreso();
    }


    // =============================================================
    // CARGAR PROGRESO DEL USUARIO
    // =============================================================

    private void cargarProgreso() {

        FirebaseUser user =
                auth.getCurrentUser();

        if (user == null) {
            return;
        }

        String uid =
                user.getUid();


        // =========================================================
        // DATOS PRINCIPALES DEL USUARIO
        // =========================================================

        db.collection("usuarios")
                .document(uid)
                .get()

                .addOnSuccessListener(documentSnapshot -> {

                    if (!documentSnapshot.exists()) {

                        Toast.makeText(
                                ProfileActivity.this,
                                "No existe el perfil de este usuario en Firestore",
                                Toast.LENGTH_LONG
                        ).show();

                        return;
                    }


                    // =================================================
                    // XP
                    // =================================================

                    Long xp =
                            documentSnapshot.getLong("xp");


                    // =================================================
                    // NIVEL
                    // =================================================

                    Long nivel =
                            documentSnapshot.getLong("nivel");


                    // =================================================
                    // RACHA
                    // =================================================

                    Long racha =
                            documentSnapshot.getLong("racha");


                    int xpValor =
                            xp != null
                                    ? xp.intValue()
                                    : 0;

                    int nivelValor =
                            nivel != null
                                    ? nivel.intValue()
                                    : 1;

                    int rachaValor =
                            racha != null
                                    ? racha.intValue()
                                    : 0;


                    // =================================================
                    // AHORA OBTENEMOS LAS PREGUNTAS RESPONDIDAS
                    // =================================================

                    db.collection("usuarios")
                            .document(uid)
                            .collection("preguntasRespondidas")
                            .get()

                            .addOnSuccessListener(
                                    preguntasSnapshot -> {

                                        int preguntasValor =
                                                preguntasSnapshot.size();


                                        // =================================================
                                        // MOSTRAR ESTADÍSTICAS
                                        // =================================================

                                        tvProgress.setText(

                                                "🏆 Nivel "
                                                        + nivelValor

                                                        + "\n\n⭐ "
                                                        + xpValor
                                                        + " XP"

                                                        + "\n\n🔥 "
                                                        + rachaValor
                                                        + " días de racha"

                                                        + "\n\n🧠 "
                                                        + preguntasValor
                                                        + " preguntas respondidas"
                                        );
                                    })

                            .addOnFailureListener(e -> {

                                tvProgress.setText(

                                        "🏆 Nivel "
                                                + nivelValor

                                                + "\n\n⭐ "
                                                + xpValor
                                                + " XP"

                                                + "\n\n🔥 "
                                                + rachaValor
                                                + " días de racha"

                                                + "\n\n🧠 0 preguntas respondidas"
                                );
                            });

                })

                .addOnFailureListener(e -> {

                    Toast.makeText(
                            ProfileActivity.this,
                            "Error Firestore: "
                                    + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }
}
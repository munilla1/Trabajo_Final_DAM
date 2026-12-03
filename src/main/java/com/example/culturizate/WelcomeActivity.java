package com.example.culturizate;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;


import android.widget.TextView;
import android.widget.Button;
import android.content.Intent;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import android.widget.Toast;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import android.widget.ProgressBar;


public class WelcomeActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private TextView tvEmail;
    private TextView tvAvatar;
    private TextView tvLevel;
    private TextView tvXp;
    private TextView tvQuestions;
    private TextView tvTotalXp;

    private ProgressBar progressXp;

    private Button btnStartQuestions;
    // private Button btnExplore;
    private Button btnProfile;
    private Button btnLogout;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);


        // =========================================================
        // FIREBASE
        // =========================================================

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();


        // =========================================================
        // COMPROBAR USUARIO
        // =========================================================

        FirebaseUser user = mAuth.getCurrentUser();

        if (user == null) {

            irAlLogin();
            return;
        }


        // =========================================================
        // CREAR USUARIO EN FIRESTORE SI NO EXISTE
        // =========================================================

        FirestoreManager firestoreManager =
                new FirestoreManager();

        firestoreManager.crearUsuarioSiNoExiste();


        // =========================================================
        // ENLAZAR VISTAS
        // =========================================================

        tvEmail = findViewById(R.id.tvEmail);
        tvAvatar = findViewById(R.id.tvAvatar);

        tvLevel = findViewById(R.id.tvLevel);
        tvXp = findViewById(R.id.tvTotalXp);
        tvQuestions = findViewById(R.id.tvQuestions);
        tvTotalXp = findViewById(R.id.tvTotalXp);

        progressXp = findViewById(R.id.progressXp);

        btnStartQuestions = findViewById(R.id.btnStartQuestions);
       // btnExplore = findViewById(R.id.btnExplore);
        btnProfile = findViewById(R.id.btnProfile);
        btnLogout = findViewById(R.id.btnLogout);


        // =========================================================
        // DATOS DEL USUARIO
        // =========================================================

        if (user.getEmail() != null) {

            String email = user.getEmail();

            tvEmail.setText(email);

            if (!email.isEmpty()) {

                String inicial = email
                        .substring(0, 1)
                        .toUpperCase();

                tvAvatar.setText(inicial);
            }
        }


        // =========================================================
        // CARGAR PROGRESO DEL USUARIO
        // =========================================================

        cargarDatosUsuario();


        // =========================================================
        // 🎯 COMENZAR PREGUNTAS
        // =========================================================

        btnStartQuestions.setOnClickListener(v -> {

            Intent intent =
                    new Intent(
                            WelcomeActivity.this,
                            LessonActivity.class
                    );

            startActivity(intent);
        });


        // =========================================================
        // 🔎 EXPLORAR PREGUNTAS
        // =========================================================

        /*btnExplore.setOnClickListener(v -> {

            Intent intent =
                    new Intent(
                            WelcomeActivity.this,
                            ExploreActivity.class
                    );

            startActivity(intent);
        });*/


        // =========================================================
        // 👤 MI PERFIL
        // =========================================================

        btnProfile.setOnClickListener(v -> {

            Intent intent =
                    new Intent(
                            WelcomeActivity.this,
                            ProfileActivity.class
                    );

            startActivity(intent);
        });


        // =========================================================
        // 🚪 CERRAR SESIÓN
        // =========================================================

        btnLogout.setOnClickListener(v -> {

            mAuth.signOut();

            Toast.makeText(
                    WelcomeActivity.this,
                    "Sesión cerrada",
                    Toast.LENGTH_SHORT
            ).show();

            irAlLogin();
        });
    }


    // =============================================================
    // CARGAR DATOS DEL USUARIO
    // =============================================================

    private void cargarDatosUsuario() {

        FirebaseUser user =
                mAuth.getCurrentUser();

        if (user == null) {
            return;
        }

        String uid =
                user.getUid();


        db.collection("usuarios")
                .document(uid)
                .get()

                .addOnSuccessListener(documentSnapshot -> {

                    if (!documentSnapshot.exists()) {

                        Toast.makeText(
                                WelcomeActivity.this,
                                "No existe el perfil del usuario",
                                Toast.LENGTH_LONG
                        ).show();

                        return;
                    }


                    // =================================================
                    // XP
                    // =================================================

                    Long xpLong =
                            documentSnapshot.getLong("xp");

                    int xp = 0;

                    if (xpLong != null) {
                        xp = xpLong.intValue();
                    }


                    // =================================================
                    // NIVEL
                    // =================================================

                    Long nivelLong =
                            documentSnapshot.getLong("nivel");

                    int nivel = 1;

                    if (nivelLong != null) {
                        nivel = nivelLong.intValue();
                    }


                    // =================================================
                    // MOSTRAR NIVEL
                    // =================================================

                    tvLevel.setText(
                            "Nivel " +
                                    nivel +
                                    " · " +
                                    obtenerNombreNivel(nivel)
                    );


                    // =================================================
                    // XP TOTAL
                    // =================================================

                    tvTotalXp.setText(
                            String.valueOf(xp)
                    );


                    // =================================================
                    // XP DEL NIVEL ACTUAL
                    // =================================================

                    int xpNivel =
                            xp % 100;

                    tvXp.setText(
                            xpNivel +
                                    " / 100 XP"
                    );


                    // =================================================
                    // BARRA DE PROGRESO
                    // =================================================

                    progressXp.setProgress(
                            xpNivel
                    );


                    // =================================================
                    // PREGUNTAS RESPONDIDAS
                    // =================================================

                    cargarNumeroPreguntasRespondidas(uid);

                })

                .addOnFailureListener(e -> {

                    Toast.makeText(
                            WelcomeActivity.this,
                            "Error cargando perfil: "
                                    + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }


    // =============================================================
    // CONTAR PREGUNTAS RESPONDIDAS
    // =============================================================

    private void cargarNumeroPreguntasRespondidas(
            String uid
    ) {

        db.collection("usuarios")
                .document(uid)
                .collection("preguntasRespondidas")
                .get()

                .addOnSuccessListener(querySnapshot -> {

                    int cantidad =
                            querySnapshot.size();

                    tvQuestions.setText(
                            String.valueOf(cantidad)
                    );
                })

                .addOnFailureListener(e -> {

                    tvQuestions.setText("0");
                });
    }


    // =============================================================
    // NOMBRE DEL NIVEL
    // =============================================================

    private String obtenerNombreNivel(int nivel) {

        if (nivel <= 1) {

            return "Principiante 🌱";

        } else if (nivel == 2) {

            return "Aprendiz 📚";

        } else if (nivel == 3) {

            return "Explorador 🔎";

        } else if (nivel == 4) {

            return "Conocedor 🧠";

        } else if (nivel == 5) {

            return "Experto ⭐";

        } else {

            return "Maestro 🏆";
        }
    }


    // =============================================================
    // ACTUALIZAR DATOS AL VOLVER A LA PANTALLA
    // =============================================================

    @Override
    protected void onResume() {

        super.onResume();

        FirebaseUser user =
                mAuth.getCurrentUser();

        if (user != null) {

            cargarDatosUsuario();
        }
    }


    // =============================================================
    // IR AL LOGIN
    // =============================================================

    private void irAlLogin() {

        Intent intent =
                new Intent(
                        WelcomeActivity.this,
                        LoginActivity.class
                );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);

        finish();
    }
}
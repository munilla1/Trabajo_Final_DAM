package com.example.culturizate;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;


import java.util.ArrayList;

import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;


public class LessonActivity extends AppCompatActivity {

    // =============================================================
    // FIREBASE
    // =============================================================

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;


    // =============================================================
    // VISTAS
    // =============================================================

    private RadioGroup rgAnswers;

    private RadioButton rbAnswer1;
    private RadioButton rbAnswer2;
    private RadioButton rbAnswer3;

    private TextView tvQuestion;
    private TextView tvFeedback;

    private Button btnCheckAnswer;
    private Button btnBack;


    // =============================================================
    // ESTADO DE LA PREGUNTA
    // =============================================================

    private String preguntaActualId;

    private int respuestaCorrectaIndex = -1;

    private boolean respuestaComprobada = false;


    // =============================================================
    // ID DE PREGUNTA RECIBIDA
    // =============================================================

    private String preguntaIdRecibida;


    // =============================================================
    // ON CREATE
    // =============================================================

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_lesson);


        // =========================================================
        // FIREBASE
        // =========================================================

        mAuth = FirebaseAuth.getInstance();

        db = FirebaseFirestore.getInstance();


        // =========================================================
        // COMPROBAR USUARIO
        // =========================================================

        FirebaseUser user =
                mAuth.getCurrentUser();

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
        // ENLAZAR VISTAS
        // =========================================================

        rgAnswers =
                findViewById(R.id.rgAnswers);

        rbAnswer1 =
                findViewById(R.id.rbAnswer1);

        rbAnswer2 =
                findViewById(R.id.rbAnswer2);

        rbAnswer3 =
                findViewById(R.id.rbAnswer3);

        tvQuestion =
                findViewById(R.id.tvQuestion);

        tvFeedback =
                findViewById(R.id.tvFeedback);

        btnCheckAnswer =
                findViewById(R.id.btnCheckAnswer);

        btnBack =
                findViewById(R.id.btnBackLesson);


        // =========================================================
        // OBTENER ID DE PREGUNTA SI SE RECIBIÓ
        // =========================================================

        Intent intent =
                getIntent();

        if (intent != null) {

            preguntaIdRecibida =
                    intent.getStringExtra("preguntaId");
        }


        // =========================================================
        // CARGAR PREGUNTA
        // =========================================================

        if (preguntaIdRecibida != null
                && !preguntaIdRecibida.isEmpty()) {

            cargarPreguntaPorId(
                    preguntaIdRecibida
            );

        } else {

            cargarPreguntaAleatoria();
        }


        // =========================================================
        // BOTÓN COMPROBAR
        // =========================================================

        btnCheckAnswer.setOnClickListener(v -> {

            comprobarRespuesta();
        });


        // =========================================================
        // BOTÓN VOLVER
        // =========================================================

        btnBack.setOnClickListener(v -> {

            finish();
        });
    }


    // =============================================================
    // CARGAR PREGUNTA ALEATORIA
    // =============================================================

    private void cargarPreguntaAleatoria() {

        FirebaseUser user =
                mAuth.getCurrentUser();

        if (user == null) {
            return;
        }

        String uid =
                user.getUid();


        // =========================================================
        // OBTENER PREGUNTAS YA RESPONDIDAS
        // =========================================================

        db.collection("usuarios")
                .document(uid)
                .collection("preguntasRespondidas")
                .get()

                .addOnSuccessListener(
                        progresoSnapshot -> {

                            Set<String> preguntasRespondidas =
                                    new HashSet<>();


                            // =================================================
                            // GUARDAR IDS DE PREGUNTAS RESPONDIDAS
                            // =================================================

                            for (
                                    DocumentSnapshot document
                                    : progresoSnapshot.getDocuments()
                            ) {

                                preguntasRespondidas.add(
                                        document.getId()
                                );
                            }


                            // =================================================
                            // OBTENER TODAS LAS PREGUNTAS
                            // =================================================

                            db.collection("preguntas")
                                    .get()

                                    .addOnSuccessListener(
                                            preguntasSnapshot -> {

                                                List<DocumentSnapshot>
                                                        disponibles =
                                                        new ArrayList<>();


                                                // =================================================
                                                // FILTRAR PREGUNTAS YA RESPONDIDAS
                                                // =================================================

                                                for (
                                                        DocumentSnapshot pregunta
                                                        : preguntasSnapshot.getDocuments()
                                                ) {

                                                    if (
                                                            !preguntasRespondidas
                                                                    .contains(
                                                                            pregunta.getId()
                                                                    )
                                                    ) {

                                                        disponibles.add(
                                                                pregunta
                                                        );
                                                    }
                                                }


                                                // =================================================
                                                // NO HAY PREGUNTAS DISPONIBLES
                                                // =================================================

                                                if (disponibles.isEmpty()) {

                                                    mostrarTodasCompletadas();

                                                    return;
                                                }


                                                // =================================================
                                                // ELEGIR PREGUNTA ALEATORIA
                                                // =================================================

                                                Collections.shuffle(
                                                        disponibles
                                                );

                                                DocumentSnapshot pregunta =
                                                        disponibles.get(0);


                                                mostrarPregunta(
                                                        pregunta
                                                );
                                            })

                                    .addOnFailureListener(e -> {

                                        Toast.makeText(
                                                LessonActivity.this,
                                                "Error cargando preguntas: "
                                                        + e.getMessage(),
                                                Toast.LENGTH_LONG
                                        ).show();
                                    });
                        })

                .addOnFailureListener(e -> {

                    Toast.makeText(
                            LessonActivity.this,
                            "Error cargando tu progreso: "
                                    + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }


    // =============================================================
    // CARGAR PREGUNTA POR ID
    // =============================================================

    private void cargarPreguntaPorId(
            String preguntaId
    ) {

        db.collection("preguntas")
                .document(preguntaId)
                .get()

                .addOnSuccessListener(
                        documentSnapshot -> {

                            if (!documentSnapshot.exists()) {

                                Toast.makeText(
                                        LessonActivity.this,
                                        "La pregunta no existe",
                                        Toast.LENGTH_LONG
                                ).show();

                                return;
                            }


                            mostrarPregunta(
                                    documentSnapshot
                            );
                        })

                .addOnFailureListener(e -> {

                    Toast.makeText(
                            LessonActivity.this,
                            "Error cargando pregunta: "
                                    + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }


    // =============================================================
    // MOSTRAR PREGUNTA
    // =============================================================

    private void mostrarPregunta(
            DocumentSnapshot pregunta
    ) {

        preguntaActualId =
                pregunta.getId();


        // =========================================================
        // REINICIAR ESTADO
        // =========================================================

        respuestaComprobada = false;

        respuestaCorrectaIndex = -1;


        // =========================================================
        // LIMPIAR RESPUESTAS
        // =========================================================

        rgAnswers.clearCheck();


        rbAnswer1.setText("");

        rbAnswer2.setText("");

        rbAnswer3.setText("");

        rbAnswer3.setText("");


        // =========================================================
        // LIMPIAR FEEDBACK
        // =========================================================

        tvFeedback.setText("");


        // =========================================================
        // RESTAURAR BOTÓN
        // =========================================================

        btnCheckAnswer.setText(
                "Comprobar respuesta"
        );


        // =========================================================
        // MOSTRAR PREGUNTA
        // =========================================================

        String textoPregunta =
                pregunta.getString("pregunta");

        if (textoPregunta != null) {

            tvQuestion.setText(
                    textoPregunta
            );
        }


        // =========================================================
        // CARGAR RESPUESTAS
        // =========================================================

        cargarRespuestas(
                preguntaActualId
        );
    }


    // =============================================================
    // CARGAR RESPUESTAS
    // =============================================================

    private void cargarRespuestas(
            String preguntaId
    ) {

        db.collection("respuestas")
                .whereEqualTo(
                        "preguntaId",
                        preguntaId
                )
                .get()

                .addOnSuccessListener(
                        respuestasSnapshot -> {

                            if (
                                    respuestasSnapshot.size()
                                            != 3
                            ) {

                                Toast.makeText(
                                        LessonActivity.this,
                                        "Esta pregunta debe tener exactamente 3 respuestas",
                                        Toast.LENGTH_LONG
                                ).show();

                                return;
                            }


                            // =================================================
                            // CREAR LISTA
                            // =================================================

                            List<DocumentSnapshot> respuestas =
                                    new ArrayList<>(
                                            respuestasSnapshot
                                                    .getDocuments()
                                    );


                            // =================================================
                            // MEZCLAR RESPUESTAS
                            // =================================================

                            Collections.shuffle(
                                    respuestas
                            );


                            // =================================================
                            // MOSTRAR RESPUESTAS
                            // =================================================

                            for (
                                    int i = 0;
                                    i < respuestas.size();
                                    i++
                            ) {

                                DocumentSnapshot respuesta =
                                        respuestas.get(i);

                                String texto =
                                        respuesta.getString("texto");

                                Boolean correcta =
                                        respuesta.getBoolean("correcta");


                                if (i == 0) {

                                    rbAnswer1.setText(
                                            texto
                                    );

                                    if (
                                            Boolean.TRUE.equals(
                                                    correcta
                                            )
                                    ) {

                                        respuestaCorrectaIndex =
                                                0;
                                    }

                                } else if (i == 1) {

                                    rbAnswer2.setText(
                                            texto
                                    );

                                    if (
                                            Boolean.TRUE.equals(
                                                    correcta
                                            )
                                    ) {

                                        respuestaCorrectaIndex =
                                                1;
                                    }

                                } else {

                                    rbAnswer3.setText(
                                            texto
                                    );

                                    if (
                                            Boolean.TRUE.equals(
                                                    correcta
                                            )
                                    ) {

                                        respuestaCorrectaIndex =
                                                2;
                                    }
                                }
                            }


                            // =================================================
                            // COMPROBAR QUE EXISTE RESPUESTA CORRECTA
                            // =================================================

                            if (respuestaCorrectaIndex == -1) {

                                Toast.makeText(
                                        LessonActivity.this,
                                        "Esta pregunta no tiene una respuesta correcta",
                                        Toast.LENGTH_LONG
                                ).show();
                            }
                        })

                .addOnFailureListener(e -> {

                    Toast.makeText(
                            LessonActivity.this,
                            "Error cargando respuestas: "
                                    + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }


    // =============================================================
    // COMPROBAR RESPUESTA
    // =============================================================

    private void comprobarRespuesta() {

        // =========================================================
        // SI YA FUE RESPONDIDA CORRECTAMENTE
        // =========================================================

        if (respuestaComprobada) {

            cargarPreguntaAleatoria();

            return;
        }


        // =========================================================
        // OBTENER RESPUESTA SELECCIONADA
        // =========================================================

        int selectedId =
                rgAnswers.getCheckedRadioButtonId();


        if (selectedId == -1) {

            Toast.makeText(
                    this,
                    "Selecciona una respuesta",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }


        // =========================================================
        // DETERMINAR ÍNDICE SELECCIONADO
        // =========================================================

        int seleccionada;

        if (selectedId == R.id.rbAnswer1) {

            seleccionada = 0;

        } else if (selectedId == R.id.rbAnswer2) {

            seleccionada = 1;

        } else {

            seleccionada = 2;
        }


        // =========================================================
        // RESPUESTA CORRECTA
        // =========================================================

        if (
                seleccionada
                        == respuestaCorrectaIndex
        ) {

            respuestaComprobada = true;


            // =====================================================
            // MOSTRAR MENSAJE
            // =====================================================

            tvFeedback.setText(
                    "¡Correcto! Has ganado 50 XP 🎉"
            );


            // =====================================================
            // SUMAR XP
            // =====================================================

            sumarXP(50);


            // =====================================================
            // GUARDAR PREGUNTA RESPONDIDA
            // =====================================================

            guardarPreguntaRespondida();


            // =====================================================
            // ACTUALIZAR RACHA
            // =====================================================

            actualizarRacha();


            // =====================================================
            // CAMBIAR BOTÓN
            // =====================================================

            btnCheckAnswer.setText(
                    "Siguiente pregunta"
            );

        } else {

            // =====================================================
            // RESPUESTA INCORRECTA
            // =====================================================

            tvFeedback.setText(
                    "❌ Respuesta incorrecta. ¡Inténtalo de nuevo!"
            );
        }
    }


    // =============================================================
    // GUARDAR PREGUNTA RESPONDIDA
    // =============================================================

    private void guardarPreguntaRespondida() {

        FirebaseUser user =
                mAuth.getCurrentUser();

        if (user == null) {
            return;
        }

        String uid =
                user.getUid();


        db.collection("usuarios")
                .document(uid)
                .collection("preguntasRespondidas")
                .document(preguntaActualId)
                .set(
                        new java.util.HashMap<String, Object>() {{
                            put(
                                    "fecha",
                                    FieldValue.serverTimestamp()
                            );
                        }}
                );
    }


    // =============================================================
    // SUMAR XP
    // =============================================================

    private void sumarXP(
            int cantidadXP
    ) {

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

                .addOnSuccessListener(
                        documentSnapshot -> {

                            if (!documentSnapshot.exists()) {
                                return;
                            }


                            Long xpActualLong =
                                    documentSnapshot.getLong("xp");

                            int xpActual = 0;

                            if (xpActualLong != null) {

                                xpActual =
                                        xpActualLong.intValue();
                            }


                            // =================================================
                            // NUEVO XP
                            // =================================================

                            int nuevoXP =
                                    xpActual + cantidadXP;


                            // =================================================
                            // CALCULAR NIVEL
                            // =================================================

                            int nuevoNivel =
                                    (nuevoXP / 100) + 1;


                            // =================================================
                            // ACTUALIZAR FIRESTORE
                            // =================================================

                            db.collection("usuarios")
                                    .document(uid)
                                    .update(
                                            "xp",
                                            nuevoXP,
                                            "nivel",
                                            nuevoNivel
                                    );
                        })

                .addOnFailureListener(e -> {

                    Toast.makeText(
                            LessonActivity.this,
                            "Error actualizando XP",
                            Toast.LENGTH_SHORT
                    ).show();
                });
    }


    // =============================================================
    // 🔥 ACTUALIZAR RACHA
    // =============================================================

    private void actualizarRacha() {

        FirebaseUser user =
                mAuth.getCurrentUser();

        if (user == null) {
            return;
        }

        String uid =
                user.getUid();


        // =========================================================
        // OBTENER DATOS DEL USUARIO
        // =========================================================

        db.collection("usuarios")
                .document(uid)
                .get()

                .addOnSuccessListener(
                        documentSnapshot -> {

                            if (!documentSnapshot.exists()) {
                                return;
                            }


                            Long rachaLong =
                                    documentSnapshot.getLong("racha");


                            int rachaActual =
                                    rachaLong != null
                                            ? rachaLong.intValue()
                                            : 0;


                            com.google.firebase.Timestamp
                                    ultimaRespuesta =
                                    documentSnapshot.getTimestamp(
                                            "ultimaRespuesta"
                                    );


                            // =================================================
                            // FECHA ACTUAL
                            // =================================================

                            java.util.Calendar hoy =
                                    java.util.Calendar.getInstance();


                            // =================================================
                            // SI YA RESPONDIÓ HOY
                            // =================================================

                            if (
                                    ultimaRespuesta != null
                                            && esMismoDia(
                                            ultimaRespuesta,
                                            hoy
                                    )
                            ) {

                                // Ya cuenta como actividad de hoy.
                                // No aumentamos la racha.

                                return;
                            }


                            // =================================================
                            // SI RESPONDIÓ AYER
                            // =================================================

                            if (
                                    ultimaRespuesta != null
                                            && esAyer(
                                            ultimaRespuesta,
                                            hoy
                                    )
                            ) {

                                rachaActual++;

                            } else {

                                // =================================================
                                // NO RESPONDIÓ AYER
                                // =================================================

                                rachaActual = 1;
                            }


                            // =================================================
                            // GUARDAR RACHA
                            // =================================================

                            db.collection("usuarios")
                                    .document(uid)
                                    .update(
                                            "racha",
                                            rachaActual,
                                            "ultimaRespuesta",
                                            FieldValue.serverTimestamp()
                                    );


                            // =================================================
                            // MENSAJE
                            // =================================================

                            if (rachaActual == 1) {

                                Toast.makeText(
                                        LessonActivity.this,
                                        "🔥 ¡Has comenzado una nueva racha!",
                                        Toast.LENGTH_SHORT
                                ).show();

                            } else {

                                Toast.makeText(
                                        LessonActivity.this,
                                        "🔥 ¡Racha de "
                                                + rachaActual
                                                + " días!",
                                        Toast.LENGTH_SHORT
                                ).show();
                            }
                        })

                .addOnFailureListener(e -> {

                    Toast.makeText(
                            LessonActivity.this,
                            "No se pudo actualizar la racha",
                            Toast.LENGTH_SHORT
                    ).show();
                });
    }


    // =============================================================
    // COMPROBAR SI ES EL MISMO DÍA
    // =============================================================

    private boolean esMismoDia(
            com.google.firebase.Timestamp timestamp,
            java.util.Calendar hoy
    ) {

        java.util.Calendar fecha =
                java.util.Calendar.getInstance();

        fecha.setTime(
                timestamp.toDate()
        );


        return fecha.get(
                java.util.Calendar.YEAR
        )
                == hoy.get(
                java.util.Calendar.YEAR
        )

                && fecha.get(
                java.util.Calendar.DAY_OF_YEAR
        )
                == hoy.get(
                java.util.Calendar.DAY_OF_YEAR
        );
    }


    // =============================================================
    // COMPROBAR SI ES AYER
    // =============================================================

    private boolean esAyer(
            com.google.firebase.Timestamp timestamp,
            java.util.Calendar hoy
    ) {

        java.util.Calendar ayer =
                (java.util.Calendar) hoy.clone();


        ayer.add(
                java.util.Calendar.DAY_OF_YEAR,
                -1
        );


        java.util.Calendar fecha =
                java.util.Calendar.getInstance();

        fecha.setTime(
                timestamp.toDate()
        );


        return fecha.get(
                java.util.Calendar.YEAR
        )
                == ayer.get(
                java.util.Calendar.YEAR
        )

                && fecha.get(
                java.util.Calendar.DAY_OF_YEAR
        )
                == ayer.get(
                java.util.Calendar.DAY_OF_YEAR
        );
    }


    // =============================================================
    // TODAS LAS PREGUNTAS COMPLETADAS
    // =============================================================

    private void mostrarTodasCompletadas() {

        tvQuestion.setText(
                "🏆 ¡Has respondido todas las preguntas!"
        );

        rgAnswers.setVisibility(
                android.view.View.GONE
        );

        tvFeedback.setText(
                "Has completado todas las preguntas disponibles. 🎉"
        );

        btnCheckAnswer.setText(
                "Volver"
        );


        btnCheckAnswer.setOnClickListener(v -> {

            finish();
        });
    }
}
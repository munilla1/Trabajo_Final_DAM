package com.example.culturizate;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class FirestoreManager {

    private final FirebaseFirestore db;
    private final FirebaseAuth auth;

    public FirestoreManager() {
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
    }

    public void crearUsuarioSiNoExiste() {

        FirebaseUser user = auth.getCurrentUser();

        if (user == null) {
            return;
        }

        String uid = user.getUid();

        db.collection("usuarios")
                .document(uid)
                .get()
                .addOnSuccessListener(documentSnapshot -> {

                    if (!documentSnapshot.exists()) {

                        Map<String, Object> datosUsuario = new HashMap<>();

                        datosUsuario.put("xp", 0);
                        datosUsuario.put("nivel", 1);
                        datosUsuario.put("racha", 0);
                        datosUsuario.put("leccionesCompletadas", 0);

                        db.collection("usuarios")
                                .document(uid)
                                .set(datosUsuario);
                    }
                });
    }
}

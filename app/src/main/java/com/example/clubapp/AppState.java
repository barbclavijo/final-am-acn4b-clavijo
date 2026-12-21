package com.example.clubapp;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class AppState {

    public static class Registration {
        public final String sourceId;
        public final String name;
        public final String detail;
        public final String ticketId;

        public Registration(String sourceId, String name, String detail, String ticketId) {
            this.sourceId = sourceId;
            this.name = name;
            this.detail = detail;
            this.ticketId = ticketId;
        }
    }

    public interface OnLoadedListener {
        void onLoaded(boolean success);
    }

    private static AppState instance;

    private final List<Registration> registrations = new ArrayList<>();

    private AppState() {}

    public static AppState getInstance() {
        if (instance == null) {
            instance = new AppState();
        }
        return instance;
    }

    private CollectionReference registrationsCollection() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            return null;
        }
        return FirebaseFirestore.getInstance()
                .collection("socios")
                .document(user.getUid())
                .collection("inscripciones");
    }

    // trae las inscripciones
    public void load(OnLoadedListener listener) {
        CollectionReference collection = registrationsCollection();
        if (collection == null) {
            listener.onLoaded(false);
            return;
        }

        collection.orderBy("creadoEn").get()
                .addOnSuccessListener(snapshot -> {
                    registrations.clear();
                    for (QueryDocumentSnapshot doc : snapshot) {
                        registrations.add(new Registration(
                                doc.getId(),
                                doc.getString("nombre"),
                                doc.getString("detalle"),
                                doc.getString("ticket")
                        ));
                    }
                    listener.onLoaded(true);
                })
                .addOnFailureListener(e -> listener.onLoaded(false));
    }

    public List<Registration> getRegistrations() {
        return registrations;
    }

    public boolean isRegistered(String sourceId) {
        for (Registration registration : registrations) {
            if (registration.sourceId.equals(sourceId)) {
                return true;
            }
        }
        return false;
    }

    public void addRegistration(String sourceId, String name, String detail) {
        if (isRegistered(sourceId)) {
            return;
        }
        String ticketId = "#PAS-" + (1000 + new Random().nextInt(9000));
        registrations.add(new Registration(sourceId, name, detail, ticketId));

        CollectionReference collection = registrationsCollection();
        if (collection != null) {
            Map<String, Object> data = new HashMap<>();
            data.put("nombre", name);
            data.put("detalle", detail);
            data.put("ticket", ticketId);
            data.put("creadoEn", System.currentTimeMillis());
            collection.document(sourceId).set(data);
        }
    }

    public void removeRegistration(String sourceId) {
        registrations.removeIf(r -> r.sourceId.equals(sourceId));

        CollectionReference collection = registrationsCollection();
        if (collection != null) {
            collection.document(sourceId).delete();
        }
    }

    // vacía la copia local
    public void clear() {
        registrations.clear();
    }
}
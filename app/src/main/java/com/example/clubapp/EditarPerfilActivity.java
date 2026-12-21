package com.example.clubapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class EditarPerfilActivity extends AppCompatActivity {

    public static final String EXTRA_NOMBRE = "extra_nombre";
    public static final String EXTRA_DNI = "extra_dni";
    public static final String EXTRA_TELEFONO = "extra_telefono";

    private EditText etName;
    private EditText etDni;
    private EditText etPhone;
    private Button saveButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editar_perfil);

        etName = findViewById(R.id.et_edit_name);
        etDni = findViewById(R.id.et_edit_dni);
        etPhone = findViewById(R.id.et_edit_phone);
        saveButton = findViewById(R.id.btn_save_profile);

        // datos actuales desde Perfil
        etName.setText(getIntent().getStringExtra(EXTRA_NOMBRE));
        etDni.setText(getIntent().getStringExtra(EXTRA_DNI));
        etPhone.setText(getIntent().getStringExtra(EXTRA_TELEFONO));

        saveButton.setOnClickListener(v -> onSaveClick());
        findViewById(R.id.tv_cancel_edit).setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });
    }

    private void onSaveClick() {
        String name = etName.getText().toString().trim();
        String dni = etDni.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();

        if (name.isEmpty() || dni.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, R.string.error_empty_edit, Toast.LENGTH_LONG).show();
            return;
        }

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            return;
        }

        setLoading(true);

        // update
        FirebaseFirestore.getInstance()
                .collection("socios")
                .document(user.getUid())
                .update("nombre", name, "dni", dni, "telefono", phone)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, R.string.profile_updated, Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    Toast.makeText(this, R.string.error_saving_profile, Toast.LENGTH_LONG).show();
                });
    }

    private void setLoading(boolean loading) {
        saveButton.setEnabled(!loading);
        saveButton.setText(loading ? R.string.saving_profile : R.string.btn_save_profile);
    }
}
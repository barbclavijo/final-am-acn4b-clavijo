package com.example.clubapp;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Random;

public class RegisterActivity extends AppCompatActivity {

    private static final int MIN_PASSWORD_LENGTH = 6;

    private EditText etName;
    private EditText etDni;
    private EditText etPhone;
    private EditText etEmail;
    private EditText etPassword;
    private EditText etPasswordConfirm;
    private Button registerButton;

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mAuth = FirebaseAuth.getInstance();

        etName = findViewById(R.id.et_register_name);
        etDni = findViewById(R.id.et_register_dni);
        etPhone = findViewById(R.id.et_register_phone);
        etEmail = findViewById(R.id.et_register_email);
        etPassword = findViewById(R.id.et_register_password);
        etPasswordConfirm = findViewById(R.id.et_register_password_confirm);
        registerButton = findViewById(R.id.btn_register);

        registerButton.setOnClickListener(v -> onRegisterClick());
        findViewById(R.id.tv_back_to_login).setOnClickListener(v -> finish());
    }

    private void onRegisterClick() {
        String name = etName.getText().toString().trim();
        String dni = etDni.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();
        String passwordConfirm = etPasswordConfirm.getText().toString();

        if (name.isEmpty() || dni.isEmpty() || phone.isEmpty()
                || email.isEmpty() || password.isEmpty() || passwordConfirm.isEmpty()) {
            showToast(R.string.error_empty_register);
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showToast(R.string.error_invalid_email);
            return;
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            showToast(R.string.error_password_short);
            return;
        }
        if (!password.equals(passwordConfirm)) {
            showToast(R.string.error_password_mismatch);
            return;
        }

        setLoading(true);

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        saveMember(user, name, dni, phone, email);
                    } else {
                        setLoading(false);
                        Exception error = task.getException();
                        if (error instanceof FirebaseAuthUserCollisionException) {
                            showToast(R.string.error_email_in_use);
                        } else if (error instanceof FirebaseNetworkException) {
                            showToast(R.string.error_network);
                        } else {
                            showToast(R.string.error_register);
                        }
                    }
                });
    }

    private void saveMember(FirebaseUser user, String name, String dni, String phone, String email) {
        Socio socio = new Socio();
        socio.setNombre(name);
        socio.setDni(dni);
        socio.setTelefono(phone);
        socio.setEmail(email);
        socio.setNumeroSocio(generateMemberNumber());
        socio.setCategoria("Socio Pleno");
        socio.setVencimiento("31/12/2026");
        socio.setEstado("Vigente");

        FirebaseFirestore.getInstance()
                .collection("socios")
                .document(user.getUid())
                .set(socio)
                .addOnSuccessListener(unused -> {
                    showToast(R.string.register_success);
                    goToHome(user);
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    showToast(R.string.error_save_member);
                });
    }

    private String generateMemberNumber() {
        return String.valueOf(1000 + new Random().nextInt(9000));
    }

    private void goToHome(FirebaseUser user) {
        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra(LoginActivity.EXTRA_MEMBER_UID, user.getUid());
        intent.putExtra(LoginActivity.EXTRA_MEMBER_EMAIL, user.getEmail());
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void setLoading(boolean loading) {
        registerButton.setEnabled(!loading);
        registerButton.setText(loading ? R.string.creating_account : R.string.btn_register);
    }

    private void showToast(int messageResId) {
        Toast.makeText(this, messageResId, Toast.LENGTH_LONG).show();
    }
}
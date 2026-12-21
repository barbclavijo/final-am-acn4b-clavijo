package com.example.clubapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class PerfilActivity extends AppCompatActivity {

    private ImageView ivProfilePhoto;
    private TextView tvProfileName;
    private TextView tvProfileMemberNumber;
    private TextView tvProfileFullName;
    private TextView tvProfileDni;
    private TextView tvProfileEmail;
    private TextView tvProfilePhone;
    private Socio currentSocio;
    private TextView tvProfileStatus;
    private TextView tvMembershipCategory;
    private TextView tvMembershipExpiry;
    private TextView tvMembershipStatus;

    private final ActivityResultLauncher<String> pickImageLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    onImagePicked(uri);
                }
            });

    private final ActivityResultLauncher<Intent> editProfileLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK) {
                    loadSocio();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_perfil);

        ivProfilePhoto = findViewById(R.id.iv_profile_photo);
        ProfilePhoto.applyTo(this, ivProfilePhoto);

        tvProfileName = findViewById(R.id.tv_profile_name);
        tvProfileMemberNumber = findViewById(R.id.tv_profile_member_number);
        tvProfileFullName = findViewById(R.id.tv_profile_full_name);
        tvProfileDni = findViewById(R.id.tv_profile_dni);
        tvProfileEmail = findViewById(R.id.tv_profile_email);
        tvProfilePhone = findViewById(R.id.tv_profile_phone);
        tvProfileStatus = findViewById(R.id.tv_profile_status);
        tvMembershipCategory = findViewById(R.id.tv_membership_category);
        tvMembershipExpiry = findViewById(R.id.tv_membership_expiry);
        tvMembershipStatus = findViewById(R.id.tv_membership_status);
        loadSocio();

        ivProfilePhoto.setOnClickListener(v -> pickImageLauncher.launch("image/*"));
        findViewById(R.id.tv_change_photo).setOnClickListener(v -> pickImageLauncher.launch("image/*"));

        TextView editData = findViewById(R.id.tv_edit_data);
        editData.setOnClickListener(v -> onEditDataClick());

        Button logoutButton = findViewById(R.id.btn_logout);
        logoutButton.setOnClickListener(v -> onLogoutClick());

        findViewById(R.id.nav_home).setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        });
        findViewById(R.id.nav_activities).setOnClickListener(v ->
                startActivity(new Intent(this, ActividadesActivity.class))
        );
        findViewById(R.id.nav_events).setOnClickListener(v ->
                startActivity(new Intent(this, EventosActivity.class))
        );
    }

    private void loadSocio() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            return;
        }

        FirebaseFirestore.getInstance()
                .collection("socios")
                .document(user.getUid())
                .get()
                .addOnSuccessListener(document -> {
                    Socio socio = document.toObject(Socio.class);
                    if (socio == null) {
                        Toast.makeText(this, R.string.error_socio_not_found, Toast.LENGTH_LONG).show();
                        return;
                    }
                    showSocio(socio);
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, R.string.error_loading_profile, Toast.LENGTH_LONG).show()
                );
    }

    private void showSocio(Socio socio) {
        currentSocio = socio;
        tvProfileName.setText(socio.getNombre());
        tvProfileMemberNumber.setText(getString(R.string.member_number_format, socio.getNumeroSocio()));
        tvProfileFullName.setText(socio.getNombre());
        tvProfileDni.setText(socio.getDni());
        tvProfileEmail.setText(socio.getEmail());
        tvProfilePhone.setText(socio.getTelefono());
        tvMembershipCategory.setText(orDash(socio.getCategoria()));
        tvMembershipExpiry.setText(orDash(socio.getVencimiento()));
        tvMembershipStatus.setText(orDash(socio.getEstado()));
        tvProfileStatus.setText(getString(R.string.profile_status_format, orDash(socio.getEstado())));
    }

    private void onImagePicked(Uri uri) {
        if (uri == null) {
            return; // canceló la selección
        }
        if (ProfilePhoto.save(this, uri)) {
            ProfilePhoto.applyTo(this, ivProfilePhoto);
            Toast.makeText(this, R.string.photo_updated, Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, R.string.photo_error, Toast.LENGTH_SHORT).show();
        }
    }

    private void onLogoutClick() {
        AppState.getInstance().clear();
        FirebaseAuth.getInstance().signOut();
        getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE)
                .edit()
                .putBoolean(LoginActivity.PREF_REMEMBER_SESSION, false)
                .apply();

        Intent intent = new Intent(PerfilActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void onEditDataClick() {
        if (currentSocio == null) {
            Toast.makeText(this, R.string.error_loading_profile, Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(this, EditarPerfilActivity.class);
        intent.putExtra(EditarPerfilActivity.EXTRA_NOMBRE, currentSocio.getNombre());
        intent.putExtra(EditarPerfilActivity.EXTRA_DNI, currentSocio.getDni());
        intent.putExtra(EditarPerfilActivity.EXTRA_TELEFONO, currentSocio.getTelefono());
        editProfileLauncher.launch(intent);
    }

    private String orDash(String value) {
        return (value == null || value.isEmpty()) ? getString(R.string.placeholder_dash) : value;
    }
}
package com.example.clubapp;

import android.content.Context;
import android.net.Uri;
import android.widget.ImageView;

import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.signature.ObjectKey;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class ProfilePhoto {

    // un archivo por usuario, identificado con su uid
    private static File getFile(Context context) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        String uid = (user != null) ? user.getUid() : "guest";
        return new File(context.getFilesDir(), "profile_photo_" + uid + ".jpg");
    }

    // copia la imagen
    public static boolean save(Context context, Uri source) {
        try (InputStream in = context.getContentResolver().openInputStream(source);
             OutputStream out = new FileOutputStream(getFile(context))) {
            if (in == null) {
                return false;
            }
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    // muestra la foto del usuario o un ícono
    public static void applyTo(Context context, ImageView imageView) {
        File file = getFile(context);
        if (!file.exists()) {
            int padding = context.getResources()
                    .getDimensionPixelSize(R.dimen.avatar_placeholder_padding);
            imageView.setBackgroundResource(R.drawable.bg_icon_circle);
            imageView.setPadding(padding, padding, padding, padding);
            imageView.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            imageView.setImageResource(R.drawable.ic_profile);
            imageView.setColorFilter(ContextCompat.getColor(context, R.color.primary));
            return;
        }

        imageView.setBackground(null);
        imageView.setPadding(0, 0, 0, 0);
        imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        imageView.clearColorFilter();
        Glide.with(context)
                .load(file)
                .signature(new ObjectKey(file.lastModified()))
                .into(imageView);
    }
}
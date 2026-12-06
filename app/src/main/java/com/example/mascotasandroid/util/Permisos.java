package com.example.mascotasandroid.util;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;

import androidx.activity.result.ActivityResultLauncher;
import androidx.core.content.ContextCompat;

public final class Permisos {

    private Permisos() {
    }

    public static boolean tienePermisoCamara(Context contexto) {
        return ContextCompat.checkSelfPermission(contexto, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED;
    }

    public static void solicitarCamara(ActivityResultLauncher<String> launcher) {
        launcher.launch(Manifest.permission.CAMERA);
    }
}

package com.example.mascotasandroid.util;

import android.content.Context;
import android.net.Uri;

import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public final class Archivos {

    private static final String PREFIJO = "mascota_";

    private Archivos() {
    }

    public static File crearTemporalImagen(Context contexto) throws IOException {
        return File.createTempFile(PREFIJO, ".jpg", contexto.getCacheDir());
    }

    public static File crearTemporalVideo(Context contexto) throws IOException {
        return File.createTempFile(PREFIJO, ".mp4", contexto.getCacheDir());
    }

    public static Uri uriParaArchivo(Context contexto, File archivo) {
        return FileProvider.getUriForFile(contexto, contexto.getPackageName() + ".fileprovider", archivo);
    }

    public static void copiarUriAArchivo(Context contexto, Uri uri, File destino) throws IOException {
        try (InputStream fuente = contexto.getContentResolver().openInputStream(uri)) {
            if (fuente == null) {
                throw new IOException("No se pudo abrir el archivo seleccionado");
            }
            try (OutputStream salida = new FileOutputStream(destino)) {
                byte[] buffer = new byte[16 * 1024];
                int leidos;
                while ((leidos = fuente.read(buffer)) != -1) {
                    salida.write(buffer, 0, leidos);
                }
                salida.flush();
            }
        }
    }

    public static String mimeDe(File archivo) {
        return archivo.getName().endsWith(".mp4") ? "video/mp4" : "image/jpeg";
    }

    public static void limpiarTemporales(Context contexto) {
        File[] archivos = contexto.getCacheDir().listFiles();
        if (archivos == null) {
            return;
        }
        for (File archivo : archivos) {
            if (archivo.getName().startsWith(PREFIJO) && archivo.isFile()) {
                archivo.delete();
            }
        }
    }
}

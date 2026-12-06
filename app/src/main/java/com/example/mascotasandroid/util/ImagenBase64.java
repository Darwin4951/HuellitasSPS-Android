package com.example.mascotasandroid.util;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.util.Base64;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;

public final class ImagenBase64 {
    private static final int LADO_MAXIMO = 1280;
    private static final int CALIDAD_JPEG = 82;

    private ImagenBase64() {}

    public static String codificar(File archivo) throws IOException {
        String ruta = archivo.getAbsolutePath();
        BitmapFactory.Options opciones = new BitmapFactory.Options();
        opciones.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(ruta, opciones);
        int ladoMayor = Math.max(opciones.outWidth, opciones.outHeight);
        if (ladoMayor <= 0) {
            throw new IOException("No se pudo leer la imagen.");
        }

        opciones.inSampleSize = 1;
        while (ladoMayor / opciones.inSampleSize > LADO_MAXIMO * 2) {
            opciones.inSampleSize *= 2;
        }
        opciones.inJustDecodeBounds = false;
        Bitmap imagen = BitmapFactory.decodeFile(ruta, opciones);
        if (imagen == null) {
            throw new IOException("No se pudo abrir la imagen.");
        }

        Bitmap preparada = imagen;
        try (ByteArrayOutputStream salida = new ByteArrayOutputStream()) {
            float escala = Math.min(1f, (float) LADO_MAXIMO /
                    Math.max(imagen.getWidth(), imagen.getHeight()));
            Matrix transformacion = orientacion(ruta);
            transformacion.postScale(escala, escala);
            if (!transformacion.isIdentity()) {
                preparada = Bitmap.createBitmap(imagen, 0, 0, imagen.getWidth(), imagen.getHeight(),
                        transformacion, true);
            }
            if (!preparada.compress(Bitmap.CompressFormat.JPEG, CALIDAD_JPEG, salida)) {
                throw new IOException("No se pudo comprimir la imagen como JPEG.");
            }
            return Base64.encodeToString(salida.toByteArray(), Base64.NO_WRAP);
        } finally {
            if (preparada != imagen) {
                preparada.recycle();
            }
            imagen.recycle();
        }
    }

    private static Matrix orientacion(String ruta) {
        Matrix matriz = new Matrix();
        try {
            ExifInterface exif = new ExifInterface(ruta);
            switch (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                case ExifInterface.ORIENTATION_FLIP_HORIZONTAL:
                    matriz.setScale(-1, 1);
                    break;
                case ExifInterface.ORIENTATION_ROTATE_180:
                    matriz.setRotate(180);
                    break;
                case ExifInterface.ORIENTATION_FLIP_VERTICAL:
                    matriz.setScale(1, -1);
                    break;
                case ExifInterface.ORIENTATION_TRANSPOSE:
                    matriz.setRotate(90);
                    matriz.postScale(-1, 1);
                    break;
                case ExifInterface.ORIENTATION_ROTATE_90:
                    matriz.setRotate(90);
                    break;
                case ExifInterface.ORIENTATION_TRANSVERSE:
                    matriz.setRotate(-90);
                    matriz.postScale(-1, 1);
                    break;
                case ExifInterface.ORIENTATION_ROTATE_270:
                    matriz.setRotate(-90);
                    break;
                default:
                    break;
            }
        } catch (IOException ignorada) {
            // Algunos formatos no tienen metadatos de orientación.
        }
        return matriz;
    }
}

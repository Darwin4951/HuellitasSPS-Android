package com.example.mascotasandroid.util;

import android.content.Context;

import com.example.mascotasandroid.R;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;

import retrofit2.Response;

public final class ErrorUtil {

    private ErrorUtil() {
    }

    public static String mensaje(Context contexto, Throwable fallo, Response<?> respuesta) {
        if (respuesta != null && !respuesta.isSuccessful()) {
            String detalle = extraerDetalle(respuesta);
            String base;
            switch (respuesta.code()) {
                case 400:
                    base = contexto.getString(R.string.error_400);
                    break;
                case 404:
                    base = contexto.getString(R.string.error_404);
                    break;
                case 409:
                    base = contexto.getString(R.string.error_409);
                    break;
                case 413:
                    base = contexto.getString(R.string.error_413);
                    break;
                case 415:
                    base = contexto.getString(R.string.error_415);
                    break;
                default:
                    base = contexto.getString(R.string.error_generico) + " (HTTP " + respuesta.code() + ")";
                    break;
            }
            return detalle.isEmpty() ? base : base + " " + detalle;
        }

        if (fallo instanceof IOException) {
            return contexto.getString(R.string.error_conexion);
        }
        if (fallo != null && fallo.getMessage() != null && !fallo.getMessage().isEmpty()) {
            return contexto.getString(R.string.error_generico) + " " + fallo.getMessage();
        }
        return contexto.getString(R.string.error_generico);
    }

    private static String extraerDetalle(Response<?> respuesta) {
        try {
            if (respuesta.errorBody() == null) {
                return "";
            }
            String cuerpo = respuesta.errorBody().string();
            JsonObject objeto = JsonParser.parseString(cuerpo).getAsJsonObject();
            String[] claves = {"detail", "message", "title"};
            for (String clave : claves) {
                if (objeto.has(clave) && !objeto.get(clave).isJsonNull()) {
                    String valor = objeto.get(clave).getAsString();
                    return valor == null ? "" : valor;
                }
            }
        } catch (Exception ignorado) {
            return "";
        }
        return "";
    }
}

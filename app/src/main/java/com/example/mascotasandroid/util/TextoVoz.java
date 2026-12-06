package com.example.mascotasandroid.util;

import android.content.Context;

import com.example.mascotasandroid.R;
import com.example.mascotasandroid.model.MascotaResponse;

import java.util.Locale;

public final class TextoVoz {

    private TextoVoz() {
    }

    public static String construirFicha(Context contexto, MascotaResponse mascota) {
        String especie = mascota.getEspecieNombre() == null ? "" : mascota.getEspecieNombre().toLowerCase(Locale.ROOT);
        String sexo = mascota.getSexo() == null ? "" : mascota.getSexo().toLowerCase(Locale.ROOT);
        boolean hembra = sexo.contains("hembra") || sexo.equals("h") || sexo.equals("femenino");

        String tipo;
        if (especie.contains("gato")) {
            tipo = contexto.getString(hembra ? R.string.voz_tipo_gata : R.string.voz_tipo_gato);
        } else if (especie.contains("perro")) {
            tipo = contexto.getString(hembra ? R.string.voz_tipo_perra : R.string.voz_tipo_perro);
        } else {
            tipo = contexto.getString(R.string.voz_tipo_mascota);
        }

        String articulo = contexto.getString(hembra ? R.string.voz_articulo_hembra : R.string.voz_articulo_macho);
        String palabraSexo = contexto.getString(hembra ? R.string.voz_hembra : R.string.voz_macho);
        String tamaño = mascota.getTamano() == null ? "" : mascota.getTamano().toLowerCase(Locale.ROOT);
        String vacunada = contexto.getString(mascota.isVacunada() ? R.string.voz_vacunada : R.string.voz_no_vacunada);
        String esterilizada = contexto.getString(mascota.isEsterilizada() ? R.string.voz_esterilizada : R.string.voz_no_esterilizada);

        String frase = contexto.getString(R.string.voz_ficha,
                mascota.getNombre(),
                articulo,
                tipo,
                palabraSexo,
                Edad.formatear(contexto, mascota.getEdadMeses()),
                tamaño,
                vacunada,
                esterilizada);

        if (mascota.getHistoria() != null && !mascota.getHistoria().trim().isEmpty()) {
            frase += " " + contexto.getString(R.string.voz_historia, mascota.getHistoria().trim());
        }
        return frase;
    }
}

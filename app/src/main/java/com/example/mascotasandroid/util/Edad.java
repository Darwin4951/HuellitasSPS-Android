package com.example.mascotasandroid.util;

import android.content.Context;

import com.example.mascotasandroid.R;

public final class Edad {

    private Edad() {
    }

    public static String formatear(Context contexto, int meses) {
        if (meses <= 0) {
            return contexto.getString(R.string.edad_desconocida);
        }

        int anios = meses / 12;
        int mesesRestantes = meses % 12;
        String textoAnios = anios > 0
                ? contexto.getResources().getQuantityString(R.plurals.anios, anios, anios)
                : null;
        String textoMeses = mesesRestantes > 0
                ? contexto.getResources().getQuantityString(R.plurals.meses, mesesRestantes, mesesRestantes)
                : null;

        if (textoAnios != null && textoMeses != null) {
            return contexto.getString(R.string.edad_combinada, textoAnios, textoMeses);
        }
        return textoAnios != null ? textoAnios : textoMeses;
    }
}

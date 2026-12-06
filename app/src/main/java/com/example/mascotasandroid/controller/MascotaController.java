package com.example.mascotasandroid.controller;

import android.content.Context;

import com.example.mascotasandroid.model.Especie;
import com.example.mascotasandroid.model.MascotaRequest;
import com.example.mascotasandroid.model.MascotaResponse;
import com.example.mascotasandroid.model.PagedResponse;
import com.example.mascotasandroid.repository.MascotaRepository;

import java.io.File;
import java.util.List;

public class MascotaController {

    private final MascotaRepository repositorio;

    public MascotaController(Context contexto) {
        this.repositorio = new MascotaRepository(contexto);
    }

    public void listar(String busqueda, int pagina, int tamanioPagina, Integer especieId,
                       String tamano, String estado,
                       Callback<PagedResponse<MascotaResponse>> callback) {
        repositorio.listar(busqueda, pagina, tamanioPagina, especieId, tamano, estado, callback);
    }

    public void listarEspecies(Callback<List<Especie>> callback) {
        repositorio.listarEspecies(callback);
    }

    public void obtener(int id, Callback<MascotaResponse> callback) {
        repositorio.obtener(id, callback);
    }

    public void crear(MascotaRequest request, Callback<MascotaResponse> callback) {
        repositorio.crear(request, callback);
    }

    public void actualizar(int id, MascotaRequest request, Callback<MascotaResponse> callback) {
        repositorio.actualizar(id, request, callback);
    }

    public void eliminar(int id, Callback<Void> callback) {
        repositorio.eliminar(id, callback);
    }

    public void cambiarEstado(int id, String estado, Callback<MascotaResponse> callback) {
        repositorio.cambiarEstado(id, estado, callback);
    }

    public void subirImagen(int id, File archivo, ProgressCallback progreso,
                            Callback<MascotaResponse> callback) {
        repositorio.subirImagen(id, archivo, progreso, callback);
    }

    public void subirVideo(int id, File archivo, ProgressCallback progreso,
                           Callback<MascotaResponse> callback) {
        repositorio.subirVideo(id, archivo, progreso, callback);
    }
}

package com.example.mascotasandroid.network;

import com.example.mascotasandroid.model.Especie;
import com.example.mascotasandroid.model.MascotaRequest;
import com.example.mascotasandroid.model.MascotaResponse;
import com.example.mascotasandroid.model.PagedResponse;

import java.util.List;
import java.util.Map;

import okhttp3.MultipartBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Part;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    @GET("mascotas")
    Call<PagedResponse<MascotaResponse>> listarMascotas(
            @Query("search") String search,
            @Query("page") Integer page,
            @Query("pageSize") Integer pageSize,
            @Query("especieId") Integer especieId,
            @Query("tamano") String tamano,
            @Query("estado") String estado
    );

    @GET("mascotas/{id}")
    Call<MascotaResponse> obtenerMascota(@Path("id") int id);

    @POST("mascotas")
    Call<MascotaResponse> crearMascota(@Body MascotaRequest request);

    @PUT("mascotas/{id}")
    Call<MascotaResponse> actualizarMascota(@Path("id") int id, @Body MascotaRequest request);

    @DELETE("mascotas/{id}")
    Call<Void> eliminarMascota(@Path("id") int id);

    @PATCH("mascotas/{id}/estado")
    Call<MascotaResponse> cambiarEstado(@Path("id") int id, @Body Map<String, String> body);

    @GET("especies")
    Call<List<Especie>> listarEspecies();

    @Multipart
    @PUT("mascotas/{id}/imagen")
    Call<MascotaResponse> subirImagen(@Path("id") int id, @Part MultipartBody.Part archivo);

    @Multipart
    @PUT("mascotas/{id}/video")
    Call<MascotaResponse> subirVideo(@Path("id") int id, @Part MultipartBody.Part archivo);

    @GET("mascotas/{id}/imagen")
    Call<ResponseBody> obtenerImagen(@Path("id") int id);

    @DELETE("mascotas/{id}/imagen")
    Call<Void> eliminarImagen(@Path("id") int id);

    @GET("mascotas/{id}/video")
    Call<ResponseBody> obtenerVideo(@Path("id") int id);

    @DELETE("mascotas/{id}/video")
    Call<Void> eliminarVideo(@Path("id") int id);
}

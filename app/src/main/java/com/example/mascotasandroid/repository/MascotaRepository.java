package com.example.mascotasandroid.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.example.mascotasandroid.controller.Callback;
import com.example.mascotasandroid.controller.ProgressCallback;
import com.example.mascotasandroid.model.Especie;
import com.example.mascotasandroid.model.MascotaRequest;
import com.example.mascotasandroid.model.MascotaResponse;
import com.example.mascotasandroid.model.PagedResponse;
import com.example.mascotasandroid.network.ApiClient;
import com.example.mascotasandroid.network.ApiService;
import com.example.mascotasandroid.util.Archivos;
import com.example.mascotasandroid.util.ErrorUtil;
import com.example.mascotasandroid.util.ProgressRequestBody;

import java.io.File;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Response;

public class MascotaRepository {

    private final Context contexto;
    private final ApiService api;
    private final Handler principal = new Handler(Looper.getMainLooper());

    public MascotaRepository(Context contexto) {
        this.contexto = contexto.getApplicationContext();
        this.api = ApiClient.getApi();
    }

    public void listar(String busqueda, int pagina, int tamanioPagina, Integer especieId,
                       String tamano, String estado,
                       Callback<PagedResponse<MascotaResponse>> callback) {
        api.listarMascotas(vacioANulo(busqueda), pagina, tamanioPagina,
                especieId, vacioANulo(tamano), estado == null ? null : estado.trim())
                .enqueue(new retrofit2.Callback<PagedResponse<MascotaResponse>>() {
                    @Override
                    public void onResponse(Call<PagedResponse<MascotaResponse>> call,
                                           Response<PagedResponse<MascotaResponse>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            exito(callback, response.body());
                        } else {
                            fallo(callback, null, response);
                        }
                    }

                    @Override
                    public void onFailure(Call<PagedResponse<MascotaResponse>> call, Throwable t) {
                        fallo(callback, t, null);
                    }
                });
    }

    public void listarEspecies(Callback<List<Especie>> callback) {
        api.listarEspecies().enqueue(new retrofit2.Callback<List<Especie>>() {
            @Override
            public void onResponse(Call<List<Especie>> call, Response<List<Especie>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    exito(callback, response.body());
                } else {
                    fallo(callback, null, response);
                }
            }

            @Override
            public void onFailure(Call<List<Especie>> call, Throwable t) {
                fallo(callback, t, null);
            }
        });
    }

    public void obtener(int id, Callback<MascotaResponse> callback) {
        api.obtenerMascota(id).enqueue(new retrofit2.Callback<MascotaResponse>() {
            @Override
            public void onResponse(Call<MascotaResponse> call, Response<MascotaResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    exito(callback, response.body());
                } else {
                    fallo(callback, null, response);
                }
            }

            @Override
            public void onFailure(Call<MascotaResponse> call, Throwable t) {
                fallo(callback, t, null);
            }
        });
    }

    public void crear(MascotaRequest request, Callback<MascotaResponse> callback) {
        api.crearMascota(request).enqueue(callbackSimple(callback));
    }

    public void actualizar(int id, MascotaRequest request, Callback<MascotaResponse> callback) {
        api.actualizarMascota(id, request).enqueue(callbackSimple(callback));
    }

    public void eliminar(int id, Callback<Void> callback) {
        api.eliminarMascota(id).enqueue(new retrofit2.Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    exito(callback, null);
                } else {
                    fallo(callback, null, response);
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                fallo(callback, t, null);
            }
        });
    }

    public void cambiarEstado(int id, String estado, Callback<MascotaResponse> callback) {
        Map<String, String> cuerpo = Collections.singletonMap("estado", estado);
        api.cambiarEstado(id, cuerpo).enqueue(callbackSimple(callback));
    }

    public void subirImagenBase64(int id, String imagenBase64, Callback<MascotaResponse> callback) {
        api.subirImagenBase64(id, Collections.singletonMap("imagenBase64", imagenBase64))
                .enqueue(callbackSimple(callback));
    }

    public void subirVideo(int id, File archivo, ProgressCallback progreso,
                           Callback<MascotaResponse> callback) {
        subirArchivo(api.subirVideo(id, prepararParte(archivo, progreso)), callback);
    }

    public void obtenerImagen(int id, Callback<ResponseBody> callback) {
        api.obtenerImagen(id).enqueue(new retrofit2.Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful() && response.body() != null) {
                    exito(callback, response.body());
                } else {
                    fallo(callback, null, response);
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                fallo(callback, t, null);
            }
        });
    }

    public void eliminarImagen(int id, Callback<Void> callback) {
        api.eliminarImagen(id).enqueue(callbackVacio(callback));
    }

    public void obtenerVideo(int id, Callback<ResponseBody> callback) {
        api.obtenerVideo(id).enqueue(new retrofit2.Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful() && response.body() != null) {
                    exito(callback, response.body());
                } else {
                    fallo(callback, null, response);
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                fallo(callback, t, null);
            }
        });
    }

    public void eliminarVideo(int id, Callback<Void> callback) {
        api.eliminarVideo(id).enqueue(callbackVacio(callback));
    }

    private MultipartBody.Part prepararParte(File archivo, ProgressCallback progreso) {
        MediaType tipo = MediaType.parse(Archivos.mimeDe(archivo));
        RequestBody cuerpo = RequestBody.create(archivo, tipo);
        if (progreso != null) {
            cuerpo = new ProgressRequestBody(cuerpo, porcentaje ->
                    principal.post(() -> progreso.onProgress(porcentaje)));
        }
        return MultipartBody.Part.createFormData("archivo", archivo.getName(), cuerpo);
    }

    private void subirArchivo(Call<MascotaResponse> llamada, Callback<MascotaResponse> callback) {
        llamada.enqueue(callbackSimple(callback));
    }

    private retrofit2.Callback<MascotaResponse> callbackSimple(Callback<MascotaResponse> callback) {
        return new retrofit2.Callback<MascotaResponse>() {
            @Override
            public void onResponse(Call<MascotaResponse> call, Response<MascotaResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    exito(callback, response.body());
                } else {
                    fallo(callback, null, response);
                }
            }

            @Override
            public void onFailure(Call<MascotaResponse> call, Throwable t) {
                fallo(callback, t, null);
            }
        };
    }

    private retrofit2.Callback<Void> callbackVacio(Callback<Void> callback) {
        return new retrofit2.Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    exito(callback, null);
                } else {
                    fallo(callback, null, response);
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                fallo(callback, t, null);
            }
        };
    }

    private <T> void exito(Callback<T> callback, T datos) {
        principal.post(() -> callback.onSuccess(datos));
    }

    private <T> void fallo(Callback<T> callback, Throwable fallo, Response<?> respuesta) {
        String mensaje = ErrorUtil.mensaje(contexto, fallo, respuesta);
        principal.post(() -> callback.onError(mensaje));
    }

    private String vacioANulo(String valor) {
        return valor == null || valor.trim().isEmpty() ? null : valor.trim();
    }
}

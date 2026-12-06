package com.example.mascotasandroid.network;

import android.util.Log;

import com.example.mascotasandroid.BuildConfig;
import com.google.gson.Gson;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public final class ApiClient {

    private static final String TAG = "HuellitasApi";
    private static final Gson GSON = new Gson();
    private static final ApiService API = construir();

    private ApiClient() {
    }

    private static ApiService construir() {
        OkHttpClient.Builder cliente = new OkHttpClient.Builder()
                .connectTimeout(20, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS);

        if (BuildConfig.DEBUG) {
            HttpLoggingInterceptor interceptador = new HttpLoggingInterceptor(message -> Log.d(TAG, message));
            interceptador.setLevel(HttpLoggingInterceptor.Level.BASIC);
            cliente.addInterceptor(interceptador);
        }

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BuildConfig.BASE_URL)
                .client(cliente.build())
                .addConverterFactory(GsonConverterFactory.create(GSON))
                .build();

        return retrofit.create(ApiService.class);
    }

    public static ApiService getApi() {
        return API;
    }

    public static Gson getGson() {
        return GSON;
    }
}

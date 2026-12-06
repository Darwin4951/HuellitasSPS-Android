package com.example.mascotasandroid.controller;

public interface Callback<T> {
    void onSuccess(T data);

    void onError(String mensaje);
}

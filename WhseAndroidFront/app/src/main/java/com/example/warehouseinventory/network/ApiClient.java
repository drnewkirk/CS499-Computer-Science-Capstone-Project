package com.example.warehouseinventory.network;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    // Android emulator address for an API running on the development computer.
    private static final String BASE_URL = "http://10.0.2.2:3000/api/";

    private static Retrofit retrofit;

    private ApiClient() {
        // Prevent direct instantiation.
    }

    public static Retrofit getClient() {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }

        return retrofit;
    }
}

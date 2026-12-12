
/*
 * ApiClient.java
 * Danny Newkirk
 * SNHU CS-499
 * Date: November 15, 2026
 * Version: 1.1
 *
 * Description: Provides a shared Retrofit client for communicating
 * with the warehouse inventory backend API, attaching JWT tokens,
 * and handling expired authentication sessions.
 */

package com.example.warehouseinventory.network;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import com.example.warehouseinventory.LoginActivity;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    // Android emulator address for an API running on the development computer.
    private static final String BASE_URL = "http://10.0.2.2:3000/api/";

    private static Retrofit retrofit;
    private static Context appContext;
    private static volatile boolean loginRedirectInProgress = false;

    private ApiClient() {
        // Prevent direct instantiation.
    }

    public static void initialize(Context context) {
        appContext = context.getApplicationContext();
    }

    public static Retrofit getClient() {
        if (retrofit == null) {

            OkHttpClient httpClient = new OkHttpClient.Builder()
                    .addInterceptor(chain -> {
                        Request originalRequest = chain.request();

                        // Login does not require an authentication token.
                        if (originalRequest.url().encodedPath().endsWith("/auth/login")
                                || appContext == null) {
                            return chain.proceed(originalRequest);
                        }

                        SharedPreferences prefs = appContext.getSharedPreferences(
                                "app_prefs",
                                Context.MODE_PRIVATE
                        );

                        String token = prefs.getString("auth_token", null);

                        Request.Builder requestBuilder = originalRequest.newBuilder();

                        if (token != null && !token.isEmpty()) {
                            requestBuilder.header(
                                    "Authorization",
                                    "Bearer " + token
                            );
                        }

                        Response response = chain.proceed(requestBuilder.build());

                        // Handle expired or invalid authentication tokens.
                        if (response.code() == 401
                                && token != null
                                && !token.isEmpty()) {

                            synchronized (ApiClient.class) {
                                if (!loginRedirectInProgress) {
                                    loginRedirectInProgress = true;

                                    prefs.edit().clear().apply();

                                    Intent intent = new Intent(
                                            appContext,
                                            LoginActivity.class
                                    );

                                    intent.addFlags(
                                            Intent.FLAG_ACTIVITY_NEW_TASK
                                                    | Intent.FLAG_ACTIVITY_CLEAR_TASK
                                    );

                                    appContext.startActivity(intent);
                                }
                            }
                        }

                        return response;
                    })
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(httpClient)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }

        return retrofit;
    }

    public static AuthApiService getAuthService() {
        return getClient().create(AuthApiService.class);
    }

    // TEMPORARY: Replaces the saved JWT with an invalid token for testing.
//    public static void setInvalidTokenForTesting() {
//        if (appContext == null) {
//            throw new IllegalStateException("ApiClient has not been initialized");
//        }
//
//        SharedPreferences prefs = appContext.getSharedPreferences(
//                "app_prefs",
//                Context.MODE_PRIVATE
//        );
//
//        prefs.edit()
//                .putString("auth_token", "invalid-token")
//                .apply();
//    }
}

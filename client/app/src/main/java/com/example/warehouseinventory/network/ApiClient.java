
/*
 * ApiClient.java
 * Danny Newkirk
 * SNHU CS-499
 * Date: November 15, 2026
 * Version: 1.2
 *
 * Description: Provides a shared Retrofit client with configurable
 * server settings, JWT authentication, and expired session handling.
 */

package com.example.warehouseinventory.network;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import com.example.warehouseinventory.LoginActivity;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.HttpUrl;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;


public class ApiClient {

    // Android emulator address for an API running on the development computer.
    // Default server address for the Android emulator.
    private static final String DEFAULT_SERVER_URL = "http://10.0.2.2:3000";

    // Server configuration is stored separately from authentication.
    private static final String SERVER_PREFS = "server_prefs";
    private static final String SERVER_URL_KEY = "server_url";

    private static Retrofit retrofit;
    private static Context appContext;
    private static volatile boolean loginRedirectInProgress = false;

    private ApiClient() {
        // Prevent direct instantiation.
    }

    public static void initialize(Context context) {
        appContext = context.getApplicationContext();
    }

    public static synchronized Retrofit getClient() {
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
                    .baseUrl(getServerUrl() + "/api/")
                    .client(httpClient)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }

        return retrofit;
    }

    // Retrieves the saved server address or the emulator default.
    public static String getServerUrl() {
        if (appContext == null) {
            return DEFAULT_SERVER_URL;
        }

        SharedPreferences prefs = appContext.getSharedPreferences(
                SERVER_PREFS,
                Context.MODE_PRIVATE
        );

        return prefs.getString(SERVER_URL_KEY, DEFAULT_SERVER_URL);
    }

    // Validates and normalizes the server address.
    public static String normalizeServerUrl(String serverUrl) {
        if (serverUrl == null || serverUrl.trim().isEmpty()) {
            throw new IllegalArgumentException("Server URL is required.");
        }

        HttpUrl url = HttpUrl.parse(serverUrl.trim());

        if (url == null) {
            throw new IllegalArgumentException(
                    "Enter a valid HTTP or HTTPS server URL."
            );
        }

        if (!url.username().isEmpty()
                || !url.password().isEmpty()
                || url.query() != null
                || url.fragment() != null
                || !url.encodedPath().equals("/")) {
            throw new IllegalArgumentException(
                    "Enter only the server address and port."
            );
        }

        String normalizedUrl = url.toString();

        return normalizedUrl.substring(0, normalizedUrl.length() - 1);
    }

    // Saves the server address and resets the API connection.
    public static synchronized void setServerUrl(String serverUrl) {
        if (appContext == null) {
            throw new IllegalStateException(
                    "ApiClient has not been initialized."
            );
        }

        String normalizedUrl = normalizeServerUrl(serverUrl);

        if (normalizedUrl.equals(getServerUrl())) {
            return;
        }

        SharedPreferences prefs = appContext.getSharedPreferences(
                SERVER_PREFS,
                Context.MODE_PRIVATE
        );

        prefs.edit()
                .putString(SERVER_URL_KEY, normalizedUrl)
                .apply();

        // Authentication tokens must not carry over to another server.
        appContext.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
                .edit()
                .clear()
                .apply();

        retrofit = null;
        loginRedirectInProgress = false;
    }

    public static AuthApiService getAuthService() {
        return getClient().create(AuthApiService.class);
    }

}


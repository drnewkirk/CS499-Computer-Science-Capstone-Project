/*
 * AuthApiService.java
 * Danny Newkirk
 * SNHU CS-499
 * Date: December 6, 2026
 * Description: Defines the Retrofit authentication service used to
 * authenticate users and receive JWT session tokens from the backend API.
 */

package com.example.warehouseinventory.network;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface AuthApiService {

    @POST("auth/login")
    Call<LoginResponse> login(@Body LoginRequest request);

    class LoginRequest {
        private final String username;
        private final String password;

        public LoginRequest(String username, String password) {
            this.username = username;
            this.password = password;
        }
    }

    class LoginResponse {
        public String message;
        public String token;
        public User user;
    }

    class User {
        public String id;
        public String username;
        public String firstName;
        public String lastName;
        public String role;
        public boolean mustChangePassword;
    }
}

package com.example.warehouseinventory.data;

import androidx.annotation.NonNull;

import com.example.warehouseinventory.InventoryItem;
import com.example.warehouseinventory.network.ApiClient;
import com.example.warehouseinventory.network.InventoryApiService;

import java.util.List;

//additional imports to allow for atomic adjustments

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;



public class InventoryRepository {

    public interface InventoryCallback<T> {
        void onSuccess(T result);
        void onError(String message);
    }

    private final InventoryApiService apiService;

    public InventoryRepository() {
        apiService = ApiClient.getClient()
                .create(InventoryApiService.class);
    }


    //new READ method for API
    public void getAllItems(InventoryCallback<List<InventoryItem>> callback) {

        apiService.getAllItems().enqueue(new Callback<>() {
            @Override
            public void onResponse(
                    @NonNull Call<List<InventoryItem>> call,
                    @NonNull Response<List<InventoryItem>> response) {

                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Unable to retrieve inventory. HTTP "
                            + response.code());
                }
            }

            @Override
            public void onFailure(
                    @NonNull Call<List<InventoryItem>> call,
                    @NonNull Throwable throwable) {

                callback.onError(
                        throwable.getMessage() != null
                                ? throwable.getMessage()
                                : "Unable to connect to the inventory server."
                );
            }
        });
    }

    //new CREATE method for API
    public void createItem(InventoryItem item, InventoryCallback<InventoryItem> callback) {
        apiService.createItem(item).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<InventoryItem> call, @NonNull Response<InventoryItem> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Unable to save inventory item. HTTP " + response.code());
                }
            }

            @Override
            public void onFailure(@NonNull Call<InventoryItem> call, @NonNull Throwable throwable) {
                callback.onError(
                        throwable.getMessage() != null
                                ? throwable.getMessage()
                                : "Unable to connect to the inventory server."
                );
            }
        });
    }

    // UPDATES an existing inventory item through the API.
    public void updateItem(int id, InventoryItem item, InventoryCallback<InventoryItem> callback) {
        apiService.updateItem(id, item).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<InventoryItem> call, @NonNull Response<InventoryItem> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Unable to update inventory item. HTTP " + response.code());
                }
            }

            @Override
            public void onFailure(@NonNull Call<InventoryItem> call, @NonNull Throwable throwable) {
                callback.onError(
                        throwable.getMessage() != null
                                ? throwable.getMessage()
                                : "Unable to connect to the inventory server."
                );
            }
        });
    }

    // Adjusts inventory quantity through the atomic API endpoint.
    public void adjustQuantity(
            int id,
            int adjustment,
            InventoryCallback<InventoryItem> callback) {

        Map<String, Integer> request = new HashMap<>();
        request.put("adjustment", adjustment);

        apiService.adjustQuantity(id, request)
                .enqueue(new Callback<>() {

                    @Override
                    public void onResponse(
                            @NonNull Call<InventoryItem> call,
                            @NonNull Response<InventoryItem> response) {

                        if (response.isSuccessful() && response.body() != null) {
                            callback.onSuccess(response.body());
                        } else {
                            callback.onError(
                                    "Unable to adjust inventory quantity. HTTP "
                                            + response.code()
                            );
                        }
                    }

                    @Override
                    public void onFailure(
                            @NonNull Call<InventoryItem> call,
                            @NonNull Throwable throwable) {

                        callback.onError(
                                throwable.getMessage() != null
                                        ? throwable.getMessage()
                                        : "Unable to connect to the inventory server."
                        );
                    }
                });
    }

    // DELETEs an inventory item through the API.
    public void deleteItem(int id, InventoryCallback<Void> callback) {
        apiService.deleteItem(id).enqueue(new Callback<>() {

            @Override
            public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                if (response.isSuccessful()) {
                    callback.onSuccess(null);
                } else {
                    callback.onError(
                            "Unable to delete inventory item. HTTP " + response.code()
                    );
                }
            }

            @Override
            public void onFailure(@NonNull Call<Void> call, @NonNull Throwable throwable) {
                callback.onError(
                        throwable.getMessage() != null
                                ? throwable.getMessage()
                                : "Unable to connect to the inventory server."
                );
            }
        });
    }
}

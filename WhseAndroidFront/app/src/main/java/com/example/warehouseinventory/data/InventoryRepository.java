package com.example.warehouseinventory.data;

import com.example.warehouseinventory.InventoryItem;
import com.example.warehouseinventory.network.ApiClient;
import com.example.warehouseinventory.network.InventoryApiService;

import java.util.List;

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

        apiService.getAllItems().enqueue(new Callback<List<InventoryItem>>() {
            @Override
            public void onResponse(
                    Call<List<InventoryItem>> call,
                    Response<List<InventoryItem>> response) {

                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Unable to retrieve inventory. HTTP "
                            + response.code());
                }
            }

            @Override
            public void onFailure(
                    Call<List<InventoryItem>> call,
                    Throwable throwable) {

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
        apiService.createItem(item).enqueue(new Callback<InventoryItem>() {
            @Override
            public void onResponse(Call<InventoryItem> call, Response<InventoryItem> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Unable to save inventory item. HTTP " + response.code());
                }
            }

            @Override
            public void onFailure(Call<InventoryItem> call, Throwable throwable) {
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
        apiService.updateItem(id, item).enqueue(new Callback<InventoryItem>() {
            @Override
            public void onResponse(Call<InventoryItem> call, Response<InventoryItem> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Unable to update inventory item. HTTP " + response.code());
                }
            }

            @Override
            public void onFailure(Call<InventoryItem> call, Throwable throwable) {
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
        apiService.deleteItem(id).enqueue(new Callback<Void>() {

            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    callback.onSuccess(null);
                } else {
                    callback.onError(
                            "Unable to delete inventory item. HTTP " + response.code()
                    );
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable throwable) {
                callback.onError(
                        throwable.getMessage() != null
                                ? throwable.getMessage()
                                : "Unable to connect to the inventory server."
                );
            }
        });
    }
}

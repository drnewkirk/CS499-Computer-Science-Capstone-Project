package com.example.warehouseinventory.network;

import com.example.warehouseinventory.InventoryItem;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface InventoryApiService {

    @GET("inventory")
    Call<List<InventoryItem>> getAllItems();

    @GET("inventory/{id}")
    Call<InventoryItem> getItemById(@Path("id") int id);

    @POST("inventory")
    Call<InventoryItem> createItem(@Body InventoryItem item);

    @PUT("inventory/{id}")
    Call<InventoryItem> updateItem(
            @Path("id") int id,
            @Body InventoryItem item
    );

    @DELETE("inventory/{id}")
    Call<Void> deleteItem(@Path("id") int id);
}

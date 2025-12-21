package com.example.cpserials.network;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

/**
 * API для работы с избранным (Postman mock).
 */
public interface FavoritesApi {

    @GET("favorites")
    Call<List<FavoriteDto>> getFavorites();

    @POST("favorites")
    Call<FavoriteDto> addFavorite(@Body FavoriteDto fav);

    @PUT("favorites/{id}")
    Call<FavoriteDto> updateFavorite(@Path("id") int id, @Body FavoriteDto fav);

    @DELETE("favorites/{id}")
    Call<Void> deleteFavorite(@Path("id") int id);
}

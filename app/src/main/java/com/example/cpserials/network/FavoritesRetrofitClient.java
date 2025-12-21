package com.example.cpserials.network;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import java.util.concurrent.TimeUnit;

/**
 * Retrofit client для mock backend (Postman).
 * Используется для демонстрации POST / PUT / DELETE.
 */
public class FavoritesRetrofitClient {

    private static final String BASE_URL =
            "https://a9d000b1-478f-48f8-9f77-94a9949008f4.mock.pstmn.io/";

    private static volatile FavoritesApi api;

    private FavoritesRetrofitClient() {}

    public static FavoritesApi api() {
        if (api == null) {
            synchronized (FavoritesRetrofitClient.class) {
                if (api == null) {

                    HttpLoggingInterceptor logger = new HttpLoggingInterceptor();
                    logger.setLevel(HttpLoggingInterceptor.Level.BODY);

                    OkHttpClient client = new OkHttpClient.Builder()
                            .addInterceptor(logger)
                            .connectTimeout(15, TimeUnit.SECONDS)
                            .readTimeout(20, TimeUnit.SECONDS)
                            .build();

                    Retrofit retrofit = new Retrofit.Builder()
                            .baseUrl(BASE_URL)
                            .addConverterFactory(GsonConverterFactory.create())
                            .client(client)
                            .build();

                    api = retrofit.create(FavoritesApi.class);
                }
            }
        }
        return api;
    }
}

package com.example.cpserials.data.repository;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;

import com.example.cpserials.data.db.ShowDao;
import com.example.cpserials.data.db.AppDatabase;
import com.example.cpserials.model.ShowEntity;
import com.example.cpserials.network.FavoriteDto;
import com.example.cpserials.network.FavoritesApi;
import com.example.cpserials.network.FavoritesRetrofitClient;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Репозиторий для работы с избранным.
 * Синхронизирует Room и mock backend (Postman).
 */
public class FavoritesRepository {

    private static final String TAG = "FavoritesRepository";

    private final ShowDao showDao;
    private final FavoritesApi api;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public FavoritesRepository(@NonNull Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        this.showDao = db.showDao();

        // ВАЖНО: используем клиент для mock backend (Postman)
        this.api = FavoritesRetrofitClient.api();
    }

    // ------------- Mapper helpers -------------
    private FavoriteDto toDto(ShowEntity s) {
        FavoriteDto d = new FavoriteDto();
        d.showId = s.id;
        d.comment = s.comment;
        d.userRating = s.userRating;
        // createdAt/updatedAt не заполняем — сервер поставит (или мы проставим после ответа)
        return d;
    }

    private void applyDtoToEntity(FavoriteDto d, ShowEntity s) {
        if (d == null || s == null) return;
        if (d.createdAt != null) s.createdAt = d.createdAt;
        if (d.updatedAt != null) s.updatedAt = d.updatedAt;
        if (d.comment != null) s.comment = d.comment;
        if (d.userRating != null) s.userRating = d.userRating;
        // всегда помечаем как избранное при успешном POST
        s.isFavorite = true;
    }

    // ------------- POST -------------
    public void addFavorite(@NonNull ShowEntity show) {
        FavoriteDto dto = toDto(show);
        api.addFavorite(dto).enqueue(new Callback<FavoriteDto>() {
            @Override
            public void onResponse(@NonNull Call<FavoriteDto> call,
                                   @NonNull Response<FavoriteDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    FavoriteDto body = response.body();
                    Log.d(TAG, "POST favorite success (server id=" + body.id + ")");
                    // Обновляем локальную запись: проставляем timestamps/comment/rating и isFavorite=true
                    executor.execute(() -> {
                        applyDtoToEntity(body, show);
                        // если сервер вернул id записи favorites, можно игнорировать — ShowEntity.id остаётся id шоу
                        showDao.update(show);
                    });
                } else {
                    Log.e(TAG, "POST favorite failed: " + response.code());
                }
            }

            @Override
            public void onFailure(@NonNull Call<FavoriteDto> call,
                                  @NonNull Throwable t) {
                Log.e(TAG, "POST favorite error", t);
            }
        });
    }

    // ------------- DELETE -------------
    public void removeFromFavorites(int showId) {
        api.deleteFavorite(showId).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(@NonNull Call<Void> call,
                                   @NonNull Response<Void> response) {
                if (response.isSuccessful()) {
                    Log.d(TAG, "DELETE favorite success: " + showId);
                    executor.execute(() -> {
                        // сбрасываем флаг избранного, обнуляем timestamps (по желанию)
                        showDao.setFavorite(showId, false);
                        // можно обнулить timestamps — если нужно:
                        // ShowEntity s = ... (нет getById) — оставим только setFavorite
                    });
                } else {
                    Log.e(TAG, "DELETE favorite failed: " + response.code());
                }
            }

            @Override
            public void onFailure(@NonNull Call<Void> call,
                                  @NonNull Throwable t) {
                Log.e(TAG, "DELETE favorite error", t);
            }
        });
    }

    // ------------- PUT (обновление: комментарий/рейтинг) -------------
    public void updateFavorite(@NonNull ShowEntity show) {
        // Для запроса нужно id на сервере — но у mock server возможно showId используется как id.
        // Мы попытаемся использовать show.id как идентификатор в URL (совпадает с showId).
        FavoriteDto dto = toDto(show);
        api.updateFavorite(show.id, dto).enqueue(new Callback<FavoriteDto>() {
            @Override
            public void onResponse(@NonNull Call<FavoriteDto> call,
                                   @NonNull Response<FavoriteDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    FavoriteDto body = response.body();
                    Log.d(TAG, "PUT favorite success: " + show.id);
                    executor.execute(() -> {
                        applyDtoToEntity(body, show);
                        showDao.update(show);
                    });
                } else {
                    Log.e(TAG, "PUT favorite failed: " + response.code());
                }
            }

            @Override
            public void onFailure(@NonNull Call<FavoriteDto> call,
                                  @NonNull Throwable t) {
                Log.e(TAG, "PUT favorite error", t);
            }
        });
    }

}

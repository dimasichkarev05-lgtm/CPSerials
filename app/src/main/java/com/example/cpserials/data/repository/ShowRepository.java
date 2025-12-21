package com.example.cpserials.data.repository;

import android.content.Context;
import android.util.Log;

import androidx.lifecycle.LiveData;

import com.example.cpserials.model.Show;
import com.example.cpserials.data.db.AppDatabase;
import com.example.cpserials.data.db.ShowDao;
import com.example.cpserials.model.ShowEntity;
import com.example.cpserials.network.ApiService;
import com.example.cpserials.network.RetrofitClient;
import com.example.cpserials.network.SearchResult;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Репозиторий — основной источник данных:
 * - Загружает из сети
 * - Хранит в Room
 * - Делает merge локальных полей (isFavorite, comment, userRating)
 */
public class ShowRepository {

    private final ShowDao showDao;
    private final ApiService api;

    public ShowRepository(Context context) {
        showDao = AppDatabase.getInstance(context).showDao();
        api = RetrofitClient.api();
    }

    // -----------------------------
    // LIVE DATA ОБЕРТКИ ДЛЯ UI
    // -----------------------------
    public LiveData<List<ShowEntity>> getAll() {
        return showDao.getAll();
    }

    public LiveData<List<ShowEntity>> getFavorites() {
        return showDao.getFavorites();
    }

    public LiveData<List<ShowEntity>> searchLocal(String query) {
        return showDao.searchByName(query);
    }

    public LiveData<List<ShowEntity>> filterByStatus(String status) {
        return showDao.filterByStatus(status);
    }

    public LiveData<List<ShowEntity>> filterByStatusAndGenres(
            String status,
            String g1, String g2, String g3, String g4, String g5
    ) {
        return showDao.filterByStatusAndGenres(
                status, g1, g2, g3, g4, g5
        );
    }


    // -----------------------------
    // ЗАГРУЗКА ВСЕГО СПИСКА ШОУ
    // -----------------------------
    public void fetchAllShows() {
        api.getAllShows().enqueue(new Callback<List<Show>>() {
            @Override
            public void onResponse(Call<List<Show>> call, Response<List<Show>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Show> networkList = response.body();
                    saveNetworkShows(networkList);
                } else {
                    Log.e("REPO", "Ошибка загрузки шоу: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<List<Show>> call, Throwable t) {
                Log.e("REPO", "Сетевая ошибка: " + t.getMessage());
            }
        });
    }

    // -----------------------------
    // ПОИСК ПО СЕТИ
    // -----------------------------
    public void searchOnline(String query) {
        api.searchShows(query).enqueue(new Callback<List<SearchResult>>() {
            @Override
            public void onResponse(Call<List<SearchResult>> call, Response<List<SearchResult>> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    Log.e("REPO", "Ошибка поиска: " + response.code());
                    return;
                }

                List<SearchResult> results = response.body();
                List<Show> shows = new ArrayList<>();

                for (SearchResult r : results) {
                    if (r.show != null) shows.add(r.show);
                }

                saveNetworkShows(shows);
            }

            @Override
            public void onFailure(Call<List<SearchResult>> call, Throwable t) {
                Log.e("REPO", "Ошибка поиска: " + t.getMessage());
            }
        });
    }

    // -----------------------------
    // SAVE DATA + MERGE
    // -----------------------------
    private void saveNetworkShows(List<Show> networkShows) {
        new Thread(() -> {

            // 1. Получаем локальные шоу из БД
            List<ShowEntity> local = showDao.getAllSync();
            HashMap<Integer, ShowEntity> localMap = new HashMap<>();

            for (ShowEntity e : local) {
                localMap.put(e.id, e);
            }

            // 2. Преобразуем сетевые объекты в сущности Room
            List<ShowEntity> mergedList = new ArrayList<>();

            for (Show s : networkShows) {
                ShowEntity e = ShowEntity.fromNetworkShow(s);

                // 3. MERGE — переносим локальные поля, если такие уже были
                if (localMap.containsKey(e.id)) {
                    ShowEntity old = localMap.get(e.id);

                    e.isFavorite = old.isFavorite;
                    e.comment = old.comment;
                    e.userRating = old.userRating;
                }

                mergedList.add(e);
            }

            // 4. Сохраняем в БД
            showDao.insertAll(mergedList); // Room сам работает по onConflict = REPLACE

        }).start();
    }

    // -----------------------------
    // ОБНОВЛЕНИЕ ОТДЕЛЬНОЙ ЗАПИСИ
    // -----------------------------
    public void updateShow(ShowEntity show) {
        new Thread(() -> showDao.update(show)).start();
    }

    public void toggleFavorite(int id, boolean fav) {
        new Thread(() -> showDao.setFavorite(id, fav)).start();
    }


}

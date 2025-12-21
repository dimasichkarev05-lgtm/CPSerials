package com.example.cpserials.vm;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.cpserials.data.repository.ShowRepository;
import com.example.cpserials.model.ShowEntity;
import com.example.cpserials.network.RetrofitClient;
import com.example.cpserials.network.ApiService;
import com.example.cpserials.network.SeasonDto;
import com.example.cpserials.data.repository.FavoritesRepository;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * ViewModel для DetailActivity.
 * Отвечает за:
 * - отображение деталей шоу
 * - сохранение комментария и рейтинга
 * - переключение избранного
 * - загрузку и сохранение количества сезонов
 */
//public class DetailViewModel extends AndroidViewModel {
//
//    private final ShowRepository repository;
//    private final ApiService api;
//
//    private final MutableLiveData<ShowEntity> showLive = new MutableLiveData<>();
//
//    public DetailViewModel(@NonNull Application application) {
//        super(application);
//        repository = new ShowRepository(application.getApplicationContext());
//        api = RetrofitClient.api();
//    }

public class DetailViewModel extends AndroidViewModel {

    private final ShowRepository repository;
    private final FavoritesRepository favoritesRepository;
    private final ApiService api;

    private final MutableLiveData<ShowEntity> showLive = new MutableLiveData<>();

    public DetailViewModel(@NonNull Application application) {
        super(application);
        repository = new ShowRepository(application.getApplicationContext());
        favoritesRepository = new FavoritesRepository(application.getApplicationContext());
        api = RetrofitClient.api();
    }


    public LiveData<ShowEntity> getShow() {
        return showLive;
    }

    public void setShow(ShowEntity s) {
        if (s == null) return;

        showLive.setValue(s);

        // если сезоны уже известны — не делаем повторный запрос
        if (s.seasons != null && s.seasons > 0) {
            return;
        }

        loadSeasons(s);
    }

    /**
     * Загрузка количества сезонов через TVMaze API
     */
    private void loadSeasons(ShowEntity s) {
        api.getSeasons(s.id).enqueue(new Callback<List<SeasonDto>>() {
            @Override
            public void onResponse(Call<List<SeasonDto>> call, Response<List<SeasonDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    int count = response.body().size();
                    s.seasons = count;

                    // сохраняем в БД
                    repository.updateShow(s);

                    // обновляем UI
                    showLive.postValue(s);
                }
            }

            @Override
            public void onFailure(Call<List<SeasonDto>> call, Throwable t) {
                // ничего критичного — просто не показываем сезоны
            }
        });
    }

    /**
     * Сохранить комментарий и рейтинг
     */
//    public void saveCommentAndRating(String comment, float rating) {
//        ShowEntity s = showLive.getValue();
//        if (s == null) return;
//
//        s.comment = comment != null ? comment : "";
//        s.userRating = rating;
//
//        repository.updateShow(s);
//        showLive.setValue(s);
//    }

    /**
     * Когда сохраняем комментарий / рейтинг — обновляем и на сервере (PUT).
     */
    public void saveCommentAndRating(String comment, float rating) {
        ShowEntity s = showLive.getValue();
        if (s == null) return;

        s.comment = comment != null ? comment : "";
        s.userRating = rating;

        // локально
        repository.updateShow(s);
        // синхронизируем на сервере (если было в избранном, обновим favorite record)
        if (s.isFavorite) {
            favoritesRepository.updateFavorite(s);
        }

        showLive.setValue(s);
    }

    /**
     * Переключить флаг избранного
     */
//    public void toggleFavorite() {
//        ShowEntity s = showLive.getValue();
//        if (s == null) return;
//
//        boolean newVal = !s.isFavorite;
//        s.isFavorite = newVal;
//
//        repository.toggleFavorite(s.id, newVal);
//        showLive.setValue(s);
//    }

    public void toggleFavorite() {
        ShowEntity s = showLive.getValue();
        if (s == null) return;

        boolean newVal = !s.isFavorite;
        s.isFavorite = newVal;

        // Сразу обновляем локально для отклика UI
        repository.toggleFavorite(s.id, newVal);

        // Выполняем сетевой sync:
        if (newVal) {
            // add to favorites (POST)
            favoritesRepository.addFavorite(s);
        } else {
            // remove from favorites (DELETE)
            favoritesRepository.removeFromFavorites(s.id);
        }

        showLive.setValue(s);
    }



}

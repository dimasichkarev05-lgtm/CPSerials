package com.example.cpserials.vm;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.cpserials.data.repository.ShowRepository;
import com.example.cpserials.model.ShowEntity;
import com.example.cpserials.data.repository.FavoritesRepository;


import java.util.List;

/**
 * ViewModel для экрана списка сериалов.
 *
 * Отвечает за:
 * - загрузку данных (fetchAllShows / searchOnline)
 * - выдачу LiveData для списка
 * - локальный поиск и фильтрацию
 */
//public class ShowsViewModel extends AndroidViewModel {
//
//    private final ShowRepository repository;
//
//    public ShowsViewModel(@NonNull Application application) {
//        super(application);
//        repository = new ShowRepository(application.getApplicationContext());
//    }

public class ShowsViewModel extends AndroidViewModel {

    private final ShowRepository repository;
    private final FavoritesRepository favoritesRepository;

    public ShowsViewModel(@NonNull Application application) {
        super(application);
        repository = new ShowRepository(application.getApplicationContext());
        favoritesRepository = new FavoritesRepository(application.getApplicationContext());
    }

    // -------------------------
    //  LiveData источники
    // -------------------------
    public LiveData<List<ShowEntity>> getAllShows() {
        return repository.getAll();
    }

    public LiveData<List<ShowEntity>> getFavorites() {
        return repository.getFavorites();
    }

    public LiveData<List<ShowEntity>> searchLocal(String query) {
        if (query == null) query = "";
        return repository.searchLocal(query);
    }

    public LiveData<List<ShowEntity>> filterByStatus(String status) {
        return repository.filterByStatus(status);
    }

    // -------------------------
    //  Действия
    // -------------------------
    public void refreshAllShows() {
        repository.fetchAllShows();
    }

    public void searchOnline(String query) {
        repository.searchOnline(query);
    }

    /**
     * Быстрый toggle избранного (делегируется в репозиторий).
     */
    public void toggleFavorite(int id, boolean fav) {
        repository.toggleFavorite(id, fav);
    }

    public LiveData<List<ShowEntity>> filterByStatusAndGenres(
            String status, List<String> genres
    ) {
        String g1 = genres.size() > 0 ? genres.get(0) : null;
        String g2 = genres.size() > 1 ? genres.get(1) : null;
        String g3 = genres.size() > 2 ? genres.get(2) : null;
        String g4 = genres.size() > 3 ? genres.get(3) : null;
        String g5 = genres.size() > 4 ? genres.get(4) : null;

        return repository.filterByStatusAndGenres(
                status, g1, g2, g3, g4, g5
        );
    }

    // Новые удобные методы — выполняют сетевую синхронизацию + локальный отклик
    public void addFavorite(ShowEntity show) {
        if (show == null) return;
        // локально сразу
//        repository.toggleFavorite(show.id, true);
        // и синхронизируем с mock backend
        favoritesRepository.addFavorite(show);
    }

    public void removeFavorite(int showId) {
//        repository.toggleFavorite(showId, false);
        favoritesRepository.removeFromFavorites(showId);
    }

}

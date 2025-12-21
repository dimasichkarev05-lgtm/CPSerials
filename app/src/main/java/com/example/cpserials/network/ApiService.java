package com.example.cpserials.network;

import com.example.cpserials.model.Show;
import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

/**
 * TVMaze API endpoints.
 */
public interface ApiService {

    // Получить список всех сериалов
    // https://api.tvmaze.com/shows
    @GET("shows")
    Call<List<Show>> getAllShows();

    // Поиск сериалов
    // https://api.tvmaze.com/search/shows?q=QUERY
    @GET("search/shows")
    Call<List<SearchResult>> searchShows(@Query("q") String query);

    // Получить сериал по ID
    // https://api.tvmaze.com/shows/1
    @GET("shows/{id}")
    Call<Show> getShow(@Path("id") int id);

    @GET("shows/{id}/seasons")
    Call<List<SeasonDto>> getSeasons(@Path("id") int showId);

}

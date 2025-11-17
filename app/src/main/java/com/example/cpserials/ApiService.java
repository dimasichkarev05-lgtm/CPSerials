package com.example.cpserials;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {
    // Search: https://api.tvmaze.com/search/shows?q=girls
    @GET("search/shows")
    Call<List<SearchResult>> searchShows(@Query("q") String query);

    // Get show by id: https://api.tvmaze.com/shows/{id}
    @GET("shows/{id}")
    Call<Show> getShow(@Path("id") int id);

    // Get paged shows: https://api.tvmaze.com/shows?page=0
    @GET("shows")
    Call<List<Show>> getShows(@Query("page") int page);
}

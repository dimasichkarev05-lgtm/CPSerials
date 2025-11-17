package com.example.cpserials;

import android.os.Build;
import android.os.Bundle;
import android.text.Html;
import android.util.Log;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.IOException;
import java.util.List;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "key";
    private String query;

    private Retrofit retrofit;
    private ApiService api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });




        testRetrofitTvMazeSearch("girls");
        loadShowById(1);
    }


    void testRetrofitTvMazeSearch(String query) {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://api.tvmaze.com/") // <- корневой URL
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        ApiService api = retrofit.create(ApiService.class);

        api.searchShows(query).enqueue(new retrofit2.Callback<List<SearchResult>>() {
            @Override
            public void onResponse(retrofit2.Call<List<SearchResult>> call, retrofit2.Response<List<SearchResult>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<SearchResult> results = response.body();
                    // пример: вывести названия в лог
                    for (SearchResult r : results) {
                        Log.i("TVMAZE", "Show: " + (r.show != null ? r.show.name : "null") + " (score=" + r.score + ")");
                    }

                    // если нужно обновить UI (RecyclerView и т.п.)
                    runOnUiThread(() -> {

                    });
                } else {
                    Log.e("TVMAZE", "Ошибка ответа: " + response.code());
                }
            }

            @Override
            public void onFailure(retrofit2.Call<List<SearchResult>> call, Throwable t) {
                Log.e("TVMAZE", "Ошибка запроса: " + t.getMessage(), t);
            }


        });
    }

    void loadShowById(int id) {

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://api.tvmaze.com/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        ApiService api = retrofit.create(ApiService.class);

        api.getShow(id).enqueue(new retrofit2.Callback<Show>() {
            @Override
            public void onResponse(retrofit2.Call<Show> call, retrofit2.Response<Show> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Show show = response.body();
                    Log.i("TVMAZE", "Название: " + show.name);
                    Log.i("TVMAZE", "Статус: " + show.status);
                    Log.i("TVMAZE", "Премьера: " + show.premiered);
                    Log.i("TVMAZE", "Описание: " + show.summary);
                } else {
                    Log.e("TVMAZE", "Ошибка ответа: " + response.code());
                }
            }

            @Override
            public void onFailure(retrofit2.Call<Show> call, Throwable t) {
                Log.e("TVMAZE", "Ошибка запроса: " + t.getMessage());
            }
        });
    }


}



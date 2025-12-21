package com.example.cpserials.ui.favorites;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cpserials.R;
import com.example.cpserials.model.ShowEntity;
import com.example.cpserials.ui.detail.DetailActivity;
import com.example.cpserials.ui.list.ShowsAdapter;
import com.example.cpserials.vm.ShowsViewModel;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

/**
 * Экран «Избранное» с безопасным Snackbar Undo.
 * Защищён от быстрых повторных удалений.
 */
public class FavoritesActivity extends AppCompatActivity {

    private RecyclerView rvFav;
    private TextView tvEmpty;
    private ShowsAdapter adapter;
    private ShowsViewModel viewModel;

    // локальная копия списка для Undo
    private final List<ShowEntity> localList = new ArrayList<>();

    // флаг, блокирующий конкурентные удаления
    private boolean undoInProgress = false;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        rvFav = findViewById(R.id.rvFavorites);
        tvEmpty = findViewById(R.id.tvEmptyFav);

        adapter = new ShowsAdapter();
        rvFav.setLayoutManager(new LinearLayoutManager(this));
        rvFav.setAdapter(adapter);

        viewModel = new ViewModelProvider(this).get(ShowsViewModel.class);

        // Наблюдаем избранное из БД
        viewModel.getFavorites().observe(this, shows -> {
            localList.clear();
            if (shows != null) {
                localList.addAll(shows);
            }

            if (localList.isEmpty()) {
                adapter.submitList(new ArrayList<>());
                tvEmpty.setVisibility(View.VISIBLE);
            } else {
                adapter.submitList(new ArrayList<>(localList));
                tvEmpty.setVisibility(View.GONE);
            }
        });

        // Клик по карточке — открыть детали
        adapter.setOnItemClickListener(show -> {
            Intent i = new Intent(this, DetailActivity.class);
            i.putExtra(DetailActivity.EXTRA_SHOW, show);
            startActivity(i);
        });

        // Клик по сердцу — удаление с Undo (без гонок)
        adapter.setOnFavoriteClickListener(show -> {

            if (show == null || undoInProgress) return;

            undoInProgress = true;

            int removedPosition = localList.indexOf(show);
            localList.remove(show);
            adapter.submitList(new ArrayList<>(localList));

            Snackbar snackbar = Snackbar.make(
                    rvFav,
                    "Удалено из избранного",
                    Snackbar.LENGTH_LONG
            );

            snackbar.setAction("ОТМЕНИТЬ", v -> {
                // восстановление
                localList.add(removedPosition, show);
                adapter.submitList(new ArrayList<>(localList));
//                viewModel.toggleFavorite(show.id, true);
                viewModel.addFavorite(show);
                undoInProgress = false;
            });

            snackbar.addCallback(new Snackbar.Callback() {
                @Override
                public void onDismissed(Snackbar transientBottomBar, int event) {
                    // если Undo не нажали — фиксируем удаление
                    if (event != Snackbar.Callback.DISMISS_EVENT_ACTION) {
//                        viewModel.toggleFavorite(show.id, false);
                        viewModel.removeFavorite(show.id);
                    }
                    undoInProgress = false;
                }
            });

            snackbar.show();
        });
    }
}

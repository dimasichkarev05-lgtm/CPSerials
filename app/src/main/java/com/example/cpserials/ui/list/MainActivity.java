package com.example.cpserials.ui.list;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.SearchView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.cpserials.R;
import com.example.cpserials.model.ShowEntity;
import com.example.cpserials.vm.ShowsViewModel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import android.content.Intent;
import com.example.cpserials.ui.detail.DetailActivity;

import android.view.Menu;
import android.view.MenuItem;


import com.example.cpserials.ui.favorites.FavoritesActivity;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.ChipGroup;

import android.view.LayoutInflater;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;



/**
 * Главный экран: список сериалов.
 *
 * Поведение:
 * - Подписывается на LiveData из ShowsViewModel
 * - Поддерживает локальный поиск (searchLocal) через SearchView
 * - Pull-to-refresh (SwipeRefreshLayout) вызывает refreshAllShows()
 * - Показ прогресса и состояния "пусто"
 *
 * Примечание:
 * - Деталку пока открываем Toast'ом (DetailActivity будет добавлена позже).
 */
public class MainActivity extends AppCompatActivity {

    private ShowsAdapter adapter;
    private ShowsViewModel viewModel;

    private RecyclerView rvShows;
    private ProgressBar pbLoading;
    private TextView tvEmpty;
    private SwipeRefreshLayout swipeRefresh;
    private SearchView svSearch;
    private String selectedStatus = null; // null = все
    private final List<String> selectedGenres = new ArrayList<>();

    // Текущий LiveData источник и единый наблюдатель
    private LiveData<List<ShowEntity>> currentSource;
    private final Observer<List<ShowEntity>> listObserver = new Observer<List<ShowEntity>>() {
        @Override
        public void onChanged(@Nullable List<ShowEntity> shows) {
            // отключаем индикаторы загрузки
            swipeRefresh.setRefreshing(false);
            pbLoading.setVisibility(View.GONE);

            if (shows == null || shows.isEmpty()) {
                adapter.submitList(Collections.emptyList());
                tvEmpty.setVisibility(View.VISIBLE);
            } else {
                adapter.submitList(shows);
                tvEmpty.setVisibility(View.GONE);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        MaterialButton btnGenres = findViewById(R.id.btnGenres);
        btnGenres.setOnClickListener(v -> showGenresBottomSheet());


        initViews();
        setupRecycler();
        setupViewModel();
        setupSearch();
        setupStatusFilter();


        // Запускаем начальную загрузку
        pbLoading.setVisibility(View.VISIBLE);
        viewModel.refreshAllShows();
    }

    private void initViews() {
        rvShows = findViewById(R.id.rvShows);
        pbLoading = findViewById(R.id.pbLoading);
        tvEmpty = findViewById(R.id.tvEmpty);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        svSearch = findViewById(R.id.svSearch);

        swipeRefresh.setOnRefreshListener(() -> {
            // при pull-to-refresh всегда делаем рефреш с сети
            viewModel.refreshAllShows();
        });
    }

    private void setupRecycler() {
        adapter = new ShowsAdapter();
        rvShows.setLayoutManager(new LinearLayoutManager(this));
        rvShows.setAdapter(adapter);

        adapter.setOnItemClickListener(show -> {
            // Пока открываем простым Toast'ом — позже заменим на переход в DetailActivity
            Intent intent = new Intent(MainActivity.this, DetailActivity.class);
            intent.putExtra(DetailActivity.EXTRA_SHOW, show); // ShowEntity реализует Serializable
            startActivity(intent);
        });

        // Подписка на клик по иконке "избранное"
        adapter.setOnFavoriteClickListener(show -> {
            if (show == null) return;

            // Переключаем локально состояние, чтобы UI отреагировал мгновенно
            boolean newVal = !show.isFavorite;
            show.isFavorite = newVal;

            // Обновить БД (делается в фоне репозиторием)
            viewModel.toggleFavorite(show.id, newVal);

            // Обновить сам элемент в адаптере (моментально отобразит смену иконки)
            adapter.notifyItemUpdated(show);
        });

    }



    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(ShowsViewModel.class);

        // По умолчанию — источник всех шоу
        switchSource(viewModel.getAllShows());
    }

    private void setupSearch() {
        // SearchView: переключаем источник LiveData на локальный поиск при вводе,
        // при пустой строке — возвращаемся к полному списку.
        svSearch.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                applySearch(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                applySearch(newText);
                return true;
            }

            private void applySearch(String q) {
                if (q == null) q = "";
                q = q.trim();
                if (q.isEmpty()) {
                    switchSource(viewModel.getAllShows());
                } else {
                    switchSource(viewModel.searchLocal(q));
                }
            }
        });
    }

    /**
     * Переключить наблюдение на другой LiveData источник.
     * Удаляем старый observer и подписываемся на новый.
     */
    private void switchSource(LiveData<List<ShowEntity>> newSource) {
        if (currentSource != null) {
            currentSource.removeObserver(listObserver);
        }
        currentSource = newSource;
        if (currentSource != null) {
            // показываем индикатор, если список ещё пуст
            pbLoading.setVisibility(View.VISIBLE);
            currentSource.observe(this, listObserver);
        } else {
            // нет источника — очищаем
            adapter.submitList(Collections.emptyList());
            pbLoading.setVisibility(View.GONE);
            tvEmpty.setVisibility(View.VISIBLE);
        }
    }

    @Override
    protected void onDestroy() {
        if (currentSource != null) {
            currentSource.removeObserver(listObserver);
            currentSource = null;
        }
        super.onDestroy();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_favorites) {
            Intent intent = new Intent(this, FavoritesActivity.class);
            startActivity(intent);
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void setupStatusFilter() {

        ChipGroup chipGroup = findViewById(R.id.chipGroupStatus);

        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {

            if (checkedIds.isEmpty()) {
                selectedStatus = null;
            } else {
                int checkedId = checkedIds.get(0);

                if (checkedId == R.id.chipRunning) {
                    selectedStatus = "Running";
                } else if (checkedId == R.id.chipEnded) {
                    selectedStatus = "Ended";
                } else {
                    selectedStatus = null;
                }
            }

            applyFilters();
        });
    }


    private void applyFilters() {
        if (selectedGenres.isEmpty()) {
            if (selectedStatus == null) {
                switchSource(viewModel.getAllShows());
            } else {
                switchSource(viewModel.filterByStatus(selectedStatus));
            }
        } else {
            switchSource(
                    viewModel.filterByStatusAndGenres(
                            selectedStatus,
                            selectedGenres
                    )
            );
        }
    }


    private void showGenresBottomSheet() {

        BottomSheetDialog dialog = new BottomSheetDialog(this);

        View view = getLayoutInflater()
                .inflate(R.layout.bottom_sheet_genres, null);

        dialog.setContentView(view);

        MaterialButton btnApply = view.findViewById(R.id.btnApplyGenres);
        MaterialButton btnReset = view.findViewById(R.id.btnResetGenres);
        ChipGroup chipGroup = view.findViewById(R.id.chipGroupGenres);

        btnApply.setOnClickListener(v -> {
            selectedGenres.clear();

            for (int id : chipGroup.getCheckedChipIds()) {
                Chip chip = view.findViewById(id);
                selectedGenres.add(chip.getText().toString());
            }

            applyFilters();
            dialog.dismiss();
        });

        btnReset.setOnClickListener(v -> {
            chipGroup.clearCheck();
            selectedGenres.clear();
            applyFilters();
            dialog.dismiss();
        });

        dialog.show();
    }




}

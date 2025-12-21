package com.example.cpserials.ui.detail;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.cpserials.R;
import com.example.cpserials.model.ShowEntity;
import com.example.cpserials.vm.DetailViewModel;

/**
 * DetailActivity: отображение подробной карточки шоу, комментарий, рейтинг и избранное.
 *
 * Ожидает Serializable extra с ключом EXTRA_SHOW (ShowEntity).
 * Здесь используется Glide для загрузки постера (placeholder + error + кэширование).
 */
public class DetailActivity extends AppCompatActivity {

    public static final String EXTRA_SHOW = "extra_show";

    private ImageView ivPoster;
    private TextView tvTitle, tvStatus, tvGenres, tvSeasons, tvSummary, tvChannel;
    private EditText etComment;
    private RatingBar ratingBar;
    private CheckBox cbFavorite;
    private Button btnSave;

    private DetailViewModel viewModel;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        ivPoster = findViewById(R.id.ivPoster);
        tvTitle = findViewById(R.id.tvTitle);
        tvStatus = findViewById(R.id.tvStatus);
        tvGenres = findViewById(R.id.tvGenres);
        tvSeasons = findViewById(R.id.tvSeasons);
        tvSummary = findViewById(R.id.tvSummary);
        tvChannel = findViewById(R.id.tvChannel);
        etComment = findViewById(R.id.etComment);
        ratingBar = findViewById(R.id.ratingBar);
        cbFavorite = findViewById(R.id.cbFavorite);
        btnSave = findViewById(R.id.btnSave);

        viewModel = new ViewModelProvider(this).get(DetailViewModel.class);

        // Получаем переданный объект (если есть)
        Object extra = getIntent().getSerializableExtra(EXTRA_SHOW);
        if (extra instanceof ShowEntity) {
            viewModel.setShow((ShowEntity) extra);
        }

        // Наблюдаем за объектом
        viewModel.getShow().observe(this, new Observer<ShowEntity>() {
            @Override
            public void onChanged(ShowEntity s) {
                bindShow(s);
            }
        });

        cbFavorite.setOnClickListener(v -> viewModel.toggleFavorite());

        btnSave.setOnClickListener(v -> {
            String comment = etComment.getText() != null ? etComment.getText().toString() : "";
            float rating = ratingBar.getRating();
            viewModel.saveCommentAndRating(comment, rating);
            Toast.makeText(DetailActivity.this, "Saved", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
        });
    }

    private void bindShow(ShowEntity s) {
        if (s == null) return;

        tvTitle.setText(s.name != null ? s.name : "—");
        tvStatus.setText("Статус: " + (s.status != null ? s.status : "—"));

        if (s.genres != null && !s.genres.isEmpty()) {
            tvGenres.setText("Жанр: " + (TextUtils.join(", ", s.genres)));
            tvGenres.setVisibility(View.VISIBLE);
        } else {
            tvGenres.setText("Жанр: —");
            tvGenres.setVisibility(View.GONE);
        }

        if (s.channel != null && !s.channel.isEmpty()) {
            tvChannel.setText("Канал: " + s.channel);
            tvChannel.setVisibility(View.VISIBLE);
        } else {
            tvChannel.setText("Канал: —");
            tvChannel.setVisibility(View.VISIBLE);
        }

        if (s.seasons != null) {
            tvSeasons.setText(getString(R.string.seasons_format, s.seasons));
        } else {
            tvSeasons.setText(getString(R.string.seasons_format, 0));
        }

        tvSummary.setText(s.summary != null ? android.text.Html.fromHtml(s.summary) : "");

        etComment.setText(s.comment != null ? s.comment : "");
        ratingBar.setRating(s.userRating);
        cbFavorite.setChecked(s.isFavorite);

        // Glide загрузка большого постера (использует imageUrl из ShowEntity)
        String url = s.imageUrl;
        if (url != null && !url.isEmpty()) {
            Glide.with(this)
                    .load(url)
                    .placeholder(R.drawable.placeholder)
                    .error(R.drawable.placeholder)
                    .diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
                    .centerCrop()
                    .into(ivPoster);
        } else {
            // fallback placeholder
            ivPoster.setImageResource(R.drawable.placeholder);
        }
    }
}

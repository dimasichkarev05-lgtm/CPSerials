package com.example.cpserials.ui.list;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.cpserials.R;
import com.example.cpserials.model.ShowEntity;

import java.util.ArrayList;
import java.util.List;


public class ShowsAdapter extends RecyclerView.Adapter<ShowsAdapter.Holder> {

    private final List<ShowEntity> items = new ArrayList<>();
    private OnItemClickListener listener;
    private OnFavoriteClickListener favListener;

    public void notifyItemUpdated(ShowEntity show) {
    }

    public interface OnItemClickListener {
        void onItemClick(ShowEntity show);
    }

    public interface OnFavoriteClickListener {
        void onFavoriteClick(ShowEntity show);
    }

    public void setOnItemClickListener(OnItemClickListener l) {
        this.listener = l;
    }

    public void setOnFavoriteClickListener(OnFavoriteClickListener l) {
        this.favListener = l;
    }

    public void submitList(List<ShowEntity> list) {
        items.clear();
        if (list != null) items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_show, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class Holder extends RecyclerView.ViewHolder {

        ImageView ivPoster;
        TextView tvTitle;
        TextView tvStatus;
        ImageView ivFavorite;
        TextView tvGenres;
        TextView tvRating;


        Holder(@NonNull View itemView) {
            super(itemView);

            ivPoster = itemView.findViewById(R.id.ivPoster);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            ivFavorite = itemView.findViewById(R.id.ivFavorite);
            tvGenres = itemView.findViewById(R.id.tvGenres);
            tvRating = itemView.findViewById(R.id.tvRating);


            itemView.setOnClickListener(v -> {
                int pos = getAdapterPosition();
                if (listener != null && pos != RecyclerView.NO_POSITION) {
                    listener.onItemClick(items.get(pos));
                }
            });

            ivFavorite.setOnClickListener(v -> {
                int pos = getAdapterPosition();
                if (favListener != null && pos != RecyclerView.NO_POSITION) {
                    favListener.onFavoriteClick(items.get(pos));
                }
            });
        }

        void bind(ShowEntity s) {
            tvTitle.setText(s.name != null ? s.name : "—");
            tvStatus.setText(s.status != null ? s.status : "—");



            String url = s.imageUrl;
            if (url != null && !url.isEmpty()) {
                Glide.with(ivPoster.getContext())
                        .load(url)
                        .placeholder(R.drawable.placeholder)
                        .error(R.drawable.placeholder)
                        .diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
                        .centerCrop()
                        .into(ivPoster);
            } else {
                ivPoster.setImageResource(R.drawable.placeholder);
            }

            // favorite icon state
            if (s.isFavorite) {
                ivFavorite.setImageResource(R.drawable.ic_favorite_filled);
            } else {
                ivFavorite.setImageResource(R.drawable.ic_favorite_border);
            }
            // покрасить PNG в красный
            ivFavorite.setColorFilter(Color.RED);

            // ЖАНРЫ
            if (s.genres != null && !s.genres.isEmpty()) {
                int limit = Math.min(3, s.genres.size());
                tvGenres.setText(
                        android.text.TextUtils.join(", ", s.genres.subList(0, limit))
                );
                tvGenres.setVisibility(View.VISIBLE);
            } else {
                tvGenres.setVisibility(View.GONE);
            }

            // РЕЙТИНГ
            if (s.rating != null) {
                tvRating.setText("★ " + s.rating);
                tvRating.setVisibility(View.VISIBLE);
            } else {
                tvRating.setText("—");
                tvRating.setVisibility(View.VISIBLE);
            }
        }

        /**
         * Найти элемент по id, обновить его и вызвать notifyItemChanged.
         * Использовать из UI после локального изменения состояния show (например, toggle favorite).
         */
        public void notifyItemUpdated(com.example.cpserials.model.ShowEntity show) {
            if (show == null) return;
            for (int i = 0; i < items.size(); i++) {
                ShowEntity current = items.get(i);
                if (current != null && current.id == show.id) {
                    items.set(i, show);
                    notifyItemChanged(i);
                    return;
                }
            }
        }



    }
}

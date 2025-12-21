package com.example.cpserials.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.TypeConverters;

import com.example.cpserials.model.Show;
import java.io.Serializable;
import java.util.List;

/**
 * Room entity для сериалов.
 */
@Entity(tableName = "shows")
public class ShowEntity implements Serializable {

    @PrimaryKey
    public int id;

    // Серверные / отображаемые поля
    public String name;
    public String status;
    public Integer seasons;    // может быть null, если не рассчитываем сразу
    public String imageUrl;    // URL до постера (medium или original)
    public String summary;
    public String channel;

    @TypeConverters(Converters.class)
    public List<String> genres;
    public Double rating;

    // Локальные поля (хранимые в БД)
    public boolean isFavorite;
    public String comment;
    public float userRating;

    // Timestamps (ms)
    public long createdAt; // время добавления в избранное (0 если не задано)
    public long updatedAt; // время последнего изменения (0 если не задано)

    public ShowEntity() { }

    public static ShowEntity fromNetworkShow(Show s) {
        ShowEntity e = new ShowEntity();
        if (s == null) return e;

        e.id = s.id;
        e.name = s.name;
        e.status = s.status;

        // seasons не предоставляется напрямую API
        e.seasons = null;

        e.imageUrl = (s.image != null) ? s.image.medium : null;
        e.summary = s.summary;
        e.genres = s.genres;

        e.isFavorite = false;
        e.comment = "";
        e.userRating = 0f;

        if (s.rating != null) {
            e.rating = s.rating.average;
        }

        if (s.network != null && s.network.name != null) {
            e.channel = s.network.name;
        } else if (s.webChannel != null && s.webChannel.name != null) {
            e.channel = s.webChannel.name;
        } else {
            e.channel = null;
        }

        // createdAt/updatedAt = 0 — repository проставит их при "добавлении в избранное"
        e.createdAt = 0L;
        e.updatedAt = 0L;

        return e;
    }

    @Override
    public String toString() {
        return "ShowEntity{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", status='" + status + '\'' +
                ", seasons=" + seasons +
                ", imageUrl='" + imageUrl + '\'' +
                ", isFavorite=" + isFavorite +
                ", userRating=" + userRating +
                '}';
    }
}

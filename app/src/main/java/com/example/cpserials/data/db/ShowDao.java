package com.example.cpserials.data.db;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.cpserials.model.ShowEntity;

import java.util.List;

@Dao
public interface ShowDao {

    @Query("SELECT * FROM shows ORDER BY name ASC")
    LiveData<List<ShowEntity>> getAll();

    @Query("SELECT * FROM shows WHERE isFavorite = 1 ORDER BY name ASC")
    LiveData<List<ShowEntity>> getFavorites();

    @Query("SELECT * FROM shows WHERE name LIKE '%' || :query || '%' ORDER BY name ASC")
    LiveData<List<ShowEntity>> searchByName(String query);

    @Query("SELECT * FROM shows WHERE status = :status ORDER BY name ASC")
    LiveData<List<ShowEntity>> filterByStatus(String status);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<ShowEntity> shows);

    @Update
    void update(ShowEntity show);

    @Query("UPDATE shows SET isFavorite = :fav WHERE id = :id")
    void setFavorite(int id, boolean fav);

    @Query("DELETE FROM shows WHERE id = :id")
    void deleteById(int id);

    // Синхронный метод — нужен для merge-логики в репозитории
    @Query("SELECT * FROM shows")
    List<ShowEntity> getAllSync();



    @Query("SELECT * FROM shows WHERE status = :status")
    LiveData<List<ShowEntity>> getByStatus(String status);

    /*
     genres хранится как строка (например: "Drama, Comedy")
     фильтрация через LIKE
    */
    @Query(
            "SELECT * FROM shows " +
                    "WHERE (:status IS NULL OR status = :status) " +
                    "AND ( " +
                    "(:g1 IS NOT NULL AND genres LIKE '%' || :g1 || '%') " +
                    "OR (:g2 IS NOT NULL AND genres LIKE '%' || :g2 || '%') " +
                    "OR (:g3 IS NOT NULL AND genres LIKE '%' || :g3 || '%') " +
                    "OR (:g4 IS NOT NULL AND genres LIKE '%' || :g4 || '%') " +
                    "OR (:g5 IS NOT NULL AND genres LIKE '%' || :g5 || '%') " +
                    ")"
    )
    LiveData<List<ShowEntity>> filterByStatusAndGenres(
            String status,
            String g1, String g2, String g3, String g4, String g5
    );




}

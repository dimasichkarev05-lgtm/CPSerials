package com.example.cpserials.network;

import com.example.cpserials.model.Show;

/**
 * DTO, используемый для mock backend (Postman).
 * Поля простые — только то, что нужно для синхронизации "избранного".
 */
public class FavoriteDto {
    public Integer id;       // id записи на mock сервере
    public Integer showId;   // id шоу (соответствует ShowEntity.id)
    public Long createdAt;   // ms since epoch (опционально)
    public Long updatedAt;   // ms since epoch (опционально)
    public String comment;   // комментарий пользователя
    public Float userRating; // рейтинг пользователя
    public Show show;        // опционально — если сервер возвращает вложенный объект show

    public FavoriteDto() {}
}

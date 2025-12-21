package com.example.cpserials.network;

import com.google.gson.annotations.SerializedName;

public class SeasonDto {

    @SerializedName("id")
    public int id;

    @SerializedName("number")
    public Integer number;

    @SerializedName("episodeOrder")
    public Integer episodeOrder;
}

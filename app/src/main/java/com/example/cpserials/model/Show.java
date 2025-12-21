package com.example.cpserials.model;

import java.util.List;

public class Show {
    public int id;
    public String name;
    public String type;
    public String language;
    public List<String> genres;
    public String status;
    public String premiered;
    public Rating rating;
    public Image image;
    public String summary;
    public String officialSite;
    public Network network;
    public Network webChannel;

}


class Image {
    public String medium; // часто используется для списка
    public String original; // крупное изображение
}
class Network {
    public String name;
}
class Rating {
    public Double average;
}

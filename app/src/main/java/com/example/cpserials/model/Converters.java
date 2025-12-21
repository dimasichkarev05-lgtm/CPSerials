package com.example.cpserials.model;

import androidx.room.TypeConverter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * TypeConverters для Room:
 * Преобразуем List<String> <-> String, используя разделитель "||".
 */
public class Converters {

    private static final String SEP = "||";

    @TypeConverter
    public static String fromGenresList(List<String> genres) {
        if (genres == null || genres.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        for (String s : genres) {
            String t = (s == null) ? "" : s.trim();
            if (!first) {
                sb.append(SEP);
            }
            sb.append(t);
            first = false;
        }
        return sb.toString();
    }

    @TypeConverter
    public static List<String> toGenresList(String data) {
        if (data == null || data.isEmpty()) return Collections.emptyList();
        String[] parts = data.split("\\|\\|");
        List<String> out = new ArrayList<>(parts.length);
        for (String p : parts) {
            if (p == null) continue;
            String t = p.trim();
            if (!t.isEmpty()) {
                out.add(t);
            }
        }
        return out;
    }
}

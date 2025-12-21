package com.example.cpserials.network;

import com.example.cpserials.model.Show;

/**
 * Ответ TVMaze для поиска:
 * [
 *   { "score": 17.5, "show": { ... } }
 * ]
 */
public class SearchResult {
    public double score;
    public Show show;
}

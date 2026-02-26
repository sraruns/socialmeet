package com.social.meet.dto;

import java.util.List;

public record PagedResponse<T>(
    List<T> content,
    int page,
    int size,
    int totalElements,
    int totalPages
) {
    public static <T> PagedResponse<T> of(List<T> all, int page, int size) {
        int total = all.size();
        int totalPages = size == 0 ? 1 : (int) Math.ceil((double) total / size);
        int from = Math.min(page * size, total);
        int to = Math.min(from + size, total);
        return new PagedResponse<>(all.subList(from, to), page, size, total, totalPages);
    }
}

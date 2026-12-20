package com.codewalnut.catalog.dto.response;

import java.util.List;
import java.util.function.Function;
import org.springframework.data.domain.Page;

/**
 * A stable JSON envelope for one page of results. Spring's {@link Page} is not serialized
 * directly, because its JSON shape is an implementation detail and is not guaranteed to stay
 * the same across versions.
 *
 * @param total exact number of matching items, before pagination
 * @param totalPages {@code ceil(total / size)}, or 0 when nothing matches
 */
public record PagedResponse<T>(List<T> items, int page, int size, long total, int totalPages) {

    public PagedResponse {
        items = List.copyOf(items);
    }

    public static <S, T> PagedResponse<T> from(Page<S> page, Function<? super S, ? extends T> mapper) {
        return new PagedResponse<>(
                page.getContent().stream().<T>map(mapper).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages());
    }
}

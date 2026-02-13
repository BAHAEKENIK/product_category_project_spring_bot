package com.shopapi.common.pagination;

import lombok.Builder;
import lombok.Getter;
import org.springframework.data.domain.Page;

@Getter
@Builder
public class PaginationMeta {

    private final int page;
    private final int size;
    private final long totalElements;
    private final int totalPages;
    private final String sort;

    public static PaginationMeta fromPage(Page<?> page, String sort) {
        return PaginationMeta.builder()
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .sort(sort)
                .build();
    }
}

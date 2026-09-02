package com.ticketsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * EN: Generic pagination wrapper so every list endpoint returns a consistent shape
 *     (content, page number, size, totalElements, totalPages) for the frontend clients.
 * TR: Her liste endpoint'inin tutarlı bir yapı (content, sayfa no, boyut, toplam eleman,
 *     toplam sayfa) döndürmesi için genel (generic) sayfalama sarmalayıcısı.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PageResponseDTO<T> {
    private List<T> content;
    private int pageNumber;
    private int pageSize;
    private long totalElements;
    private int totalPages;
    private boolean last;

    public static <T> PageResponseDTO<T> from(Page<T> page) {
        return PageResponseDTO.<T>builder()
                .content(page.getContent())
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .build();
    }
}

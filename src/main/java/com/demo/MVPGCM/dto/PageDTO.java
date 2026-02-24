package com.demo.MVPGCM.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * DTO para paginacao padronizada.
 * Encapsula informacoes de paginacao de forma consistente.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PageDTO<T> {

    private List<T> content;
    private int pageNumber;
    private int pageSize;
    private long totalElements;
    private int totalPages;
    private boolean first;
    private boolean last;
    private boolean hasNext;
    private boolean hasPrevious;

    /**
     * Converte um Page do Spring Data para PageDTO.
     */
    public static <T> PageDTO<T> fromPage(Page<T> page) {
        return PageDTO.<T>builder()
                .content(page.getContent())
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .hasNext(page.hasNext())
                .hasPrevious(page.hasPrevious())
                .build();
    }

    /**
     * Converte um Page para PageDTO com mapeamento de entidade para DTO.
     */
    public static <E, D> PageDTO<D> fromPage(Page<E> page, Function<E, D> mapper) {
        List<D> content = page.getContent().stream()
                .map(mapper)
                .collect(Collectors.toList());

        return PageDTO.<D>builder()
                .content(content)
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .hasNext(page.hasNext())
                .hasPrevious(page.hasPrevious())
                .build();
    }

    /**
     * Retorna numeros de pagina para navegacao.
     * Limita a 5 paginas visiveis com ellipsis.
     */
    public List<Integer> getPageNumbers() {
        int start = Math.max(0, pageNumber - 2);
        int end = Math.min(totalPages - 1, pageNumber + 2);

        return java.util.stream.IntStream.rangeClosed(start, end)
                .boxed()
                .collect(Collectors.toList());
    }
}

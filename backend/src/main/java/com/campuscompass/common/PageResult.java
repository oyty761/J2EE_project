package com.campuscompass.common;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

/**
 * 统一分页响应 {list, total, page, size}
 */
@Data
@AllArgsConstructor
public class PageResult<T> {

    private List<T> list;
    private Long total;
    private Integer page;
    private Integer size;

    public static <T> PageResult<T> of(List<T> list, Long total, Integer page, Integer size) {
        return new PageResult<>(list, total, page, size);
    }
}

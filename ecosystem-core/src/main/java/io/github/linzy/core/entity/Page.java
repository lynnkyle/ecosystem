package io.github.linzy.core.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @ClassName: Page
 * @Description:
 * @Author: Linzy
 * @Date: 2026-05-30 19:24:03
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Page<T> {
    private long current;
    private long size;
    private long total;
    private List<T> records;
}

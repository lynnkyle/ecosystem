package io.github.linzy.mybatisplus.utils;

import com.baomidou.mybatisplus.core.metadata.IPage;
import io.github.linzy.core.entity.Page;


public class PageHelper {
    public static <T> Page<T> convert(IPage<T> page) {
        return new Page<>(page.getCurrent(), page.getSize(), page.getTotal(), page.getRecords());
    }
}

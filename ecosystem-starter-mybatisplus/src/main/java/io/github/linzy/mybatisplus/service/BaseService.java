package io.github.linzy.mybatisplus.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import io.github.linzy.core.entity.Page;
import io.github.linzy.mybatisplus.utils.PageHelper;

public interface BaseService<T> extends IService<T> {
    default Page<T> findPage(long current, long size) {
        IPage<T> page = page(new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(current, size));
        return PageHelper.convert(page);
    }

    default Page<T> findPage(long current, long size, Wrapper<T> wrapper) {
        IPage<T> page = page(new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(current, size), wrapper);
        return PageHelper.convert(page);
    }
}

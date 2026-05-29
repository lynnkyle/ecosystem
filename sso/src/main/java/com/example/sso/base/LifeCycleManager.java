package com.example.sso.base;

/**
 * 对象生命周期管理器
 * @param <T>
 */
public interface LifeCycleManager<T> {

    /**
     * 创建
     *
     * @param key
     * @param value
     */
    void create(String key, T value);

    /**
     * 获取
     *
     * @param key
     * @return
     */
    T get(String key);

    /**
     * 删除
     *
     * @param key
     */
    void remove(String key);
}

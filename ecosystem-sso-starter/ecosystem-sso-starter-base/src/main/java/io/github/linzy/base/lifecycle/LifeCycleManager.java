package io.github.linzy.base.lifecycle;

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

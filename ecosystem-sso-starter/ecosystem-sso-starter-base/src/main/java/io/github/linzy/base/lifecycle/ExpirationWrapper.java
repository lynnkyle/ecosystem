package io.github.linzy.base.lifecycle;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
public class ExpirationWrapper<T> {

    /**
     * 过期数据对象
     */
    private T object;

    /**
     * 过期时间
     */
    private Long expired;

    /**
     * 超时时间，单位（秒）
     */
    private int expiresIn;

    public ExpirationWrapper() {

    }

    public ExpirationWrapper(T object, int expiresIn) {
        super();
        this.object = object;
        this.expiresIn = expiresIn;
        this.expired = System.currentTimeMillis() + (long) expiresIn * 1000;
    }

    public boolean checkExpired() {
        return expired != null && System.currentTimeMillis() > expired;
    }
}

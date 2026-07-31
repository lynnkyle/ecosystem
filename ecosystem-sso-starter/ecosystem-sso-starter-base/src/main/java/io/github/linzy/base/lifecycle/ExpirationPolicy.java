package io.github.linzy.base.lifecycle;

public interface ExpirationPolicy {

    /**
     * 定时清理时效过期的凭证
     */
    void verifyExpired();

}

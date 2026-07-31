package io.github.linzy.base.enums;

import lombok.Getter;

@Getter
public enum GrantTypeEnum {
    /**
     * 授权码模式
     */
    AUTHORIZATION_CODE("authorization_code");

    private final String value;

    GrantTypeEnum(String value) {
        this.value = value;
    }
}

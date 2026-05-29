package com.example.sso.manager.entity.enums;

import lombok.Getter;

@Getter
public enum GrantTypeEnum {
    /**
     * 授权码模式
     */
    AUTHORIZATION_CODE("授权码模式", "authorization_code");

    private String text;

    private String value;

    GrantTypeEnum(String text, String value) {
        this.text = text;
        this.value = value;
    }
}

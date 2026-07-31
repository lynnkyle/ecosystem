package io.github.linzy.base.enums;

import lombok.Getter;

@Getter
public enum ErrorCode {

    COMMON_SUCCESS(20000, "请求成功"),
    COMMON_FAILED(40000, "请求失败");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

}

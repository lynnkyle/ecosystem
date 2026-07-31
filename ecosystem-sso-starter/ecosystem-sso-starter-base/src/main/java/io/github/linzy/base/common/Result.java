package io.github.linzy.base.common;

import io.github.linzy.base.enums.ErrorCode;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
public class Result<T> {
    private int code;
    private String message;
    private T data;
    private String description;

    public Result(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public Result(int code, String message, T data, String description) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.description = description;
    }

    public Result(ErrorCode errorCode, T data) {
        this.code = errorCode.getCode();
        this.message = errorCode.getMessage();
        this.data = data;
    }

    public Result(ErrorCode errorCode, T data, String description) {
        this.code = errorCode.getCode();
        this.message = errorCode.getMessage();
        this.data = data;
        this.description = description;
    }

    public static <T> Result<T> success(int code, String message, T data, String description) {
        return new Result<>(code, message, data, description);
    }

    public static <T> Result<T> success(ErrorCode errorCode, T data) {
        return new Result<>(errorCode, data);
    }

    public static <T> Result<T> failed(int code, String message, String description) {
        return new Result<>(code, message, null, description);
    }

    public static <T> Result<T> failed(ErrorCode errorCode, String description) {
        return new Result<>(errorCode, null, description);
    }
}

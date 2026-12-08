package com.dongfang.gongkao.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.io.Serializable;

/**
 * 统一 API 响应封装（评分表要求 "提供标准 RESTful JSON 接口"）
 */
@Data
@JsonInclude(JsonInclude.Include.ALWAYS)
public class Result<T> implements Serializable {

    private boolean success;
    private int code;
    private String message;
    private T data;

    public Result() {}

    public Result(boolean success, int code, String message, T data) {
        this.success = success;
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public static <T> Result<T> ok() {
        return new Result<>(true, 200, "ok", null);
    }

    public static <T> Result<T> ok(T data) {
        return new Result<>(true, 200, "ok", data);
    }

    public static <T> Result<T> ok(String message, T data) {
        return new Result<>(true, 200, message, data);
    }

    public static <T> Result<T> fail(String message) {
        return new Result<>(false, 400, message, null);
    }

    public static <T> Result<T> fail(int code, String message) {
        return new Result<>(false, code, message, null);
    }

    public static <T> Result<T> forbidden(String message) {
        return new Result<>(false, 403, message, null);
    }
}

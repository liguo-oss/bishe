package com.example.lostfound.common;

import lombok.Data; //

/**
 * 统一返回结果封装类
 * @param <T> 数据类型
 */
@Data
public class Result<T> {

    private Integer code; // 状态码：200成功，500失败等
    private String message; // 提示信息
    private T data; // 返回的数据

    // 构造函数
    public Result() {}

    public Result(Integer code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    /**
     * 成功返回方法 (默认 code 200)
     */
    public static <T> Result<T> success(T data) {
        return new Result<>(200, "操作成功", data);
    }

    public static <T> Result<T> success(String message, T data) {
        return new Result<>(200, message, data);
    }

    // 对应你代码中的 Result.success("消息发送成功！等待对方回复。")
    // 这种情况下 data 为 null
    public static <T> Result<T> success(String message) {
        return new Result<>(200, message, null);
    }

    /**
     * 失败返回方法 (默认 code 500 或自定义)
     */
    public static <T> Result<T> error(String message) {
        return new Result<>(500, message, null);
    }

    public static <T> Result<T> error(Integer code, String message) {
        return new Result<>(code, message, null);
    }
}
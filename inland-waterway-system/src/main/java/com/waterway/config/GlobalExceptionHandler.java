package com.waterway.config;

import com.waterway.dto.Result;
import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.util.stream.Collectors;

/**
 * 全局异常处理器
 * 
 * 统一处理系统中发生的各类异常，并返回标准化的错误响应格式
 * 支持的异常类型：
 * 1. RuntimeException - 运行时异常
 * 2. MethodArgumentNotValidException - 参数校验异常
 * 3. MaxUploadSizeExceededException - 文件上传大小超限异常
 * 4. Exception - 其他未知异常
 * 
 * @author Waterway
 * @version 1.0
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理运行时异常
     * 
     * @param e RuntimeException 实例
     * @return Result<?> 标准化错误响应，HTTP 状态码 200
     */
    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(HttpStatus.OK)
    public Result<?> handleRuntimeException(RuntimeException e) {
        return Result.error(e.getMessage());
    }

    /**
     * 处理参数校验异常（@Validated/@Valid 注解校验失败）
     * 
     * @param e MethodArgumentNotValidException 实例
     * @return Result<?> 包含所有字段错误信息的响应，HTTP 状态码 200，业务码 400
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.OK)
    public Result<?> handleValidationException(MethodArgumentNotValidException e) {
        // 提取所有字段错误信息并用分号拼接
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        return Result.error(400, msg);
    }

    /**
     * 处理文件上传大小超限异常
     * 
     * @param e MaxUploadSizeExceededException 实例
     * @return Result<?> 错误提示响应，HTTP 状态码 200，业务码 400
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    @ResponseStatus(HttpStatus.OK)
    public Result<?> handleMaxUploadSize(MaxUploadSizeExceededException e) {
        return Result.error(400, "文件大小超过限制，最大支持 500MB");
    }

    /**
     * 处理通用异常（兜底方案）
     * 
     * @param e Exception 实例
     * @return Result<?> 包含异常信息的错误响应，HTTP 状态码 500
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<?> handleException(Exception e) {
        return Result.error("系统错误：" + e.getMessage());
    }
}

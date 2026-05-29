package com.example.push.config;

import com.example.push.dto.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 将「请求体无法解析」等默认 4xx 转为 HTTP 200 + ApiResponse.fail，避免浏览器控制台对 XHR 打 400 红字。
 * 业务仍以 body.code 为准。
 */
@RestControllerAdvice
public class ApiExceptionControllerAdvice {

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ApiResponse<Void>> handleUnreadable(HttpMessageNotReadableException ex) {
		return ResponseEntity.ok(ApiResponse.fail("请求体格式错误"));
	}
}

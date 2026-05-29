package com.example.push.controller;

import com.example.push.dto.ApiResponse;
import com.example.push.dto.AuthResponseDTO;
import com.example.push.dto.LoginRequest;
import com.example.push.dto.RegisterRequest;
import com.example.push.dto.ResetPasswordRequest;
import com.example.push.security.SecurityUtil;
import com.example.push.security.UserPrincipal;
import com.example.push.service.AuthService;
import com.example.push.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private final AuthService authService;
	private final UserService userService;

	public AuthController(AuthService authService, UserService userService) {
		this.authService = authService;
		this.userService = userService;
	}

	@PostMapping("/register")
	public ResponseEntity<ApiResponse<AuthResponseDTO>> register(@RequestBody RegisterRequest req) {
		try {
			return ResponseEntity.ok(ApiResponse.ok(authService.register(req)));
		} catch (Exception e) {
			// 业务失败仍返回 200，由 body 中 code/msg 表示错误，避免浏览器控制台对 4xx 打红字
			return ResponseEntity.ok(ApiResponse.fail(e.getMessage()));
		}
	}

	@PostMapping("/login")
	public ResponseEntity<ApiResponse<AuthResponseDTO>> login(@RequestBody(required = false) LoginRequest req) {
		if (req == null) {
			return ResponseEntity.ok(ApiResponse.fail("invalid credentials"));
		}
		return ResponseEntity.ok(authService.loginForApi(req.getUsername(), req.getPassword()));
	}

	@PostMapping("/reset-password")
	public ResponseEntity<ApiResponse<Boolean>> resetPassword(@RequestBody(required = false) ResetPasswordRequest req) {
		if (req == null) {
			return ResponseEntity.ok(ApiResponse.fail("请求体无效"));
		}
		try {
			userService.resetPasswordByUsernameAndNickname(req.getUsername(), req.getNickname(), req.getNewPassword());
			return ResponseEntity.ok(ApiResponse.ok(true));
		} catch (IllegalArgumentException e) {
			return ResponseEntity.ok(ApiResponse.fail(e.getMessage()));
		}
	}

	@GetMapping("/me")
	public ResponseEntity<ApiResponse<?>> me() {
		UserPrincipal principal = SecurityUtil.getCurrentPrincipal();
		if (principal == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.fail("not login"));
		}
		var profile = userService.getProfile(principal);
		return ResponseEntity.ok(ApiResponse.ok(profile));
	}
}


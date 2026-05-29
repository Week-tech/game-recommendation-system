package com.example.push.controller;

import com.example.push.dto.ApiResponse;
import com.example.push.dto.ChangePasswordRequest;
import com.example.push.dto.GameDetailDTO;
import com.example.push.dto.NicknameRequest;
import com.example.push.dto.TagDTO;
import com.example.push.dto.UserProfileDTO;
import com.example.push.dto.UpdateTagsRequest;
import com.example.push.security.SecurityUtil;
import com.example.push.security.UserPrincipal;
import com.example.push.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

	private final UserService userService;

	public UserController(UserService userService) {
		this.userService = userService;
	}

	@GetMapping("/me")
	public ResponseEntity<ApiResponse<UserProfileDTO>> me() {
		UserPrincipal principal = SecurityUtil.getCurrentPrincipal();
		if (principal == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.fail("not login"));
		}
		return ResponseEntity.ok(ApiResponse.ok(userService.getProfile(principal)));
	}

	@PostMapping("/me/tags")
	public ResponseEntity<ApiResponse<?>> updateTags(@RequestBody UpdateTagsRequest req) {
		UserPrincipal principal = SecurityUtil.getCurrentPrincipal();
		if (principal == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.fail("not login"));
		}
		try {
			userService.updateTags(principal, req);
			return ResponseEntity.ok(ApiResponse.ok(true));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.fail(e.getMessage()));
		}
	}

	@PostMapping("/me/password")
	public ResponseEntity<ApiResponse<?>> changePassword(@RequestBody ChangePasswordRequest req) {
		UserPrincipal principal = SecurityUtil.getCurrentPrincipal();
		if (principal == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.fail("not login"));
		}
		try {
			userService.changePassword(principal, req.getOldPassword(), req.getNewPassword());
			return ResponseEntity.ok(ApiResponse.ok(true));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.fail(e.getMessage()));
		}
	}

	@PostMapping(value = "/me/avatar", consumes = "multipart/form-data")
	public ResponseEntity<ApiResponse<?>> uploadAvatar(@RequestParam("file") MultipartFile file) {
		UserPrincipal principal = SecurityUtil.getCurrentPrincipal();
		if (principal == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.fail("not login"));
		}
		try {
			String path = userService.updateAvatar(principal, file);
			return ResponseEntity.ok(ApiResponse.ok(path));
		} catch (IOException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.fail("upload failed"));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.fail(e.getMessage()));
		}
	}

	@PutMapping("/me/nickname")
	public ResponseEntity<ApiResponse<?>> updateNickname(@RequestBody NicknameRequest req) {
		UserPrincipal principal = SecurityUtil.getCurrentPrincipal();
		if (principal == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.fail("not login"));
		}
		try {
			String nickname = req == null ? null : req.getNickname();
			if (nickname == null || nickname.isBlank()) {
				return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.fail("nickname required"));
			}
			userService.updateNickname(principal, nickname.trim());
			return ResponseEntity.ok(ApiResponse.ok(true));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.fail(e.getMessage()));
		}
	}

	@GetMapping("/me/favorites")
	public ResponseEntity<ApiResponse<List<GameDetailDTO>>> myFavorites(@RequestParam(required = false, defaultValue = "100") int limit) {
		UserPrincipal principal = SecurityUtil.getCurrentPrincipal();
		if (principal == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.fail("not login"));
		}
		int useLimit = Math.max(1, Math.min(limit, 300));
		return ResponseEntity.ok(ApiResponse.ok(userService.listFavorites(principal, useLimit)));
	}
}


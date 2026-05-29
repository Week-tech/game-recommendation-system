package com.example.push.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.push.dto.ApiResponse;
import com.example.push.dto.AuthResponseDTO;
import com.example.push.dto.RegisterRequest;
import com.example.push.entity.Tag;
import com.example.push.entity.User;
import com.example.push.mapper.TagMapper;
import com.example.push.mapper.UserMapper;
import com.example.push.mapper.UserTagMapper;
import com.example.push.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class AuthService {

	private final UserMapper userMapper;
	private final TagMapper tagMapper;
	private final UserTagMapper userTagMapper;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;

	public AuthService(UserMapper userMapper, TagMapper tagMapper, UserTagMapper userTagMapper, PasswordEncoder passwordEncoder, JwtService jwtService) {
		this.userMapper = userMapper;
		this.tagMapper = tagMapper;
		this.userTagMapper = userTagMapper;
		this.passwordEncoder = passwordEncoder;
		this.jwtService = jwtService;
	}

	public AuthResponseDTO register(RegisterRequest req) {
		if (req.getTagIds() == null || req.getTagIds().isEmpty() || req.getTagIds().size() > 6) {
			throw new IllegalArgumentException("tagIds must be 1~6");
		}

		User exists = userMapper.findByUsername(req.getUsername());
		if (exists != null) {
			throw new IllegalArgumentException("username already exists");
		}

		// validate tags
		List<Long> tagIds = new ArrayList<>(req.getTagIds());
		for (Long tid : tagIds) {
			if (tid == null) continue;
			Tag t = tagMapper.selectById(tid);
			if (t == null) {
				throw new IllegalArgumentException("tag not found: " + tid);
			}
		}

		User user = new User();
		user.setUsername(req.getUsername());
		user.setPasswordHash(passwordEncoder.encode(req.getPassword()));
		user.setNickname(req.getNickname());
		user.setRole("USER");
		user.setStatus(1);
		userMapper.insert(user);

		// userId is filled after insert
		Long userId = user.getId();
		if (userId == null) {
			throw new IllegalStateException("user insert failed");
		}

		for (int i = 0; i < tagIds.size(); i++) {
			Long tagId = tagIds.get(i);
			if (tagId == null) continue;
			var ut = new com.example.push.entity.UserTag();
			ut.setUserId(userId);
			ut.setTagId(tagId);
			ut.setSelectedOrder(i + 1);
			userTagMapper.insert(ut);
		}

		return login(req.getUsername(), req.getPassword());
	}

	public AuthResponseDTO login(String username, String password) {
		User user = userMapper.findByUsername(username);
		if (user == null || user.getStatus() == null || user.getStatus() != 1) {
			throw new IllegalArgumentException("invalid credentials");
		}
		if (!passwordEncoder.matches(password, user.getPasswordHash())) {
			throw new IllegalArgumentException("invalid credentials");
		}

		String token = jwtService.generateToken(user.getId(), user.getUsername(), user.getRole());
		AuthResponseDTO dto = new AuthResponseDTO();
		dto.setToken(token);
		dto.setRole(user.getRole());
		dto.setUserId(user.getId());
		dto.setUsername(user.getUsername());
		return dto;
	}

	/**
	 * 登录（供登录接口使用）：不向外抛业务异常，统一封装为 ApiResponse，便于始终返回 HTTP 200，
	 * 避免浏览器控制台对 4xx 打出红色 XHR 日志。
	 */
	public ApiResponse<AuthResponseDTO> loginForApi(String username, String password) {
		if (username == null || username.isBlank() || password == null) {
			return ApiResponse.fail("invalid credentials");
		}
		try {
			return ApiResponse.ok(login(username.trim(), password));
		} catch (IllegalArgumentException e) {
			return ApiResponse.fail(e.getMessage());
		}
	}
}


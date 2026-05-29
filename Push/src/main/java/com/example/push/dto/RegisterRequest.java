package com.example.push.dto;

import lombok.Data;

import java.util.List;

@Data
public class RegisterRequest {
	private String username;
	private String password;
	private String nickname;
	private List<Long> tagIds;
}


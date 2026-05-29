package com.example.push.dto;

import lombok.Data;

@Data
public class AuthResponseDTO {
	private String token;
	private String role;
	private Long userId;
	private String username;
}


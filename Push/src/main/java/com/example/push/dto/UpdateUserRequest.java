package com.example.push.dto;

import lombok.Data;

@Data
public class UpdateUserRequest {
	private String nickname;
	private String role; // USER / ADMIN
	private Integer status; // 1 enable, 0 disable
}


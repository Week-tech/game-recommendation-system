package com.example.push.dto;

import lombok.Data;

@Data
public class ResetPasswordRequest {
	private String username;
	/** 与注册时昵称一致，用于校验身份 */
	private String nickname;
	private String newPassword;
}

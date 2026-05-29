package com.example.push.dto;

import lombok.Data;

import java.util.List;

@Data
public class UserProfileDTO {
	private Long id;
	private String username;
	private String nickname;
	private String avatarPath;
	private String role;
	private List<TagDTO> tags;
}


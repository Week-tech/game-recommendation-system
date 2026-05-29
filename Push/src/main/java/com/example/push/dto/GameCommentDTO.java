package com.example.push.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class GameCommentDTO {
	private Long id;
	private Long gameId;
	private Long userId;
	private Long parentId;
	private Long replyToUserId;
	private String username;
	private String nickname;
	private String avatarUrl;
	private String replyToUsername;
	private String replyToNickname;
	private String replyToAvatarUrl;
	private String content;
	private Long likeCount;
	private Boolean liked;
	private LocalDateTime createdAt;
}

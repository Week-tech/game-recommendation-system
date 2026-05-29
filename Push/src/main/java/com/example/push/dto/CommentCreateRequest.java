package com.example.push.dto;

import lombok.Data;

@Data
public class CommentCreateRequest {
	private String content;
	private Long parentCommentId;
	private Long replyToUserId;
}

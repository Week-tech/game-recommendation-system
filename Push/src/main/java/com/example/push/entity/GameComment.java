package com.example.push.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("tb_game_comment")
public class GameComment {
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;

	@TableField("game_id")
	private Long gameId;

	@TableField("user_id")
	private Long userId;

	@TableField("parent_id")
	private Long parentId;

	@TableField("reply_to_user_id")
	private Long replyToUserId;

	private String content;
	private Long likeCount;
	private Integer status;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
}

package com.example.push.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("tb_game_comment_like")
public class GameCommentLike {
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;

	@TableField("comment_id")
	private Long commentId;

	@TableField("user_id")
	private Long userId;

	private LocalDateTime createdAt;
}

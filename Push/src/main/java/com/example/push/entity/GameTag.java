package com.example.push.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("tb_game_tag")
public class GameTag {
	@TableField("game_id")
	private Long gameId;

	@TableField("tag_id")
	private Long tagId;

	@TableField("created_at")
	private LocalDateTime createdAt;
}


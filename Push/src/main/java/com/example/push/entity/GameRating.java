package com.example.push.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("tb_game_rating")
public class GameRating {
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;

	@TableField("game_id")
	private Long gameId;

	@TableField("user_id")
	private Long userId;

	private Integer score;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
}

package com.example.push.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("tb_game_detail_image")
public class GameDetailImage {
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;

	@TableField("game_id")
	private Long gameId;

	@TableField("image_url")
	private String imageUrl;

	@TableField("sort_order")
	private Integer sortOrder;

	private Integer status;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
}

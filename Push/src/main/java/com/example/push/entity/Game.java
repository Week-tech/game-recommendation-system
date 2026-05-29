package com.example.push.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("tb_game")
public class Game {
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;

	@TableField("game_name")
	private String gameName;

	@TableField("cover_url")
	private String coverUrl;

	@TableField("game_description")
	private String gameDescription;

	@TableField("web_url")
	private String webUrl;

	@TableField("released_at")
	private LocalDate releasedAt;

	@TableField("is_hot")
	private Integer isHot;

	@TableField("hot_rank")
	private Integer hotRank;

	@TableField("is_new")
	private Integer isNew;

	@TableField("new_rank")
	private Integer newRank;

	@TableField("status")
	private Integer status;

	@TableField("sort_order")
	private Integer sortOrder;

	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
}


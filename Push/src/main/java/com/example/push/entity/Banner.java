package com.example.push.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("tb_banner")
public class Banner {
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;

	@TableField("banner_type")
	private String bannerType; // GAME / URL

	@TableField("game_id")
	private Long gameId;

	private String title;

	@TableField("image_url")
	private String imageUrl;

	@TableField("link_url")
	private String linkUrl;

	@TableField("sort_order")
	private Integer sortOrder;

	private Integer status;

	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
}


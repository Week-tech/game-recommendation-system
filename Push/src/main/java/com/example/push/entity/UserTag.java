package com.example.push.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("tb_user_tag")
public class UserTag {
	@TableField("user_id")
	private Long userId;

	@TableField("tag_id")
	private Long tagId;

	@TableField("selected_order")
	private Integer selectedOrder;

	@TableField("created_at")
	private LocalDateTime createdAt;
}


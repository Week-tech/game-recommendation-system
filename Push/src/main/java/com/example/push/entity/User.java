package com.example.push.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("tb_user")
public class User {
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;

	private String username;

	@TableField("password_hash")
	private String passwordHash;

	private String nickname;

	@TableField("avatar_path")
	private String avatarPath;

	private String role; // USER / ADMIN

	private Integer status; // 1 enable, 0 disable

	@TableField("last_login_time")
	private LocalDateTime lastLoginTime;

	@TableField("created_at")
	private LocalDateTime createdAt;

	@TableField("updated_at")
	private LocalDateTime updatedAt;
}


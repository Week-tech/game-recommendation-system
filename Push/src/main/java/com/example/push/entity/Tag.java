package com.example.push.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("tb_tag")
public class Tag {
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;

	private String tagName;

	private Integer sortOrder;

	private LocalDateTime createdAt;
}


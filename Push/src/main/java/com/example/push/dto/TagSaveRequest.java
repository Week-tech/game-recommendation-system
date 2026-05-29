package com.example.push.dto;

import lombok.Data;

@Data
public class TagSaveRequest {
	private String tagName;
	private Integer sortOrder;
}


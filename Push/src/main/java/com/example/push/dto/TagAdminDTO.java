package com.example.push.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TagAdminDTO {
	private Long id;
	private String tagName;
	private Integer sortOrder;
}


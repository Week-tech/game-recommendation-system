package com.example.push.dto;

import lombok.Data;

import java.util.List;

@Data
public class UpdateTagsRequest {
	private List<Long> tagIds;
}


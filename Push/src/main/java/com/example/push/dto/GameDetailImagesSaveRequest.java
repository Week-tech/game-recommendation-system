package com.example.push.dto;

import lombok.Data;

import java.util.List;

@Data
public class GameDetailImagesSaveRequest {
	private List<String> imageUrls;
}

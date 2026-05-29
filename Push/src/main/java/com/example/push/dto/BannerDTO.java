package com.example.push.dto;

import lombok.Data;

@Data
public class BannerDTO {
	private Long id;
	private String bannerType;
	private Long gameId;
	private String title;
	private String imageUrl;
	private String linkUrl;
	private Integer sortOrder;
}


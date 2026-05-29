package com.example.push.dto;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class GameDetailDTO {
	private Long id;
	private String gameName;
	private String coverUrl;
	private String gameDescription;
	private String webUrl;
	private LocalDate releasedAt;

	private Integer isHot;
	private Integer hotRank;
	private Integer isNew;
	private Integer newRank;

	private List<TagDTO> tags;
	private List<String> detailImages;

	private Long likeCount;
	private Long favoriteCount;
	private Long commentCount;
	private Double avgRating;

	private Boolean liked;
	private Boolean favorited;
	private Integer myRating;
}


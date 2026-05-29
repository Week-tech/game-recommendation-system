package com.example.push.dto;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class GameSaveRequest {
	private String gameName;
	private String coverUrl;
	private String gameDescription;
	private String webUrl;
	private LocalDate releasedAt;

	private Integer isHot;
	private Integer hotRank;
	private Integer isNew;
	private Integer newRank;

	private Integer status;
	private Integer sortOrder;

	private List<Long> tagIds;
}


package com.example.push.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GameCommentPageDTO {
	private List<GameCommentDTO> list;
	/** 主评论（楼主题）总数，用于分页 */
	private long totalRoots;
	private int page;
	private int pageSize;
}

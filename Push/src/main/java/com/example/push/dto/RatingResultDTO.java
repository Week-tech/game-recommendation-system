package com.example.push.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RatingResultDTO {
	private Integer myRating;
	private Double avgRating;
}

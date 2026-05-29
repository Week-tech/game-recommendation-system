package com.example.push.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ToggleStateDTO {
	private Boolean active;
	private Long total;
}

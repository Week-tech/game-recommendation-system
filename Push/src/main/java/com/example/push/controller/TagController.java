package com.example.push.controller;

import com.example.push.dto.ApiResponse;
import com.example.push.dto.TagDTO;
import com.example.push.service.TagService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tags")
public class TagController {
	private final TagService tagService;

	public TagController(TagService tagService) {
		this.tagService = tagService;
	}

	@GetMapping
	public ResponseEntity<ApiResponse<List<TagDTO>>> list() {
		return ResponseEntity.ok(ApiResponse.ok(tagService.listAll()));
	}
}


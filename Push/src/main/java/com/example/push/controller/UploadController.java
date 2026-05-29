package com.example.push.controller;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import com.example.push.dto.ApiResponse;

@RestController
@RequestMapping("/api/uploads")
public class UploadController {

	@GetMapping("/avatars/{filename:.+}")
	public ResponseEntity<byte[]> avatar(@PathVariable String filename) throws IOException {
		// 注意：上传头像时写入目录为 {user.dir}/uploads/avatars
		Path root = Paths.get(System.getProperty("user.dir"), "uploads", "avatars");
		Path file = root.resolve(filename).normalize();

		// 防止路径穿越（只允许文件名层级）
		if (!file.startsWith(root)) {
			return ResponseEntity.badRequest().build();
		}

		if (!Files.exists(file) || !Files.isRegularFile(file)) {
			return ResponseEntity.notFound().build();
		}

		byte[] bytes = Files.readAllBytes(file);

		MediaType contentType = MediaType.APPLICATION_OCTET_STREAM;
		String probe = Files.probeContentType(file);
		if (probe != null) {
			try {
				contentType = MediaType.parseMediaType(probe);
			} catch (Exception ignored) {
				// keep fallback
			}
		}

		return ResponseEntity.ok()
			.header(HttpHeaders.CONTENT_TYPE, contentType.toString())
			.body(bytes);
	}

	@GetMapping("/covers/{filename:.+}")
	public ResponseEntity<byte[]> cover(@PathVariable String filename) throws IOException {
		Path root = Paths.get(System.getProperty("user.dir"), "uploads", "covers");
		Path file = root.resolve(filename).normalize();

		if (!file.startsWith(root)) {
			return ResponseEntity.badRequest().build();
		}

		if (!Files.exists(file) || !Files.isRegularFile(file)) {
			return ResponseEntity.notFound().build();
		}

		byte[] bytes = Files.readAllBytes(file);

		MediaType contentType = MediaType.APPLICATION_OCTET_STREAM;
		String probe = Files.probeContentType(file);
		if (probe != null) {
			try {
				contentType = MediaType.parseMediaType(probe);
			} catch (Exception ignored) {
				// keep fallback
			}
		}

		return ResponseEntity.ok()
			.header(HttpHeaders.CONTENT_TYPE, contentType.toString())
			.body(bytes);
	}

	@PostMapping("/covers")
	public ResponseEntity<ApiResponse<String>> uploadCover(@RequestParam("file") MultipartFile file) {
		if (file == null || file.isEmpty()) {
			return ResponseEntity.badRequest().body(ApiResponse.fail("file is required"));
		}

		String original = file.getOriginalFilename();
		String ext = "";
		if (original != null && original.contains(".")) {
			ext = original.substring(original.lastIndexOf('.'));
		}

		String fileName = java.util.UUID.randomUUID() + ext;
		Path uploadDir = Paths.get(System.getProperty("user.dir"), "uploads", "covers");
		try {
			Files.createDirectories(uploadDir);
			Path dest = uploadDir.resolve(fileName);
			file.transferTo(dest);

			// 返回相对路径，前端会拼接到 /api/uploads/covers/{filename}
			String path = "uploads/covers/" + fileName;
			return ResponseEntity.ok(ApiResponse.ok(path));
		} catch (Exception e) {
			return ResponseEntity.status(400).body(ApiResponse.fail(e.getMessage()));
		}
	}
}


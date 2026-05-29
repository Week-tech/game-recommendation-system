package com.example.push.controller;

import com.example.push.dto.ApiResponse;
import com.example.push.dto.CommentCreateRequest;
import com.example.push.dto.BannerDTO;
import com.example.push.dto.GameCommentPageDTO;
import com.example.push.dto.GameDetailDTO;
import com.example.push.dto.RatingRequest;
import com.example.push.dto.RatingResultDTO;
import com.example.push.dto.ToggleStateDTO;
import com.example.push.security.SecurityUtil;
import com.example.push.security.UserPrincipal;
import com.example.push.service.GameService;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api")
public class GameController {

	private final GameService gameService;

	public GameController(GameService gameService) {
		this.gameService = gameService;
	}

	@GetMapping("/banners")
	public ResponseEntity<ApiResponse<List<BannerDTO>>> banners() {
		return ResponseEntity.ok(ApiResponse.ok(gameService.listBanners()));
	}

	@GetMapping("/games/search")
	public ResponseEntity<ApiResponse<List<GameDetailDTO>>> games(
		@RequestParam(required = false) String keyword,
		@RequestParam(required = false) String tagIds,
		@RequestParam(required = false, defaultValue = "20") int limit
	) {
		List<Long> parsed = parseTagIds(tagIds);
		return ResponseEntity.ok(ApiResponse.ok(gameService.listGames(keyword, parsed, limit)));
	}

	@GetMapping("/games/{id}")
	public ResponseEntity<ApiResponse<GameDetailDTO>> gameDetail(@PathVariable Long id) {
		UserPrincipal principal = SecurityUtil.getCurrentPrincipal();
		Long userId = principal == null ? null : principal.getUserId();
		GameDetailDTO dto = gameService.getGameDetail(id, userId);
		if (dto == null) {
			return ResponseEntity.status(404).body(ApiResponse.fail("game not found"));
		}
		return ResponseEntity.ok(ApiResponse.ok(dto));
	}

	@GetMapping("/games/recommend")
	public ResponseEntity<ApiResponse<List<GameDetailDTO>>> recommend(
		@RequestParam(required = false) String tagIds,
		@RequestParam(required = false) String keyword,
		@RequestParam(required = false, defaultValue = "20") int limit
	) {
		UserPrincipal principal = SecurityUtil.getCurrentPrincipal();
		Long userId = principal == null ? null : principal.getUserId();
		// 关键：如果不传 tagIds，则让后端使用当前登录用户的兴趣标签进行推荐
		List<Long> parsed = null;
		if (org.springframework.util.StringUtils.hasText(tagIds)) {
			parsed = parseTagIds(tagIds);
		}

		// 兼容“搜索列表”：只要前端传了 keyword 参数（即使为空），都按 keyword+tags 返回列表
		// （keyword 为空时相当于不做名称过滤）
		if (keyword != null) {
			return ResponseEntity.ok(ApiResponse.ok(gameService.listGames(keyword, parsed, limit)));
		}

		// 否则走“兴趣推荐”
		return ResponseEntity.ok(ApiResponse.ok(gameService.recommend(userId, parsed, limit)));
	}

	private List<Long> parseTagIds(String tagIds) {
		if (!StringUtils.hasText(tagIds)) {
			return Collections.emptyList();
		}
		List<Long> list = new ArrayList<>();
		Arrays.stream(tagIds.split(","))
			.map(String::trim)
			.filter(s -> !s.isEmpty())
			.forEach(s -> list.add(Long.valueOf(s)));
		return list;
	}

	@GetMapping("/games/{id}/comments")
	public ResponseEntity<ApiResponse<GameCommentPageDTO>> comments(
		@PathVariable Long id,
		@RequestParam(required = false, defaultValue = "1") int page,
		@RequestParam(required = false, defaultValue = "6") int pageSize
	) {
		UserPrincipal principal = SecurityUtil.getCurrentPrincipal();
		Long userId = principal == null ? null : principal.getUserId();
		int ps = Math.max(1, Math.min(pageSize, 20));
		return ResponseEntity.ok(ApiResponse.ok(gameService.listCommentsPage(id, userId, page, ps)));
	}

	@PostMapping("/games/{id}/comments")
	public ResponseEntity<ApiResponse<Boolean>> createComment(@PathVariable Long id, @RequestBody CommentCreateRequest req) {
		UserPrincipal principal = SecurityUtil.getCurrentPrincipal();
		if (principal == null) return ResponseEntity.status(401).body(ApiResponse.fail("not login"));
		String content = req == null ? null : req.getContent();
		if (content == null || content.isBlank()) {
			return ResponseEntity.badRequest().body(ApiResponse.fail("comment required"));
		}
		try {
			gameService.addComment(id, principal.getUserId(), content.trim(), req.getParentCommentId(), req.getReplyToUserId());
		} catch (IllegalArgumentException e) {
			return ResponseEntity.badRequest().body(ApiResponse.fail(e.getMessage()));
		}
		return ResponseEntity.ok(ApiResponse.ok(true));
	}

	@PostMapping("/games/{gameId}/comments/{commentId}/like")
	public ResponseEntity<ApiResponse<ToggleStateDTO>> toggleCommentLike(@PathVariable Long gameId, @PathVariable Long commentId) {
		UserPrincipal principal = SecurityUtil.getCurrentPrincipal();
		if (principal == null) return ResponseEntity.status(401).body(ApiResponse.fail("not login"));
		try {
			return ResponseEntity.ok(ApiResponse.ok(gameService.toggleCommentLike(gameId, commentId, principal.getUserId())));
		} catch (IllegalArgumentException e) {
			return ResponseEntity.badRequest().body(ApiResponse.fail(e.getMessage()));
		}
	}

	@DeleteMapping("/games/{gameId}/comments/{commentId}")
	public ResponseEntity<ApiResponse<Boolean>> deleteComment(@PathVariable Long gameId, @PathVariable Long commentId) {
		UserPrincipal principal = SecurityUtil.getCurrentPrincipal();
		if (principal == null) return ResponseEntity.status(401).body(ApiResponse.fail("not login"));
		try {
			gameService.deleteCommentByOwner(gameId, commentId, principal.getUserId());
			return ResponseEntity.ok(ApiResponse.ok(true));
		} catch (IllegalArgumentException e) {
			String msg = e.getMessage();
			if ("no permission".equals(msg)) {
				return ResponseEntity.status(403).body(ApiResponse.fail(msg));
			}
			return ResponseEntity.badRequest().body(ApiResponse.fail(msg));
		}
	}

	@PostMapping("/games/{id}/like")
	public ResponseEntity<ApiResponse<ToggleStateDTO>> toggleLike(@PathVariable Long id) {
		UserPrincipal principal = SecurityUtil.getCurrentPrincipal();
		if (principal == null) return ResponseEntity.status(401).body(ApiResponse.fail("not login"));
		return ResponseEntity.ok(ApiResponse.ok(gameService.toggleLike(id, principal.getUserId())));
	}

	@PostMapping("/games/{id}/favorite")
	public ResponseEntity<ApiResponse<ToggleStateDTO>> toggleFavorite(@PathVariable Long id) {
		UserPrincipal principal = SecurityUtil.getCurrentPrincipal();
		if (principal == null) return ResponseEntity.status(401).body(ApiResponse.fail("not login"));
		return ResponseEntity.ok(ApiResponse.ok(gameService.toggleFavorite(id, principal.getUserId())));
	}

	@PostMapping("/games/{id}/rating")
	public ResponseEntity<ApiResponse<RatingResultDTO>> rateGame(@PathVariable Long id, @RequestBody RatingRequest req) {
		UserPrincipal principal = SecurityUtil.getCurrentPrincipal();
		if (principal == null) return ResponseEntity.status(401).body(ApiResponse.fail("not login"));
		Integer score = req == null ? null : req.getScore();
		if (score == null || score < 1 || score > 5) {
			return ResponseEntity.badRequest().body(ApiResponse.fail("score must between 1 and 5"));
		}
		return ResponseEntity.ok(ApiResponse.ok(gameService.rateGame(id, principal.getUserId(), score)));
	}
}


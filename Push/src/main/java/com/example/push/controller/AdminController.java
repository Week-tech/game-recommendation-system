package com.example.push.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.example.push.dto.*;
import com.example.push.entity.Game;
import com.example.push.entity.GameDetailImage;
import com.example.push.entity.GameTag;
import com.example.push.entity.Tag;
import com.example.push.entity.User;
import com.example.push.entity.UserTag;
import com.example.push.entity.Banner;
import com.example.push.mapper.BannerMapper;
import com.example.push.mapper.GameMapper;
import com.example.push.mapper.GameDetailImageMapper;
import com.example.push.mapper.GameTagMapper;
import com.example.push.mapper.TagMapper;
import com.example.push.mapper.UserMapper;
import com.example.push.security.SecurityUtil;
import com.example.push.security.UserPrincipal;
import com.example.push.service.TagService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

	private final TagMapper tagMapper;
	private final GameMapper gameMapper;
	private final GameTagMapper gameTagMapper;
	private final UserMapper userMapper;
	private final BannerMapper bannerMapper;
	private final GameDetailImageMapper gameDetailImageMapper;

	public AdminController(
		TagMapper tagMapper,
		GameMapper gameMapper,
		GameTagMapper gameTagMapper,
		UserMapper userMapper,
		BannerMapper bannerMapper,
		GameDetailImageMapper gameDetailImageMapper
	) {
		this.tagMapper = tagMapper;
		this.gameMapper = gameMapper;
		this.gameTagMapper = gameTagMapper;
		this.userMapper = userMapper;
		this.bannerMapper = bannerMapper;
		this.gameDetailImageMapper = gameDetailImageMapper;
	}

	@GetMapping("/tags")
	public ResponseEntity<ApiResponse<List<TagAdminDTO>>> listTags() {
		List<Tag> tags = tagMapper.selectList(new QueryWrapper<Tag>().orderByAsc("sort_order"));
		List<TagAdminDTO> dtos = tags.stream()
			.map(t -> new TagAdminDTO(t.getId(), t.getTagName(), t.getSortOrder()))
			.collect(Collectors.toList());
		return ResponseEntity.ok(ApiResponse.ok(dtos));
	}

	@PostMapping("/tags")
	public ResponseEntity<ApiResponse<TagAdminDTO>> createTag(@RequestBody TagSaveRequest req) {
		try {
			Tag tag = new Tag();
			tag.setTagName(req.getTagName());
			tag.setSortOrder(req.getSortOrder() == null ? 0 : req.getSortOrder());
			tagMapper.insert(tag);
			return ResponseEntity.ok(ApiResponse.ok(new TagAdminDTO(tag.getId(), tag.getTagName(), tag.getSortOrder())));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.fail(e.getMessage()));
		}
	}

	@PutMapping("/tags/{id}")
	public ResponseEntity<ApiResponse<TagAdminDTO>> updateTag(@PathVariable Long id, @RequestBody TagSaveRequest req) {
		try {
			Tag tag = tagMapper.selectById(id);
			if (tag == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.fail("tag not found"));
			tag.setTagName(req.getTagName());
			tag.setSortOrder(req.getSortOrder() == null ? 0 : req.getSortOrder());
			tagMapper.updateById(tag);
			return ResponseEntity.ok(ApiResponse.ok(new TagAdminDTO(tag.getId(), tag.getTagName(), tag.getSortOrder())));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.fail(e.getMessage()));
		}
	}

	@DeleteMapping("/tags/{id}")
	public ResponseEntity<ApiResponse<Boolean>> deleteTag(@PathVariable Long id) {
		try {
			tagMapper.deleteById(id);
			return ResponseEntity.ok(ApiResponse.ok(true));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.fail(e.getMessage()));
		}
	}

	@GetMapping("/games")
	public ResponseEntity<ApiResponse<List<Game>>> listGames() {
		List<Game> games = gameMapper.selectList(new QueryWrapper<Game>().orderByDesc("id"));
		return ResponseEntity.ok(ApiResponse.ok(games));
	}

	@PostMapping("/games")
	public ResponseEntity<ApiResponse<Game>> createGame(@RequestBody GameSaveRequest req) {
		try {
			Game game = new Game();
			game.setGameName(req.getGameName());
			game.setCoverUrl(req.getCoverUrl());
			game.setGameDescription(req.getGameDescription());
			game.setWebUrl(req.getWebUrl());
			game.setReleasedAt(req.getReleasedAt());
			game.setIsHot(req.getIsHot() == null ? 0 : req.getIsHot());
			game.setHotRank(req.getHotRank() == null ? 0 : req.getHotRank());
			game.setIsNew(req.getIsNew() == null ? 0 : req.getIsNew());
			game.setNewRank(req.getNewRank() == null ? 0 : req.getNewRank());
			game.setStatus(req.getStatus() == null ? 1 : req.getStatus());
			game.setSortOrder(req.getSortOrder() == null ? 0 : req.getSortOrder());
			gameMapper.insert(game);

			if (req.getTagIds() != null) {
				for (Long tagId : req.getTagIds()) {
					if (tagId == null) continue;
					GameTag gt = new GameTag();
					gt.setGameId(game.getId());
					gt.setTagId(tagId);
					gameTagMapper.insert(gt);
				}
			}

			return ResponseEntity.ok(ApiResponse.ok(game));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.fail(e.getMessage()));
		}
	}

	@PutMapping("/games/{id}")
	public ResponseEntity<ApiResponse<Boolean>> updateGame(@PathVariable Long id, @RequestBody GameSaveRequest req) {
		try {
			Game game = gameMapper.selectById(id);
			if (game == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.fail("game not found"));

			game.setGameName(req.getGameName());
			game.setCoverUrl(req.getCoverUrl());
			game.setGameDescription(req.getGameDescription());
			game.setWebUrl(req.getWebUrl());
			game.setReleasedAt(req.getReleasedAt());
			game.setIsHot(req.getIsHot() == null ? 0 : req.getIsHot());
			game.setHotRank(req.getHotRank() == null ? 0 : req.getHotRank());
			game.setIsNew(req.getIsNew() == null ? 0 : req.getIsNew());
			game.setNewRank(req.getNewRank() == null ? 0 : req.getNewRank());
			game.setStatus(req.getStatus() == null ? 1 : req.getStatus());
			game.setSortOrder(req.getSortOrder() == null ? 0 : req.getSortOrder());
			gameMapper.updateById(game);

			// replace tags
			gameTagMapper.delete(new QueryWrapper<GameTag>().eq("game_id", id));
			if (req.getTagIds() != null) {
				for (Long tagId : req.getTagIds()) {
					if (tagId == null) continue;
					GameTag gt = new GameTag();
					gt.setGameId(id);
					gt.setTagId(tagId);
					gameTagMapper.insert(gt);
				}
			}

			return ResponseEntity.ok(ApiResponse.ok(true));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.fail(e.getMessage()));
		}
	}

	@DeleteMapping("/games/{id}")
	public ResponseEntity<ApiResponse<Boolean>> deleteGame(@PathVariable Long id) {
		try {
			gameMapper.deleteById(id);
			return ResponseEntity.ok(ApiResponse.ok(true));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.fail(e.getMessage()));
		}
	}

	@GetMapping("/games/{id}/detail-images")
	public ResponseEntity<ApiResponse<List<GameDetailImage>>> listGameDetailImages(@PathVariable Long id) {
		List<GameDetailImage> list = gameDetailImageMapper.selectList(
			new QueryWrapper<GameDetailImage>().eq("game_id", id).orderByAsc("sort_order").orderByAsc("id")
		);
		return ResponseEntity.ok(ApiResponse.ok(list));
	}

	@PutMapping("/games/{id}/detail-images")
	public ResponseEntity<ApiResponse<Boolean>> saveGameDetailImages(@PathVariable Long id, @RequestBody GameDetailImagesSaveRequest req) {
		try {
			gameDetailImageMapper.delete(new QueryWrapper<GameDetailImage>().eq("game_id", id));
			if (req != null && req.getImageUrls() != null) {
				int order = 0;
				for (String u : req.getImageUrls()) {
					if (u == null || u.isBlank()) continue;
					GameDetailImage image = new GameDetailImage();
					image.setGameId(id);
					image.setImageUrl(u.trim());
					image.setSortOrder(order++);
					image.setStatus(1);
					gameDetailImageMapper.insert(image);
				}
			}
			return ResponseEntity.ok(ApiResponse.ok(true));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.fail(e.getMessage()));
		}
	}

	@GetMapping("/users")
	public ResponseEntity<ApiResponse<List<User>>> listUsers() {
		List<User> users = userMapper.selectList(new QueryWrapper<User>().orderByDesc("id"));
		return ResponseEntity.ok(ApiResponse.ok(users));
	}

	@PatchMapping("/users/{id}/status")
	public ResponseEntity<ApiResponse<Boolean>> updateUserStatus(@PathVariable Long id, @RequestParam Integer status) {
		try {
			userMapper.update(new UpdateWrapper<User>().eq("id", id).set("status", status));
			return ResponseEntity.ok(ApiResponse.ok(true));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.fail(e.getMessage()));
		}
	}

	@PatchMapping("/users/{id}/role")
	public ResponseEntity<ApiResponse<Boolean>> updateUserRole(@PathVariable Long id, @RequestParam String role) {
		try {
			if (role == null) return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.fail("role required"));
			String r = role.trim().toUpperCase();
			if (!r.equals("USER") && !r.equals("ADMIN")) {
				return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.fail("role must be USER or ADMIN"));
			}
			userMapper.update(new UpdateWrapper<User>().eq("id", id).set("role", r));
			return ResponseEntity.ok(ApiResponse.ok(true));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.fail(e.getMessage()));
		}
	}

	@PutMapping("/users/{id}")
	public ResponseEntity<ApiResponse<Boolean>> updateUser(@PathVariable Long id, @RequestBody UpdateUserRequest req) {
		try {
			if (req == null) return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.fail("body required"));
			UpdateWrapper<User> uw = new UpdateWrapper<User>().eq("id", id);
			if (req.getNickname() != null && !req.getNickname().isBlank()) {
				uw.set("nickname", req.getNickname().trim());
			}
			if (req.getRole() != null && !req.getRole().isBlank()) {
				String r = req.getRole().trim().toUpperCase();
				if (!r.equals("USER") && !r.equals("ADMIN")) {
					return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.fail("role must be USER or ADMIN"));
				}
				uw.set("role", r);
			}
			if (req.getStatus() != null) {
				uw.set("status", req.getStatus());
			}
			userMapper.update(uw);
			return ResponseEntity.ok(ApiResponse.ok(true));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.fail(e.getMessage()));
		}
	}

	@DeleteMapping("/users/{id}")
	public ResponseEntity<ApiResponse<Boolean>> deleteUser(@PathVariable Long id) {
		try {
			userMapper.deleteById(id);
			return ResponseEntity.ok(ApiResponse.ok(true));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.fail(e.getMessage()));
		}
	}

	@GetMapping("/banners")
	public ResponseEntity<ApiResponse<List<Banner>>> listBanners() {
		List<Banner> banners = bannerMapper.selectList(new QueryWrapper<Banner>().orderByAsc("sort_order").orderByDesc("id"));
		return ResponseEntity.ok(ApiResponse.ok(banners));
	}

	@PostMapping("/banners")
	public ResponseEntity<ApiResponse<Banner>> createBanner(@RequestBody BannerSaveRequest req) {
		try {
			Banner banner = new Banner();
			banner.setBannerType(req.getBannerType());
			banner.setGameId(req.getGameId());
			banner.setTitle(req.getTitle());
			banner.setImageUrl(req.getImageUrl());
			banner.setLinkUrl(req.getLinkUrl());
			banner.setSortOrder(req.getSortOrder() == null ? 0 : req.getSortOrder());
			banner.setStatus(req.getStatus() == null ? 1 : req.getStatus());
			bannerMapper.insert(banner);
			return ResponseEntity.ok(ApiResponse.ok(banner));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.fail(e.getMessage()));
		}
	}

	@PutMapping("/banners/{id}")
	public ResponseEntity<ApiResponse<Boolean>> updateBanner(@PathVariable Long id, @RequestBody BannerSaveRequest req) {
		try {
			Banner banner = bannerMapper.selectById(id);
			if (banner == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.fail("banner not found"));
			banner.setBannerType(req.getBannerType());
			banner.setGameId(req.getGameId());
			banner.setTitle(req.getTitle());
			banner.setImageUrl(req.getImageUrl());
			banner.setLinkUrl(req.getLinkUrl());
			banner.setSortOrder(req.getSortOrder() == null ? 0 : req.getSortOrder());
			banner.setStatus(req.getStatus() == null ? 1 : req.getStatus());
			bannerMapper.updateById(banner);
			return ResponseEntity.ok(ApiResponse.ok(true));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.fail(e.getMessage()));
		}
	}

	@DeleteMapping("/banners/{id}")
	public ResponseEntity<ApiResponse<Boolean>> deleteBanner(@PathVariable Long id) {
		try {
			bannerMapper.deleteById(id);
			return ResponseEntity.ok(ApiResponse.ok(true));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.fail(e.getMessage()));
		}
	}
}


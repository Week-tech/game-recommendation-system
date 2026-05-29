package com.example.push.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.push.dto.BannerDTO;
import com.example.push.dto.GameCommentDTO;
import com.example.push.dto.GameCommentPageDTO;
import com.example.push.dto.GameDetailDTO;
import com.example.push.dto.GameMatchCountDTO;
import com.example.push.dto.RatingResultDTO;
import com.example.push.dto.TagDTO;
import com.example.push.dto.ToggleStateDTO;
import com.example.push.entity.Banner;
import com.example.push.entity.GameComment;
import com.example.push.entity.GameCommentLike;
import com.example.push.entity.GameDetailImage;
import com.example.push.entity.GameFavorite;
import com.example.push.entity.GameLike;
import com.example.push.entity.GameRating;
import com.example.push.entity.Game;
import com.example.push.entity.Tag;
import com.example.push.mapper.BannerMapper;
import com.example.push.mapper.GameCommentMapper;
import com.example.push.mapper.GameCommentLikeMapper;
import com.example.push.mapper.GameDetailImageMapper;
import com.example.push.mapper.GameFavoriteMapper;
import com.example.push.mapper.GameLikeMapper;
import com.example.push.mapper.GameMapper;
import com.example.push.mapper.GameRatingMapper;
import com.example.push.mapper.GameTagMapper;
import com.example.push.mapper.TagMapper;
import com.example.push.mapper.UserTagMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class GameService {

	/**
	 * 未登录且无标签筛选时：与后台「热门」标记一致优先，再按热度值、上新值。
	 * （仅依赖 hot_rank 加权时，若库中 hot_rank 未维护则看起来不像「热门在前」。）
	 */
	private static final Comparator<Game> GUEST_HOT_ORDER = Comparator
		.comparingInt((Game g) -> (g.getIsHot() != null && g.getIsHot() == 1) ? 1 : 0)
		.reversed()
		.thenComparing(Game::getHotRank, Comparator.nullsLast(Comparator.reverseOrder()))
		.thenComparing(Game::getNewRank, Comparator.nullsLast(Comparator.reverseOrder()));

	private final GameMapper gameMapper;
	private final BannerMapper bannerMapper;
	private final TagMapper tagMapper;
	private final GameTagMapper gameTagMapper;
	private final UserTagMapper userTagMapper;
	private final GameDetailImageMapper gameDetailImageMapper;
	private final GameLikeMapper gameLikeMapper;
	private final GameFavoriteMapper gameFavoriteMapper;
	private final GameRatingMapper gameRatingMapper;
	private final GameCommentMapper gameCommentMapper;
	private final GameCommentLikeMapper gameCommentLikeMapper;

	public GameService(
		GameMapper gameMapper,
		BannerMapper bannerMapper,
		TagMapper tagMapper,
		GameTagMapper gameTagMapper,
		UserTagMapper userTagMapper,
		GameDetailImageMapper gameDetailImageMapper,
		GameLikeMapper gameLikeMapper,
		GameFavoriteMapper gameFavoriteMapper,
		GameRatingMapper gameRatingMapper,
		GameCommentMapper gameCommentMapper,
		GameCommentLikeMapper gameCommentLikeMapper
	) {
		this.gameMapper = gameMapper;
		this.bannerMapper = bannerMapper;
		this.tagMapper = tagMapper;
		this.gameTagMapper = gameTagMapper;
		this.userTagMapper = userTagMapper;
		this.gameDetailImageMapper = gameDetailImageMapper;
		this.gameLikeMapper = gameLikeMapper;
		this.gameFavoriteMapper = gameFavoriteMapper;
		this.gameRatingMapper = gameRatingMapper;
		this.gameCommentMapper = gameCommentMapper;
		this.gameCommentLikeMapper = gameCommentLikeMapper;
	}

	public List<BannerDTO> listBanners() {
		List<Banner> banners = bannerMapper.selectList(new QueryWrapper<Banner>().eq("status", 1).orderByAsc("sort_order"));
		return banners.stream().map(b -> {
			BannerDTO dto = new BannerDTO();
			dto.setId(b.getId());
			dto.setBannerType(b.getBannerType());
			dto.setGameId(b.getGameId());
			dto.setTitle(b.getTitle());
			dto.setImageUrl(b.getImageUrl());
			dto.setLinkUrl(b.getLinkUrl());
			dto.setSortOrder(b.getSortOrder());
			return dto;
		}).collect(Collectors.toList());
	}

	public List<GameDetailDTO> recommend(Long userId, List<Long> requestedTagIds, int limit) {
		List<Long> useTagIds;
		if (requestedTagIds != null) {
			useTagIds = requestedTagIds.stream().filter(Objects::nonNull).distinct().limit(6).collect(Collectors.toList());
		} else if (userId != null) {
			useTagIds = userTagMapper.findTagIdsByUserId(userId);
		} else {
			useTagIds = Collections.emptyList();
		}

		List<Game> games = gameMapper.selectList(new QueryWrapper<Game>().eq("status", 1));

		int maxHot = games.stream().map(Game::getHotRank).filter(Objects::nonNull).mapToInt(Integer::intValue).max().orElse(1);
		int maxNew = games.stream().map(Game::getNewRank).filter(Objects::nonNull).mapToInt(Integer::intValue).max().orElse(1);
		int tagCount = Math.max(1, useTagIds.size());

		Map<Long, Integer> matchCountMap = new HashMap<>();
		if (!useTagIds.isEmpty()) {
			List<GameMatchCountDTO> counts = gameTagMapper.selectMatchCountByTagIds(useTagIds);
			for (GameMatchCountDTO c : counts) {
				matchCountMap.put(c.getGameId(), c.getMatchCount());
			}
		}

		// 未登录且无可用标签时：无个性化，热门优先（与后台 is_hot / hot_rank 一致）
		boolean hotFirstRecommend = userId == null && useTagIds.isEmpty();
		if (hotFirstRecommend) {
			List<Game> sorted = new ArrayList<>(games);
			sorted.sort(GUEST_HOT_ORDER);
			return sorted.stream().limit(limit).map(g -> toGameDetailDTO(g, userId)).collect(Collectors.toList());
		}

		List<Map.Entry<Game, Double>> scored = new ArrayList<>();
		for (Game g : games) {
			int matchCount = matchCountMap.getOrDefault(g.getId(), 0);
			double tagScore = (double) matchCount / tagCount; // 0~1
			double hotScore = (double) (g.getHotRank() == null ? 0 : g.getHotRank()) / maxHot;
			double newScore = (double) (g.getNewRank() == null ? 0 : g.getNewRank()) / maxNew;
			double score = 0.2 * hotScore + 0.2 * newScore + 0.6 * tagScore;
			scored.add(Map.entry(g, score));
		}

		scored.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));
		return scored.stream().limit(limit).map(e -> toGameDetailDTO(e.getKey(), userId)).collect(Collectors.toList());
	}

	public List<GameDetailDTO> listGames(String keyword, List<Long> tagIds, int limit) {
		List<Game> games = gameMapper.selectList(new QueryWrapper<Game>()
			.eq("status", 1)
			.and(w -> {
				if (keyword != null && !keyword.isBlank()) {
					w.like("game_name", keyword.trim());
				}
			})
		);

		List<Long> useTagIds = tagIds == null ? Collections.emptyList() : tagIds.stream().filter(Objects::nonNull).distinct().limit(6).collect(Collectors.toList());

		Map<Long, Integer> matchCountMap = new HashMap<>();
		if (!useTagIds.isEmpty()) {
			List<GameMatchCountDTO> counts = gameTagMapper.selectMatchCountByTagIds(useTagIds);
			for (GameMatchCountDTO c : counts) {
				matchCountMap.put(c.getGameId(), c.getMatchCount());
			}
		}

		int maxHot = games.stream().map(Game::getHotRank).filter(Objects::nonNull).mapToInt(Integer::intValue).max().orElse(1);
		int maxNew = games.stream().map(Game::getNewRank).filter(Objects::nonNull).mapToInt(Integer::intValue).max().orElse(1);
		int tagCount = Math.max(1, useTagIds.size());

		// 无关键字且无标签筛选时：与未登录首页一致，热门优先
		boolean noKeyword = keyword == null || keyword.isBlank();
		boolean hotFirstList = noKeyword && useTagIds.isEmpty();
		if (hotFirstList) {
			List<Game> sorted = new ArrayList<>(games);
			sorted.sort(GUEST_HOT_ORDER);
			return sorted.stream().limit(limit).map(g -> toGameDetailDTO(g, null)).collect(Collectors.toList());
		}

		List<Map.Entry<Game, Double>> scored = new ArrayList<>();
		for (Game g : games) {
			int matchCount = matchCountMap.getOrDefault(g.getId(), 0);
			if (!useTagIds.isEmpty() && matchCount == 0) {
				continue; // 搜索标签时优先返回匹配项
			}
			double tagScore = (double) matchCount / tagCount;
			double hotScore = (double) (g.getHotRank() == null ? 0 : g.getHotRank()) / maxHot;
			double newScore = (double) (g.getNewRank() == null ? 0 : g.getNewRank()) / maxNew;
			double score = 0.2 * hotScore + 0.2 * newScore + 0.6 * tagScore;
			scored.add(Map.entry(g, score));
		}

		scored.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));
		return scored.stream().limit(limit).map(e -> toGameDetailDTO(e.getKey(), null)).collect(Collectors.toList());
	}

	public GameDetailDTO getGameDetail(Long gameId, Long currentUserId) {
		Game game = gameMapper.selectById(gameId);
		if (game == null) {
			return null;
		}
		return toGameDetailDTO(game, currentUserId);
	}

	public ToggleStateDTO toggleLike(Long gameId, Long userId) {
		QueryWrapper<GameLike> qw = new QueryWrapper<GameLike>().eq("game_id", gameId).eq("user_id", userId);
		GameLike old = gameLikeMapper.selectOne(qw.last("limit 1"));
		boolean active;
		if (old == null) {
			GameLike n = new GameLike();
			n.setGameId(gameId);
			n.setUserId(userId);
			n.setCreatedAt(LocalDateTime.now());
			gameLikeMapper.insert(n);
			active = true;
		} else {
			gameLikeMapper.deleteById(old.getId());
			active = false;
		}
		long total = gameLikeMapper.selectCount(new QueryWrapper<GameLike>().eq("game_id", gameId));
		return new ToggleStateDTO(active, total);
	}

	public ToggleStateDTO toggleFavorite(Long gameId, Long userId) {
		QueryWrapper<GameFavorite> qw = new QueryWrapper<GameFavorite>().eq("game_id", gameId).eq("user_id", userId);
		GameFavorite old = gameFavoriteMapper.selectOne(qw.last("limit 1"));
		boolean active;
		if (old == null) {
			GameFavorite n = new GameFavorite();
			n.setGameId(gameId);
			n.setUserId(userId);
			n.setCreatedAt(LocalDateTime.now());
			gameFavoriteMapper.insert(n);
			active = true;
		} else {
			gameFavoriteMapper.deleteById(old.getId());
			active = false;
		}
		long total = gameFavoriteMapper.selectCount(new QueryWrapper<GameFavorite>().eq("game_id", gameId));
		return new ToggleStateDTO(active, total);
	}

	public RatingResultDTO rateGame(Long gameId, Long userId, Integer score) {
		QueryWrapper<GameRating> qw = new QueryWrapper<GameRating>().eq("game_id", gameId).eq("user_id", userId);
		GameRating old = gameRatingMapper.selectOne(qw.last("limit 1"));
		if (old == null) {
			GameRating r = new GameRating();
			r.setGameId(gameId);
			r.setUserId(userId);
			r.setScore(score);
			r.setCreatedAt(LocalDateTime.now());
			r.setUpdatedAt(LocalDateTime.now());
			gameRatingMapper.insert(r);
		} else {
			old.setScore(score);
			old.setUpdatedAt(LocalDateTime.now());
			gameRatingMapper.updateById(old);
		}
		return new RatingResultDTO(score, calcAvgRating(gameId));
	}

	public List<GameCommentDTO> listComments(Long gameId, Long currentUserId, int limit) {
		// 未登录时 userId 不能传 null：JOIN 条件 cl.user_id = NULL 在 SQL 中语义错误，会导致查询异常
		Long uidForLikeJoin = currentUserId != null ? currentUserId : -1L;
		return gameCommentMapper.listByGameId(gameId, uidForLikeJoin, limit);
	}

	/** 按「主评论」分页，每条主评及其楼中楼回复一并返回（扁平列表，前端组树） */
	public GameCommentPageDTO listCommentsPage(Long gameId, Long currentUserId, int page, int pageSize) {
		Long uidForLikeJoin = currentUserId != null ? currentUserId : -1L;
		int p = Math.max(1, page);
		int ps = Math.max(1, Math.min(pageSize, 20));
		long totalRoots = gameCommentMapper.countRootByGame(gameId);
		int offset = (p - 1) * ps;
		List<Long> rootIds = gameCommentMapper.selectRootIdsPage(gameId, offset, ps);
		List<GameCommentDTO> list = rootIds.isEmpty()
			? Collections.emptyList()
			: gameCommentMapper.listForRoots(gameId, uidForLikeJoin, rootIds);
		return new GameCommentPageDTO(list, totalRoots, p, ps);
	}

	public void addComment(Long gameId, Long userId, String content, Long parentCommentId, Long replyToUserId) {
		Long useParentId = parentCommentId == null ? 0L : parentCommentId;
		if (useParentId > 0) {
			GameComment parent = gameCommentMapper.selectById(useParentId);
			if (parent == null || !Objects.equals(parent.getGameId(), gameId) || !Objects.equals(parent.getStatus(), 1)) {
				throw new IllegalArgumentException("parent comment not found");
			}
		}
		GameComment c = new GameComment();
		c.setGameId(gameId);
		c.setUserId(userId);
		c.setParentId(useParentId);
		c.setReplyToUserId(replyToUserId);
		c.setContent(content);
		c.setLikeCount(0L);
		c.setStatus(1);
		c.setCreatedAt(LocalDateTime.now());
		c.setUpdatedAt(LocalDateTime.now());
		gameCommentMapper.insert(c);
	}

	public ToggleStateDTO toggleCommentLike(Long gameId, Long commentId, Long userId) {
		GameComment comment = gameCommentMapper.selectById(commentId);
		if (comment == null || !Objects.equals(comment.getGameId(), gameId) || !Objects.equals(comment.getStatus(), 1)) {
			throw new IllegalArgumentException("comment not found");
		}
		QueryWrapper<GameCommentLike> qw = new QueryWrapper<GameCommentLike>().eq("comment_id", commentId).eq("user_id", userId);
		GameCommentLike old = gameCommentLikeMapper.selectOne(qw.last("limit 1"));
		boolean active;
		if (old == null) {
			GameCommentLike n = new GameCommentLike();
			n.setCommentId(commentId);
			n.setUserId(userId);
			n.setCreatedAt(LocalDateTime.now());
			gameCommentLikeMapper.insert(n);
			active = true;
		} else {
			gameCommentLikeMapper.deleteById(old.getId());
			active = false;
		}
		long total = gameCommentLikeMapper.selectCount(new QueryWrapper<GameCommentLike>().eq("comment_id", commentId));
		GameComment update = new GameComment();
		update.setId(commentId);
		update.setLikeCount(total);
		update.setUpdatedAt(LocalDateTime.now());
		gameCommentMapper.updateById(update);
		return new ToggleStateDTO(active, total);
	}

	public void deleteCommentByOwner(Long gameId, Long commentId, Long userId) {
		GameComment comment = gameCommentMapper.selectById(commentId);
		if (comment == null || !Objects.equals(comment.getGameId(), gameId) || !Objects.equals(comment.getStatus(), 1)) {
			throw new IllegalArgumentException("comment not found");
		}
		if (!Objects.equals(comment.getUserId(), userId)) {
			throw new IllegalArgumentException("no permission");
		}

		List<Long> deleteIds = new ArrayList<>();
		deleteIds.add(commentId);
		// Current UI uses two-level comments. Deleting a root comment will delete its direct replies.
		if (comment.getParentId() == null || comment.getParentId() == 0) {
			List<GameComment> children = gameCommentMapper.selectList(
				new QueryWrapper<GameComment>().eq("parent_id", commentId).eq("status", 1)
			);
			deleteIds.addAll(children.stream().map(GameComment::getId).collect(Collectors.toList()));
		}

		for (Long id : deleteIds) {
			GameComment update = new GameComment();
			update.setId(id);
			update.setStatus(0);
			update.setUpdatedAt(LocalDateTime.now());
			gameCommentMapper.updateById(update);
			gameCommentLikeMapper.delete(new QueryWrapper<GameCommentLike>().eq("comment_id", id));
		}
	}

	public List<GameDetailDTO> listFavorites(Long userId, int limit) {
		List<GameFavorite> favorites = gameFavoriteMapper.selectList(
			new QueryWrapper<GameFavorite>().eq("user_id", userId).orderByDesc("id")
		);
		if (favorites.isEmpty()) return Collections.emptyList();
		List<Long> ids = favorites.stream().map(GameFavorite::getGameId).distinct().collect(Collectors.toList());
		List<Game> games = gameMapper.selectBatchIds(ids);
		Map<Long, Game> map = games.stream().collect(Collectors.toMap(Game::getId, Function.identity(), (a, b) -> a));
		return ids.stream()
			.map(map::get)
			.filter(Objects::nonNull)
			.limit(limit)
			.map(g -> toGameDetailDTO(g, userId))
			.collect(Collectors.toList());
	}

	private GameDetailDTO toGameDetailDTO(Game g, Long currentUserId) {
		GameDetailDTO dto = new GameDetailDTO();
		dto.setId(g.getId());
		dto.setGameName(g.getGameName());
		dto.setCoverUrl(g.getCoverUrl());
		dto.setGameDescription(g.getGameDescription());
		dto.setWebUrl(g.getWebUrl());
		dto.setReleasedAt(g.getReleasedAt());
		dto.setIsHot(g.getIsHot());
		dto.setHotRank(g.getHotRank());
		dto.setIsNew(g.getIsNew());
		dto.setNewRank(g.getNewRank());

		List<Long> tagIds = gameTagMapper.findTagIdsByGameId(g.getId());
		if (!tagIds.isEmpty()) {
			List<Tag> tags = tagMapper.selectBatchIds(tagIds);
			Map<Long, Tag> map = tags.stream().collect(Collectors.toMap(Tag::getId, Function.identity(), (a, b) -> a));
			List<TagDTO> tagDTOs = tagIds.stream()
				.map(map::get)
				.filter(Objects::nonNull)
				.map(t -> new TagDTO(t.getId(), t.getTagName()))
				.collect(Collectors.toList());
			dto.setTags(tagDTOs);
		} else {
			dto.setTags(Collections.emptyList());
		}

		List<GameDetailImage> detailImages = gameDetailImageMapper.selectList(
			new QueryWrapper<GameDetailImage>()
				.eq("game_id", g.getId())
				.eq("status", 1)
				.orderByAsc("sort_order")
				.orderByAsc("id")
		);
		if (detailImages.isEmpty()) {
			dto.setDetailImages(g.getCoverUrl() == null ? Collections.emptyList() : List.of(g.getCoverUrl()));
		} else {
			dto.setDetailImages(detailImages.stream().map(GameDetailImage::getImageUrl).collect(Collectors.toList()));
		}

		long likeCount = gameLikeMapper.selectCount(new QueryWrapper<GameLike>().eq("game_id", g.getId()));
		long favoriteCount = gameFavoriteMapper.selectCount(new QueryWrapper<GameFavorite>().eq("game_id", g.getId()));
		long commentCount = gameCommentMapper.selectCount(new QueryWrapper<GameComment>().eq("game_id", g.getId()).eq("status", 1));
		Double avgRating = calcAvgRating(g.getId());
		dto.setLikeCount(likeCount);
		dto.setFavoriteCount(favoriteCount);
		dto.setCommentCount(commentCount);
		dto.setAvgRating(avgRating);

		boolean liked = false;
		boolean favorited = false;
		Integer myRating = null;
		if (currentUserId != null) {
			liked = gameLikeMapper.selectCount(new QueryWrapper<GameLike>().eq("game_id", g.getId()).eq("user_id", currentUserId)) > 0;
			favorited = gameFavoriteMapper.selectCount(new QueryWrapper<GameFavorite>().eq("game_id", g.getId()).eq("user_id", currentUserId)) > 0;
			GameRating mr = gameRatingMapper.selectOne(
				new QueryWrapper<GameRating>().eq("game_id", g.getId()).eq("user_id", currentUserId).last("limit 1")
			);
			myRating = mr == null ? null : mr.getScore();
		}
		dto.setLiked(liked);
		dto.setFavorited(favorited);
		dto.setMyRating(myRating);

		return dto;
	}

	private Double calcAvgRating(Long gameId) {
		List<GameRating> ratings = gameRatingMapper.selectList(new QueryWrapper<GameRating>().eq("game_id", gameId));
		if (ratings.isEmpty()) return 0d;
		double avg = ratings.stream().map(GameRating::getScore).filter(Objects::nonNull).mapToInt(Integer::intValue).average().orElse(0d);
		return BigDecimal.valueOf(avg).setScale(1, RoundingMode.HALF_UP).doubleValue();
	}
}


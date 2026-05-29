package com.example.push.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.example.push.dto.TagDTO;
import com.example.push.dto.GameDetailDTO;
import com.example.push.dto.UserProfileDTO;
import com.example.push.dto.UpdateTagsRequest;
import com.example.push.entity.Tag;
import com.example.push.entity.User;
import com.example.push.entity.UserTag;
import com.example.push.mapper.TagMapper;
import com.example.push.mapper.UserMapper;
import com.example.push.mapper.UserTagMapper;
import com.example.push.security.UserPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class UserService {

	private final UserMapper userMapper;
	private final TagMapper tagMapper;
	private final UserTagMapper userTagMapper;
	private final PasswordEncoder passwordEncoder;
	private final GameService gameService;

	public UserService(UserMapper userMapper, TagMapper tagMapper, UserTagMapper userTagMapper, PasswordEncoder passwordEncoder, GameService gameService) {
		this.userMapper = userMapper;
		this.tagMapper = tagMapper;
		this.userTagMapper = userTagMapper;
		this.passwordEncoder = passwordEncoder;
		this.gameService = gameService;
	}

	public UserProfileDTO getProfile(UserPrincipal principal) {
		User user = userMapper.selectById(principal.getUserId());
		if (user == null) {
			return null;
		}

		List<Long> tagIds = userTagMapper.findTagIdsByUserId(user.getId());
		if (tagIds == null || tagIds.isEmpty()) {
			UserProfileDTO dto = new UserProfileDTO();
			dto.setId(user.getId());
			dto.setUsername(user.getUsername());
			dto.setNickname(user.getNickname());
			dto.setAvatarPath(user.getAvatarPath());
			dto.setRole(user.getRole());
			dto.setTags(Collections.emptyList());
			return dto;
		}

		List<Tag> tags = tagMapper.selectBatchIds(tagIds);
		Map<Long, Tag> tagMap = tags.stream().collect(Collectors.toMap(Tag::getId, t -> t, (a, b) -> a));

		List<TagDTO> tagDTOs = tagIds.stream()
			.map(tagMap::get)
			.filter(t -> t != null)
			.map(t -> new TagDTO(t.getId(), t.getTagName()))
			.collect(Collectors.toList());

		UserProfileDTO dto = new UserProfileDTO();
		dto.setId(user.getId());
		dto.setUsername(user.getUsername());
		dto.setNickname(user.getNickname());
		dto.setAvatarPath(user.getAvatarPath());
		dto.setRole(user.getRole());
		dto.setTags(tagDTOs);
		return dto;
	}

	public void updateNickname(UserPrincipal principal, String nickname) {
		if (principal == null || principal.getUserId() == null) return;
		userMapper.update(new com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<User>()
			.eq("id", principal.getUserId())
			.set("nickname", nickname));
	}

	public void updateTags(UserPrincipal principal, UpdateTagsRequest req) {
		if (req == null || req.getTagIds() == null || req.getTagIds().isEmpty() || req.getTagIds().size() > 6) {
			throw new IllegalArgumentException("tagIds must be 1~6");
		}

		// remove old tags
		userTagMapper.delete(new QueryWrapper<UserTag>().eq("user_id", principal.getUserId()));

		// insert new tags with order
		List<Long> tagIds = req.getTagIds();
		for (int i = 0; i < tagIds.size(); i++) {
			Long tagId = tagIds.get(i);
			if (tagId == null) continue;
			var ut = new UserTag();
			ut.setUserId(principal.getUserId());
			ut.setTagId(tagId);
			ut.setSelectedOrder(i + 1);
			userTagMapper.insert(ut);
		}
	}

	public void changePassword(UserPrincipal principal, String oldPassword, String newPassword) {
		User user = userMapper.selectById(principal.getUserId());
		if (user == null) return;
		if (!passwordEncoder.matches(oldPassword, user.getPasswordHash())) {
			throw new IllegalArgumentException("oldPassword incorrect");
		}
		user.setPasswordHash(passwordEncoder.encode(newPassword));
		userMapper.updateById(user);
	}

	/**
	 * 未登录找回密码：账号 + 昵称与库中一致时重置密码。
	 */
	public void resetPasswordByUsernameAndNickname(String username, String nickname, String newPassword) {
		if (username == null || username.isBlank()) {
			throw new IllegalArgumentException("请输入账号");
		}
		if (nickname == null || nickname.isBlank()) {
			throw new IllegalArgumentException("请输入昵称");
		}
		validatePlainPassword(newPassword);

		User user = userMapper.findByUsername(username.trim());
		if (user == null || user.getStatus() == null || user.getStatus() != 1) {
			throw new IllegalArgumentException("账号或昵称不匹配");
		}
		String expectedNick = user.getNickname() == null ? "" : user.getNickname().trim();
		if (!expectedNick.equals(nickname.trim())) {
			throw new IllegalArgumentException("账号或昵称不匹配");
		}

		user.setPasswordHash(passwordEncoder.encode(newPassword));
		user.setUpdatedAt(LocalDateTime.now());
		userMapper.updateById(user);
	}

	/** 与前端注册/登录一致：3～20 位，可打印 ASCII（不含空格） */
	private static void validatePlainPassword(String p) {
		if (p == null || p.length() < 3 || p.length() > 20) {
			throw new IllegalArgumentException("密码长度需为 3～20 位");
		}
		for (int i = 0; i < p.length(); i++) {
			char c = p.charAt(i);
			if (c < 0x21 || c > 0x7e) {
				throw new IllegalArgumentException("密码仅支持字母、数字及常见符号（不可含空格）");
			}
		}
	}

	public String updateAvatar(UserPrincipal principal, MultipartFile file) throws IOException {
		if (file == null || file.isEmpty()) {
			throw new IllegalArgumentException("avatar file is required");
		}

		String ext = "";
		String original = file.getOriginalFilename();
		if (original != null && original.contains(".")) {
			ext = original.substring(original.lastIndexOf('.'));
		}

		String fileName = UUID.randomUUID() + ext;
		Path uploadDir = Paths.get(System.getProperty("user.dir"), "uploads", "avatars");
		Files.createDirectories(uploadDir);

		Path dest = uploadDir.resolve(fileName);
		file.transferTo(dest);

		// store relative path
		String relativePath = "uploads/avatars/" + fileName;
		userMapper.update(new UpdateWrapper<User>()
			.eq("id", principal.getUserId())
			.set("avatar_path", relativePath));
		return relativePath;
	}

	public List<GameDetailDTO> listFavorites(UserPrincipal principal, int limit) {
		return gameService.listFavorites(principal.getUserId(), limit);
	}
}


package com.example.push.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.push.dto.TagDTO;
import com.example.push.entity.Tag;
import com.example.push.mapper.TagMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TagService {
	private final TagMapper tagMapper;

	public TagService(TagMapper tagMapper) {
		this.tagMapper = tagMapper;
	}

	public List<TagDTO> listAll() {
		List<Tag> tags = tagMapper.selectList(new QueryWrapper<Tag>().orderByAsc("sort_order"));
		return tags.stream().map(t -> new TagDTO(t.getId(), t.getTagName())).collect(Collectors.toList());
	}
}


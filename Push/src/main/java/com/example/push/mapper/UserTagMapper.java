package com.example.push.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.push.entity.UserTag;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface UserTagMapper extends BaseMapper<UserTag> {
	@Select("select tag_id from tb_user_tag where user_id = #{userId} order by selected_order asc")
	List<Long> findTagIdsByUserId(@Param("userId") Long userId);

}


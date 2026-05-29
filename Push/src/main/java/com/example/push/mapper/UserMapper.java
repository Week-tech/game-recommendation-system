package com.example.push.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.push.entity.User;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface UserMapper extends BaseMapper<User> {
	@Select("select * from tb_user where username = #{username} limit 1")
	User findByUsername(@Param("username") String username);
}


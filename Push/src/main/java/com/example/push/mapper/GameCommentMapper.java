package com.example.push.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.push.dto.GameCommentDTO;
import com.example.push.entity.GameComment;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface GameCommentMapper extends BaseMapper<GameComment> {
	@Select("""
		select c.id, c.game_id as gameId, c.user_id as userId, c.parent_id as parentId,
		       c.reply_to_user_id as replyToUserId, c.content, c.like_count as likeCount,
		       c.created_at as createdAt, u.username, u.nickname, u.avatar_path as avatarUrl,
		       ru.username as replyToUsername, ru.nickname as replyToNickname, ru.avatar_path as replyToAvatarUrl,
		       case when cl.id is null then false else true end as liked
		from tb_game_comment c
		left join tb_user u on u.id = c.user_id
		left join tb_user ru on ru.id = c.reply_to_user_id
		left join tb_game_comment_like cl on cl.comment_id = c.id and cl.user_id = #{userId}
		where c.game_id = #{gameId} and c.status = 1
		order by c.parent_id asc, c.id asc
		limit #{limit}
		""")
	List<GameCommentDTO> listByGameId(@Param("gameId") Long gameId, @Param("userId") Long userId, @Param("limit") int limit);

	@Select("select count(1) from tb_game_comment where game_id = #{gameId} and status = 1 and ifnull(parent_id, 0) = 0")
	long countRootByGame(@Param("gameId") Long gameId);

	@Select("select id from tb_game_comment where game_id = #{gameId} and status = 1 and ifnull(parent_id, 0) = 0 order by id desc limit #{offset}, #{size}")
	List<Long> selectRootIdsPage(@Param("gameId") Long gameId, @Param("offset") int offset, @Param("size") int size);

	@Select("""
		<script>
		select c.id, c.game_id as gameId, c.user_id as userId, c.parent_id as parentId,
		       c.reply_to_user_id as replyToUserId, c.content, c.like_count as likeCount,
		       c.created_at as createdAt, u.username, u.nickname, u.avatar_path as avatarUrl,
		       ru.username as replyToUsername, ru.nickname as replyToNickname, ru.avatar_path as replyToAvatarUrl,
		       case when cl.id is null then false else true end as liked
		from tb_game_comment c
		left join tb_user u on u.id = c.user_id
		left join tb_user ru on ru.id = c.reply_to_user_id
		left join tb_game_comment_like cl on cl.comment_id = c.id and cl.user_id = #{userId}
		where c.game_id = #{gameId} and c.status = 1
		<if test="rootIds != null and rootIds.size() > 0">
		  and (
		  <foreach collection="rootIds" item="rid" separator=" OR ">
		    (c.id = #{rid} OR ifnull(c.parent_id, 0) = #{rid})
		  </foreach>
		  )
		</if>
		<if test="rootIds == null or rootIds.size() == 0">
		  and 1 = 0
		</if>
		order by coalesce(nullif(c.parent_id, 0), c.id) desc,
		         case when ifnull(c.parent_id, 0) = 0 then 0 else 1 end,
		         c.id asc
		</script>
		""")
	List<GameCommentDTO> listForRoots(@Param("gameId") Long gameId, @Param("userId") Long userId, @Param("rootIds") List<Long> rootIds);
}

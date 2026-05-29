package com.example.push.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.push.entity.GameTag;
import com.example.push.dto.GameMatchCountDTO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface GameTagMapper extends BaseMapper<GameTag> {

	@Select("select tag_id from tb_game_tag where game_id = #{gameId}")
	java.util.List<Long> findTagIdsByGameId(@Param("gameId") Long gameId);

	@Select({
		"<script>",
		"select game_id as gameId, count(*) as matchCount",
		"from tb_game_tag",
		"where tag_id in",
		"<foreach collection='tagIds' item='tid' open='(' separator=',' close=')'>#{tid}</foreach>",
		"group by game_id",
		"</script>"
	})
	java.util.List<GameMatchCountDTO> selectMatchCountByTagIds(@Param("tagIds") java.util.List<Long> tagIds);
}


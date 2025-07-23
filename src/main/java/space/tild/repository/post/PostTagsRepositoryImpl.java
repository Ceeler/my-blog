package space.tild.repository.post;

import lombok.RequiredArgsConstructor;
import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import space.tild.entity.Tag;

import java.util.Set;

@RequiredArgsConstructor
public class PostTagsRepositoryImpl implements PostTagsRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    @Override
    public void addPostTags(int postId, Set<Tag> tags) {
        if (tags.isEmpty()) return;

        StringBuilder sqlBuilder = new StringBuilder("INSERT INTO blog.post_tags (post_id, tag_id) VALUES ");
        MapSqlParameterSource params = new MapSqlParameterSource();
        params.addValue("postId", postId);
        int i = 0;
        for (Tag tag : tags) {
            sqlBuilder.append("(:postId, :tagId").append(i).append("),");
            params.addValue("tagId" + i, tag.getId());
            i++;
        }
        sqlBuilder.deleteCharAt(sqlBuilder.length() - 1);

        jdbcTemplate.update(sqlBuilder.toString(), params);
    }

    @Override
    public void clearPostTags(int postId) {
        String sql = "DELETE FROM blog.post_tags pt WHERE pt.post_id = :postId";
        MapSqlParameterSource params = new MapSqlParameterSource("postId", postId);
        jdbcTemplate.update(sql, params);
        return;
    }
}

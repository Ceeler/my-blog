package space.tild.entity.post;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;
import space.tild.entity.Tag;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

public class PostAndTagsResultSetExtractor implements ResultSetExtractor<List<Post>> {

    @Override
    public List<Post> extractData(ResultSet rs) throws SQLException, DataAccessException {
        Map<Integer, Post> postMap = new HashMap<>(30);

        while (rs.next()) {
            Integer postId = rs.getInt("post_id");

            int tagId = rs.getInt("tag_id");

            Post post;
            if (postMap.containsKey(postId)) {
                post = postMap.get(postId);
            } else {
                post = Post.builder()
                        .id(postId)
                        .title(rs.getString("title"))
                        .text(rs.getString("text"))
                        .likes(rs.getInt("likes"))
                        .img(rs.getString("img_path"))
                        .tags(new LinkedHashSet<>())
                        .build();

                postMap.put(postId, post);
            }

            if (tagId != 0) {
                post.getTags().add(new Tag(tagId, rs.getString("tag")));
            }
        }

        return new ArrayList<>(postMap.values());
    }
}

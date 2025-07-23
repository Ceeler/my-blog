package space.tild.repository.post;

import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import space.tild.entity.post.Post;
import space.tild.entity.post.PostAndTagsResultSetExtractor;

import java.util.List;
import java.util.Optional;

public interface PostRepository extends CrudRepository<Post, Integer>, PostTagsRepository {

    @Query(value = """
            WITH post_limit AS (
            	SELECT *
            	FROM blog.post
            	LIMIT :limit OFFSET :offset)
            SELECT p.post_id,
            	SUBSTRING(p.text for 100) as text,
            	p.title,
            	p.img_path,
            	p.likes,
            	t.tag_id,
            	t.tag
            FROM post_limit p
            LEFT JOIN blog.post_tags pt ON p.post_id=pt.post_id
            LEFT JOIN blog.tag t ON t.tag_id=pt.tag_id
            ORDER BY p.post_id
            """,
            resultSetExtractorClass = PostAndTagsResultSetExtractor.class
    )
    List<Post> getPostsPreview(@Param("limit") int limit, @Param("offset") int offset);

    @Query("""
            SELECT COUNT(DISTINCT p.post_id)
            FROM blog.post p
            LEFT JOIN blog.post_tags pt ON p.post_id=pt.post_id
            LEFT JOIN blog.tag t ON t.tag_id=pt.tag_id
            WHERE (:search = '' OR
                   LOWER(:search) LIKE LOWER(t.tag));
            """)
    Integer getTotalPostsSizeByTagSearch(@Param("search") String search);

    @Query(value = """
            WITH post_search AS (
                SELECT DISTINCT pti.post_id
                FROM blog.post_tags pti
                LEFT JOIN blog.tag ti ON pti.tag_id = ti.tag_id
                WHERE LOWER(ti.tag) LIKE LOWER(:search) || '%'
                ORDER BY pti.post_id
                LIMIT :limit OFFSET :offset
            )
            SELECT p.post_id,
            	p.title,
            	SUBSTRING(p.text for 100) as text,
            	p.img_path,
            	p.likes,
            	t.tag_id,
            	t.tag
            FROM post_search ps
            LEFT JOIN blog.post p ON ps.post_id=p.post_id
            LEFT JOIN blog.post_tags pt ON ps.post_id=pt.post_id
            LEFT JOIN blog.tag t ON pt.tag_id=t.tag_id
            """,
            resultSetExtractorClass = PostAndTagsResultSetExtractor.class)
    List<Post> getPostsPreviewAndSearch(@Param("limit") int limit, @Param("offset") int offset, @Param("search") String search);

    @Query("UPDATE blog.post SET likes=:likes WHERE post_id=:postId")
    @Modifying
    void updatePostLikes(@Param("postId") int postId,@Param("likes") int likes);

    @Query(value = """
            SELECT p.post_id,
            	p.title,
            	p.text,
            	p.img_path,
            	p.likes,
            	t.tag_id,
            	t.tag
            FROM blog.post p
            LEFT JOIN blog.post_tags pt ON p.post_id=pt.post_id
            LEFT JOIN blog.tag t ON t.tag_id=pt.tag_id
            WHERE p.post_id = :postId
            """,
            resultSetExtractorClass = PostAndTagsResultSetExtractor.class
    )
    List<Post> getPostWithTag(@Param("postId") int postId);
}

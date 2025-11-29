package space.tild.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jdbc.test.autoconfigure.DataJdbcTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import space.tild.entity.Tag;
import space.tild.repository.post.PostRepository;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@DataJdbcTest
@AutoConfigureTestDatabase(replace= AutoConfigureTestDatabase.Replace.NONE)
public class PostRepositoryTest {

    @Autowired
    private PostRepository postRepository;

    @Test
    void get2PostPreview_shouldReturnAllPostsWithTagAnd100Text() {
        var posts = postRepository.getPostsPreview(2,0);
        assertEquals(2, posts.size());

        var post = posts.getFirst();
        assertTrue(post.getText().length() <= 100);
        assertEquals(2, post.getTags().size());
    }

    @Test
    void countPostsContainsTagsStartedWithYa_thenReturn1() {
        var postsCount = postRepository.getTotalPostsSizeByTagSearch("Ya");
        assertEquals(1, postsCount);
    }

    @Test
    void getPostsContainsTagsStartedWithYa_thenReturn1() {
        var posts = postRepository.getPostsPreviewAndSearch(2, 0, "Ya");
        assertEquals(1, posts.size());

        var post = posts.getFirst();
        assertTrue(post.getText().length() <= 100);
        assertEquals(2, post.getTags().size());
        assertTrue(post.getTags().stream().anyMatch(t -> t.getTag().startsWith("Ya")));
    }

    @Test
    void increasePostLikes_thenLikesCountIncrease() {
        var post = postRepository.findById(1).get();
        final int postLikes = post.getLikes();

        postRepository.updatePostLikes(post.getId(), postLikes + 1);

        post = postRepository.findById(1).get();

        assertEquals(1, (post.getLikes() - postLikes));
    }

    @Test
    void getPostWithTagSet() {
        var post = postRepository.getPostWithTag(1);

        assertNotNull(post.getFirst().getTags());
        assertFalse(post.getFirst().getTags().isEmpty());
    }

    @Test
    void clearPostTags() {
        final var post = postRepository.getPostWithTag(1).getFirst();

        postRepository.clearPostTags(post.getId());

        final var newPost = postRepository.getPostWithTag(1).getFirst();

        assertFalse(post.getTags().isEmpty());
        assertTrue(newPost.getTags().isEmpty());
    }

    @Test
    void addPostTag() {
        final var post = postRepository.getPostWithTag(1).getFirst();

        postRepository.addPostTags(post.getId(), Set.of(new Tag(3, null)));

        final var newPost = postRepository.getPostWithTag(1).getFirst();

        assertEquals(2, post.getTags().size());
        assertEquals(3, newPost.getTags().size());
    }

}

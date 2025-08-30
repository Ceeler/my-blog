package service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import space.tild.entity.Tag;
import space.tild.entity.post.Post;
import space.tild.exception.NotFoundException;
import space.tild.repository.CommentRepository;
import space.tild.repository.TagRepository;
import space.tild.repository.post.PostRepository;
import space.tild.service.PostService;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = ServiceConfig.class)
public class PostServiceTest {

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private TagRepository tagRepository;

    @Autowired
    private PostService postService;

    private Post post;

    @BeforeEach
    void setUp() {
        Mockito.reset(postRepository, commentRepository, tagRepository);
        post = new Post(1, "New test","/images/uuid.png", "I don't want to do it",
                0, Set.of(new Tag(1, "New")));
    }

    void getPostPreviewWithWrongPostParams_thenThrowWrongParams() {
        var e = assertThrows(
                NotFoundException.class,
                () -> postService.getPostsPreview(0, 0,null)
        );
        assertEquals("Page size and page number can't be less then 1", e.getMessage());
    }

    @Test
    void getPostWithNextPageAndNoSearch() {
        var post2 = new Post(2, "I'm old","/images/uuid.png", "I don't want to do it",
                0, Set.of(new Tag(2, "Old?")));
        when(postRepository.getPostsPreview(2, 0)).thenReturn(List.of(post, post2));
        when(postRepository.getTotalPostsSizeByTagSearch("")).thenReturn(4);

        var result = postService.getPostsPreview(2, 1, "");

        verify(postRepository, times(1)).getPostsPreview(anyInt(), anyInt());

        assertEquals(2, result.content().size(), "Два поста вернулись");
        assertEquals(2, result.pageSize(), "Страница на 2 поста");
        assertEquals(1, result.pageNumber(), "Первая страница");
        assertTrue(result.hasNext(), "Есть следующая страница");
        assertFalse(result.hasPrevious(), "Нет предыдущей, т.к это первая");
    }

    @Test
    void getPostWithOutNextPageAndWithSearch() {
        var post2 = new Post(2, "I'm old","/images/uuid.png", "I don't want to do it",
                0, Set.of(new Tag(2, "Old?")));
        when(postRepository.getPostsPreviewAndSearch(2, 0, "Old")).thenReturn(List.of(post, post2));
        when(postRepository.getTotalPostsSizeByTagSearch("Old")).thenReturn(2);

        var result = postService.getPostsPreview(2, 1, "Old");

        verify(postRepository, times(1)).getPostsPreviewAndSearch(anyInt(), anyInt(), anyString());

        assertEquals(2, result.content().size(), "Два поста вернулись");
        assertEquals(2, result.pageSize(), "Страница на 2 поста");
        assertEquals(1, result.pageNumber(), "Первая страница");
        assertFalse(result.hasNext(), "Есть следующая страница");
        assertFalse(result.hasPrevious(), "Нет предыдущей, т.к это первая");
    }

    @Test
    void getPostWithWrongId_throwNotFound() {

    }

    @Test
    void getPost_returnPostAndComments() {

    }

    @Test
    void deletePostWithWrongId_throwNotFound() {

    }

    @Test
    void deletePost() {

    }

    @Test
    void getPostToEditWithWrongId_throwNotFound() {

    }

    @Test
    void getPostToEdit_returnPostAndTags() {

    }


}

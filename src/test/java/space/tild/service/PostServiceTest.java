package space.tild.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import space.tild.entity.Comment;
import space.tild.entity.Tag;
import space.tild.entity.post.Post;
import space.tild.exception.NotFoundException;
import space.tild.exception.WrongParamsException;
import space.tild.repository.CommentRepository;
import space.tild.repository.TagRepository;
import space.tild.repository.post.PostRepository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
public class PostServiceTest {

    @MockitoBean
    private PostRepository postRepository;

    @MockitoBean
    private CommentRepository commentRepository;

    @MockitoBean
    private TagRepository tagRepository;

    @Autowired
    private PostService postService;

    private Post post;

    @BeforeEach
    void setUp() {
        post = new Post(1, "New test","/images/uuid.png", "I don't want to do it",
                0, Set.of(new Tag(1, "New")));
    }

    @Test
    void getPostPreviewWithWrongPostParams_thenThrowWrongParams() {
        var e = assertThrows(
                WrongParamsException.class,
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
        when(postRepository.findById(anyInt())).thenReturn(Optional.empty());

        var e = assertThrows(
                NotFoundException.class,
                () -> postService.getPost(-1)
        );

        assertEquals("Post with id -1 not found", e.getMessage());
    }

    @Test
    void getPost_returnPostAndComments() {
        when(postRepository.findById(anyInt())).thenReturn(Optional.of(post));
        when(commentRepository.findAllByPostId(anyInt())).thenReturn(List.of(new Comment(1, 1, "New comment")));

        var result = postService.getPost(1);

        assertEquals(1, result.getId(), "Нужный пост вернулся");
        assertEquals(1, result.getTags().size(), "Есть тег");
        assertEquals(1, result.getComments().size(), "Есть коммент");
    }

}

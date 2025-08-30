package service;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import space.tild.entity.Comment;
import space.tild.exception.NotFoundException;
import space.tild.exception.WrongParamsException;
import space.tild.repository.CommentRepository;
import space.tild.repository.post.PostRepository;
import space.tild.service.CommentService;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = ServiceConfig.class)
public class CommentServiceTest {

    @Autowired
    CommentRepository commentRepository;

    @Autowired
    PostRepository postRepository;

    @Autowired
    CommentService commentService;

    @BeforeEach
    void setUp() {
        Mockito.reset(commentRepository, postRepository);
    }

    @Test
    void addCommentWithWrongPostId_thenThrowNotFoundException() {
        when(postRepository.existsById(anyInt())).thenReturn(false);

        var e = assertThrows(
                NotFoundException.class,
                () -> commentService.addComment(0, "Nice!")
        );
        assertEquals("Post with id 0 not found", e.getMessage());
    }

    @Test
    void testAddCommentWithBlankText_thenThrowWrongParamsException() {
        var e = assertThrows(
                WrongParamsException.class,
                () -> commentService.addComment(0, "   ")
        );

        assertEquals("Comment text cannot be blank", e.getMessage());
    }

    @Test
    void testAddComment_success() {
        when(postRepository.existsById(0)).thenReturn(true);

        commentService.addComment(0, "Nice!");

        verify(commentRepository, times(1)).save(any(Comment.class));
    }

    @Test
    void testUpdateCommentWithWrongPostId_thenThrowIllegalStateException() {
        var comment = Comment.builder()
                .id(0)
                .postId(0)
                .text("Bad(")
                .build();

        when(commentRepository.findById(0)).thenReturn(Optional.of(comment));

        var e = assertThrows(
                IllegalStateException.class,
                () -> commentService.updateComment(1, 0, "Cool!")
        );

        assertEquals("This comment not belong to this post", e.getMessage());
    }

    @Test
    void testUpdateComment_success() {
        var comment = Comment.builder()
                .id(0)
                .postId(0)
                .text("Cool!")
                .build();

        when(commentRepository.findById(0)).thenReturn(Optional.of(comment));

        commentService.updateComment(0, 0, "Bad!");

        verify(commentRepository, times(1)).save(any(Comment.class));
    }

    @Test
    void testDeleteCommentWithWrongPostId_thenThrowIllegalStateException() {
        var comment = Comment.builder()
                .id(0)
                .postId(0)
                .text("Bad(")
                .build();

        when(commentRepository.findById(0)).thenReturn(Optional.of(comment));

        var e = assertThrows(
                IllegalStateException.class,
                () -> commentService.deleteComment(1, 0)
        );

        assertEquals("This comment not belong to this post", e.getMessage());
    }

    @Test
    void testDeleteComment_success() {
        var comment = Comment.builder()
                .id(0)
                .postId(0)
                .text("Cool!")
                .build();

        when(commentRepository.findById(0)).thenReturn(Optional.of(comment));

        commentService.deleteComment(0, 0);

        verify(commentRepository, times(1)).delete(any(Comment.class));
    }
}

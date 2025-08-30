package service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import space.tild.entity.post.Post;
import space.tild.exception.NotFoundException;
import space.tild.repository.post.PostRepository;
import space.tild.service.FileService;
import space.tild.storage.FileStorage;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = ServiceConfig.class)
public class FileServiceTest {

    @Autowired
    private FileStorage fileStorage;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private FileService fileService;

    @BeforeEach
    void setUp() {
        Mockito.reset(fileStorage, postRepository);
    }

    @Test
    void getPostImageWithWrongPost_thenThrowNotFound() {
        when(postRepository.findById(anyInt())).thenReturn(Optional.empty());

        var e = assertThrows(
                NotFoundException.class,
                () -> fileService.getPostImage(1)
        );

        assertEquals("Post not found: 1", e.getMessage());
    }

    @Test
    void getPostImageWithNoImage_thenThrowNotFound() {
        var post = new Post(1, "test", null, "Some text", 0, Collections.emptySet());

        when(postRepository.findById(anyInt())).thenReturn(Optional.of(post));

        var e = assertThrows(
                NotFoundException.class,
                () -> fileService.getPostImage(1)
        );

        assertEquals("Post image not found: 1", e.getMessage());
    }

    @Test
    void getPostImage_thenReturnImageDto() {
        var post = new Post(1, "test", "/images/test.png", "Some text", 0, Collections.emptySet());

        when(postRepository.findById(anyInt())).thenReturn(Optional.of(post));
        when(fileStorage.getFile(anyString())).thenReturn("image".getBytes());

        var imageDto = fileService.getPostImage(1);

        assertEquals("test.png", imageDto.filename());
        assertArrayEquals("image".getBytes(), imageDto.image());
    }
}

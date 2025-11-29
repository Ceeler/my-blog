package space.tild.service;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import space.tild.repository.CommentRepository;
import space.tild.repository.TagRepository;
import space.tild.repository.post.PostRepository;
import space.tild.storage.FileStorage;

@SpringBootTest
public class ServiceBaseTest {

    @MockitoBean
    protected FileStorage fileStorage;

    @MockitoBean
    protected PostRepository postRepository;

    @MockitoBean
    protected CommentRepository commentRepository;

    @MockitoBean
    protected TagRepository tagRepository;

}

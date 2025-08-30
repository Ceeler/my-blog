package service;

import org.mockito.Mockito;
import org.springframework.context.annotation.*;
import space.tild.repository.CommentRepository;
import space.tild.repository.TagRepository;
import space.tild.repository.post.PostRepository;
import space.tild.storage.FileStorage;

@Configuration
@ComponentScan("space.tild.service")
public class ServiceConfig {

    @Bean
    @Primary
    public CommentRepository commentRepository() {
        return Mockito.mock(CommentRepository.class);
    }

    @Bean
    @Primary
    public PostRepository postRepository() {
        return Mockito.mock(PostRepository.class);
    }

    @Bean
    @Primary
    public FileStorage fileStorage() {
        return Mockito.mock(FileStorage.class);
    }

    @Bean
    @Primary
    public TagRepository tagRepository() {
        return Mockito.mock(TagRepository.class);
    }

}

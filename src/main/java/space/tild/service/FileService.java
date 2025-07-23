package space.tild.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import space.tild.dto.ImageDto;
import space.tild.exception.NotFoundException;
import space.tild.repository.post.PostRepository;
import space.tild.storage.FileStorage;

import java.nio.file.Paths;

@Service
@RequiredArgsConstructor
public class FileService {

    private final FileStorage fileStorage;

    private final PostRepository postRepository;

    public ImageDto getPostImage(int postId) {
        var post = postRepository.findById(postId).orElseThrow(
                () -> new NotFoundException("Post not found: " + postId)
        );

        if (post.getImg() == null) {
            throw new NotFoundException("Post image not found: " + postId);
        }

        var image = fileStorage.getFile(post.getImg());
        return new ImageDto(image, Paths.get(post.getImg()).getFileName().toString());
    }

}

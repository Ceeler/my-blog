package space.tild.service;

import lombok.RequiredArgsConstructor;
import org.apache.commons.io.FilenameUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import space.tild.dto.PageDto;
import space.tild.dto.post.PostDto;
import space.tild.dto.post.PostEditDto;
import space.tild.dto.post.PostPreviewDto;
import space.tild.entity.Tag;
import space.tild.entity.post.Post;
import space.tild.exception.NotFoundException;
import space.tild.exception.WrongParamsException;
import space.tild.mapper.PostMapper;
import space.tild.repository.CommentRepository;
import space.tild.repository.post.PostRepository;
import space.tild.repository.TagRepository;
import space.tild.storage.FileStorage;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;

    private final CommentRepository commentRepository;

    private final TagRepository tagRepository;

    private final FileStorage fileStorage;

    public PageDto<PostPreviewDto> getPostsPreview(int pageSize, int pageNumber, String search) {

        if (pageSize < 1 || pageNumber < 1) {
            throw new WrongParamsException("Page size and page number can't be less then 1");
        }

        int offset = pageSize * (pageNumber - 1);

        List<Post> posts;
        if (search.isBlank()) {
            posts = postRepository.getPostsPreview(pageSize, offset);
        } else {
            posts = postRepository.getPostsPreviewAndSearch(pageSize, offset, search);
        }

         var previewList = posts.stream()
                .map(PostMapper::toPostPreviewDto)
                .toList();

        Integer totalPosts = postRepository.getTotalPostsSizeByTagSearch(search);

        boolean hasNextPage = (totalPosts - (offset + pageSize)) > 0;

        return new PageDto<>(previewList, pageSize, pageNumber, hasNextPage, pageNumber > 1);
    }

    public PostDto getPost(int postId) {
        Post post = getNotNullPost(postId);
        var comments = commentRepository.findAllByPostId(postId);
        return PostMapper.toPostDto(post, comments);
    }

    public void deletePost(int postId) {
        if (postRepository.existsById(postId)) {
            postRepository.deleteById(postId);
        } else {
            throw new NotFoundException("Post with id " + postId + " not found");
        }
    }

    public PostEditDto getPostToEdit(int postId) {
        // Возврашаю список, что-бы использовать маппер
        List<Post> post = postRepository.getPostWithTag(postId);
        if (post.isEmpty()) {
            throw new NotFoundException("Post with id " + postId + " not found");
        }
        return PostMapper.toPostEditDto(post.getFirst());
    }

    public int addPost(String title, String text, MultipartFile image, String tagsString) {
        String imageName = null;

        if (!image.isEmpty()) {
            imageName = processImage(image);
        }

        var post = Post.builder()
                .title(title)
                .text(text)
                .img(imageName)
                .build();

        postRepository.save(post);

        addPostTags(post, tagsString);

        return post.getId();
    }

    public void updatePost(int postId, String title, String text, MultipartFile image, String tagsString) {
        var posts = postRepository.getPostWithTag(postId);
        if (posts.isEmpty()) {
            throw new NotFoundException("Post with id " + postId + " was deleted");
        }
        Post post = posts.getFirst();

        post.setTitle(title);
        post.setText(text);

        if (!image.isEmpty()) {
            post.setImg(processImage(image));
        }

        var tags = parseTags(tagsString);
        boolean isTagsUpdated = false;
        for (Tag tag : post.getTags()) {
            if (!tags.contains(tag.getTag())) {
                isTagsUpdated = true;
                break;
            }
        }
        isTagsUpdated = isTagsUpdated || (tags.size() != post.getTags().size());
        if (isTagsUpdated) {
            postRepository.clearPostTags(post.getId());
            addPostTags(post, tagsString);
        }
        postRepository.save(post);
    }

    public void changeLike(int postId, boolean isAddLike) {
        Post post = getNotNullPost(postId);
        postRepository.updatePostLikes(postId, isAddLike ? post.getLikes() + 1 : post.getLikes() - 1);
    }

    private void addPostTags(Post post, String tagsString) {
        Set<String> tagSet = parseTags(tagsString);

        var allTags = tagRepository
                .findByTagIn(tagSet)
                .peek(t -> tagSet.remove(t.getTag()))
                .collect(Collectors.toSet());

        tagRepository.saveAll(tagSet.stream()
                .map(t -> new Tag(null, t))
                .toList()).iterator()
                .forEachRemaining(allTags::add);

        postRepository.addPostTags(post.getId(), allTags);
    }

    private String processImage(MultipartFile image) {
        try {
            String imageExtension = FilenameUtils.getExtension(image.getOriginalFilename());
            String imageName = UUID.randomUUID() + "." + imageExtension;
            fileStorage.storeFile(imageName, image.getBytes());
            return imageName;
        } catch (IOException e) {
            throw new WrongParamsException("Image cannot be stored");
        } catch (NullPointerException e) {
            throw new WrongParamsException("Image name is not available");
        }
    }

    private Set<String> parseTags(String tagsString) {
        return Arrays.stream(tagsString.split(" "))
                .map(String::trim)
                .filter(t -> !t.isBlank())
                .collect(Collectors.toSet());
    }

    private Post getNotNullPost(int postId) {
        return postRepository.findById(postId).orElseThrow(
                () -> new NotFoundException("Post with id " + postId + " not found"));
    }

}

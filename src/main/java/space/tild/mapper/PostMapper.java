package space.tild.mapper;

import space.tild.dto.post.PostDto;
import space.tild.dto.post.PostEditDto;
import space.tild.dto.post.PostPreviewDto;
import space.tild.entity.Comment;
import space.tild.entity.Tag;
import space.tild.entity.post.Post;

import java.util.List;
import java.util.Set;

public class PostMapper {

    public static PostPreviewDto toPostPreviewDto(Post post) {
        return PostPreviewDto.builder()
                .id(post.getId())
                .title(post.getTitle())
                .textPreview(post.getText())
                .tags(getTagString(post.getTags()))
                .likesCount(post.getLikes())
                .build();
    }

    public static PostDto toPostDto(Post post, List<Comment> comments) {
        return PostDto.builder()
                .id(post.getId())
                .title(post.getTitle())
                .textParts(List.of(post.getText().split("\\r?\\n\\s*\\r?\\n")))
                .likesCount(post.getLikes())
                .tags(getTagString(post.getTags()))
                .comments(comments.stream()
                        .map(CommentMapper::getCommentDto)
                        .toList())
                .build();
    }

    public static PostEditDto toPostEditDto(Post post) {
        return PostEditDto.builder()
                .id(post.getId())
                .title(post.getTitle())
                .text(post.getText())
                .tags(getTagString(post.getTags()))
                .build();
    }

    private static List<String> getTagString(Set<Tag> tags) {
        return tags.stream()
                .map(Tag::getTag)
                .toList();
    }

}

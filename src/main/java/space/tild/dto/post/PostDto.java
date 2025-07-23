package space.tild.dto.post;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import space.tild.dto.CommentDto;

import java.util.Collections;
import java.util.List;

@Getter
@Builder
@AllArgsConstructor
public class PostDto {

    private int id;

    private String title;

    private List<String> textParts;

    private int likesCount;

    private List<String> tags;

    private List<CommentDto> comments;

    public String getTagsAsText() {
        StringBuilder sb = new StringBuilder();
        tags.forEach((tag) -> {sb.append(tag).append(" ");});
        return sb.toString();
    }

}

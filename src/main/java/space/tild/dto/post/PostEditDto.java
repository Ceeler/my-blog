package space.tild.dto.post;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
@AllArgsConstructor
public class PostEditDto {

    private int id;

    private String title;

    private String text;

    private List<String> tags;

    public String getTagsAsText() {
        StringBuilder sb = new StringBuilder();
        tags.forEach(tag -> sb.append(tag).append(" "));
        return sb.toString().trim();
    }

}

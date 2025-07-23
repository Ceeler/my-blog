package space.tild.dto.post;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
@AllArgsConstructor
public class PostPreviewDto {

    private int id;

    private String title;

    private String textPreview;

    private int likesCount;

    private int commentsCount;

    private List<String> tags;

}

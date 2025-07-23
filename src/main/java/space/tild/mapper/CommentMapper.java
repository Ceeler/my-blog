package space.tild.mapper;

import space.tild.dto.CommentDto;
import space.tild.entity.Comment;

public class CommentMapper {

    public static CommentDto getCommentDto(Comment comment) {
        return new CommentDto(comment.getId(), comment.getText());
    }

}

package space.tild.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import space.tild.entity.Comment;
import space.tild.exception.NotFoundException;
import space.tild.repository.CommentRepository;

@Service
@AllArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;

    public void addComment(int postId, String text) {
        Comment comment = Comment.builder()
                .postId(postId)
                .text(text).build();
        commentRepository.save(comment);
    }

    public void updateComment(int postId, int commentId, String text) {
        Comment comment = getNotNullCommentWithPost(commentId, postId);
        comment.setText(text);
        commentRepository.save(comment);
    }

    public void deleteComment(int postId, int commentId) {
        var comment = getNotNullCommentWithPost(commentId, postId);

        commentRepository.delete(comment);
    }

    private Comment getNotNullCommentWithPost(int commentId,  int postId) {
        var comment =  commentRepository.findById(commentId).orElseThrow(
                () -> new NotFoundException("Comment with id " + commentId + " not found")
        );

        if (comment.getPostId() != postId) {
            throw new IllegalStateException("This comment not belong to this post");
        }

        return comment;
    }

}

package space.tild.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import space.tild.entity.Comment;
import space.tild.exception.NotFoundException;
import space.tild.exception.WrongParamsException;
import space.tild.repository.CommentRepository;
import space.tild.repository.post.PostRepository;

@Service
@AllArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;

    private final PostRepository postRepository;

    public void addComment(int postId, String text) {
        checkCommentText(text);

        if (!postRepository.existsById(postId)) {
            throw new NotFoundException("Post with id " + postId + " not found");
        }

        Comment comment = Comment.builder()
                .postId(postId)
                .text(text)
                .build();

        commentRepository.save(comment);
    }

    public void updateComment(int postId, int commentId, String text) {
        checkCommentText(text);

        Comment comment = getNotNullCommentWithPost(commentId, postId);
        comment.setText(text);
        commentRepository.save(comment);
    }

    public void deleteComment(int postId, int commentId) {
        var comment = getNotNullCommentWithPost(commentId, postId);

        commentRepository.delete(comment);
    }

    private void checkCommentText(String text) {
        if (text == null || text.isBlank()) {
            throw new WrongParamsException("Comment text cannot be blank");
        }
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

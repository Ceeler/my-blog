package space.tild.repository;

import org.springframework.data.repository.CrudRepository;
import space.tild.entity.Comment;

import java.util.List;

public interface CommentRepository extends CrudRepository<Comment, Integer> {

    List<Comment> findAllByPostId(int postId);

    boolean existsCommentByIdAndPostId(int id, int postId);

}

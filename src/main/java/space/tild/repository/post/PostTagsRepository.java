package space.tild.repository.post;

import space.tild.entity.Tag;

import java.util.Set;

public interface PostTagsRepository {

    void addPostTags(int postId, Set<Tag> tags);

    void clearPostTags(int postId);

}

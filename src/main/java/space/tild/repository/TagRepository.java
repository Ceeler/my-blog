package space.tild.repository;

import org.springframework.data.repository.CrudRepository;
import space.tild.entity.Tag;

import java.util.Collection;
import java.util.stream.Stream;

public interface TagRepository extends CrudRepository<Tag, Integer> {

    Stream<Tag> findByTagIn(Collection<String> tags);

}

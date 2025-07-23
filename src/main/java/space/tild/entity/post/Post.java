package space.tild.entity.post;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;
import space.tild.entity.Tag;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Table(schema = "blog", name = "post")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Post {

    @Id
    @Column("post_id")
    private Integer id;

    private String title;

    @Column("img_path")
    private String img;

    private String text;

    private int likes;

    @Transient
    private Set<Tag> tags = new HashSet<>();

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Post post = (Post) o;
        return Objects.equals(id, post.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}

package space.tild.dto;

import java.util.Collection;

public record PageDto<T>(Collection<T> content,
                         int pageSize,
                         int pageNumber,
                         boolean hasNext,
                         boolean hasPrevious
) {}

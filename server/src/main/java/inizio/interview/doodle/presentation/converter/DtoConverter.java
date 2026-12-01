package inizio.interview.doodle.presentation.converter;

import jakarta.persistence.EntityNotFoundException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

// Abstract converter class for converting between DTOs and entities
public abstract class DtoConverter<Dto, Entity> {
    abstract public Dto toDto(Entity entity);
    abstract public Entity toEntity(Dto dto) throws EntityNotFoundException;

    // Helper method to retrieve a list of entities based on their IDs, using a provided function to fetch each entity.
    protected <T> List<T> getEntities(List<Long> ids, Function<Long, Optional<T>> getEntity) throws EntityNotFoundException {
        if (ids == null)
            return new ArrayList<>();

        // Fail fast on the first missing relation id
        return ids.stream()
                .map(id -> getEntity.apply(id)
                        .orElseThrow(() -> new EntityNotFoundException("Entity in relation not found")))
                .toList();
    }
}

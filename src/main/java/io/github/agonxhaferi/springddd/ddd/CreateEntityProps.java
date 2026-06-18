package io.github.agonxhaferi.springddd.ddd;

import java.time.Instant;

/**
 * Arguments for constructing an {@link Entity}.
 *
 * <p>Port of the {@code CreateEntityProps<T>} interface. {@code createdAt} and
 * {@code updatedAt} are optional ({@code null} ⇒ "now").</p>
 *
 * @param id        the entity id (see {@code AggregateID} ≈ {@code String})
 * @param props     the domain props
 * @param createdAt creation timestamp, or {@code null} to default to now
 * @param updatedAt update timestamp, or {@code null} to default to now
 * @param <T>       the props type
 */
public record CreateEntityProps<T>(
        String id,
        T props,
        Instant createdAt,
        Instant updatedAt
) {
    /** Convenience for the common case where timestamps default to now. */
    public static <T> CreateEntityProps<T> of(String id, T props) {
        return new CreateEntityProps<>(id, props, null, null);
    }
}

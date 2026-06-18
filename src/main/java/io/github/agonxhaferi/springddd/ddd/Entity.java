package io.github.agonxhaferi.springddd.ddd;

import io.github.agonxhaferi.springddd.exceptions.ArgumentNotProvidedException;
import io.github.agonxhaferi.springddd.exceptions.ArgumentOutOfRangeException;

import java.lang.reflect.Modifier;
import java.time.Instant;

/**
 * Base class for entities.
 *
 * <p>Port of {@code entity.base.ts}. An entity is defined by its identity:
 * {@link #equals(Object)} compares ids, not attributes.</p>
 *
 * <p><b>{@code AggregateID}:</b> the original aliased {@code AggregateID = string}
 * and declared the id abstractly so entities could pick an id type. This port
 * fixes the id to {@code String} (the codebase's only usage) and stores it here.</p>
 *
 * <p><b>{@code getProps()} divergence:</b> TypeScript's structural typing let
 * {@code getProps()} return {@code props & {id, createdAt, updatedAt}}. Java can't
 * merge arbitrary types, so {@link #getProps()} returns the domain props and the
 * base fields are exposed via {@link #getId()} / {@link #getCreatedAt()} /
 * {@link #getUpdatedAt()}.</p>
 *
 * <p><b>Construction caveat:</b> the constructor calls {@link #validate()} (as in
 * the original), so {@code validate()} must rely only on {@link #props} / base
 * fields — set before the call — not on subclass state.</p>
 *
 * @param <EntityProps> the domain props type (typically an immutable {@code record})
 */
public abstract class Entity<EntityProps> {

    private static final int MAX_PROPS = 50;

    protected final EntityProps props;
    private final String id;
    private final Instant createdAt;
    private Instant updatedAt;

    protected Entity(CreateEntityProps<EntityProps> create) {
        validateProps(create.props());
        Instant now = Instant.now();
        this.id = create.id();
        this.props = create.props();
        this.createdAt = create.createdAt() != null ? create.createdAt() : now;
        this.updatedAt = create.updatedAt() != null ? create.updatedAt() : now;
        validate();
    }

    public String getId() {
        return id;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    /** Allows subclasses (and aggregates) to bump the update timestamp. */
    protected void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public static boolean isEntity(Object entity) {
        return entity instanceof Entity;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Entity<?> other)) {
            return false;
        }
        return this.id != null && this.id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id == null ? 0 : id.hashCode();
    }

    /** Returns the domain props. Base fields are available via the getters. */
    public EntityProps getProps() {
        return props;
    }

    /**
     * Invariants that must always hold for this entity. Called before persisting
     * (and from the constructor). Throw a domain exception when violated.
     */
    public abstract void validate();

    private void validateProps(EntityProps props) {
        if (props == null) {
            throw new ArgumentNotProvidedException("Entity props should not be empty");
        }
        if (countProps(props) > MAX_PROPS) {
            throw new ArgumentOutOfRangeException(
                    "Entity props should not have more than " + MAX_PROPS + " properties");
        }
    }

    private static int countProps(Object props) {
        Class<?> type = props.getClass();
        if (type.isRecord()) {
            return type.getRecordComponents().length;
        }
        int count = 0;
        for (var field : type.getDeclaredFields()) {
            if (!Modifier.isStatic(field.getModifiers()) && !field.isSynthetic()) {
                count++;
            }
        }
        return count;
    }
}

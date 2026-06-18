package io.github.agonxhaferi.springddd.ddd;

/**
 * A domain primitive: an object that wraps a single value.
 *
 * <p>Port of the {@code DomainPrimitive<T>} interface. Used as the {@code props}
 * type of a {@link ValueObject} that represents a single scalar (a string, a
 * number, a boolean or a temporal value) rather than a composite.</p>
 *
 * @param value the wrapped value
 * @param <T>   the value type
 */
public record DomainPrimitive<T>(T value) {
}

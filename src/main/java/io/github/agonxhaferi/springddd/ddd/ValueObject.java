package io.github.agonxhaferi.springddd.ddd;

import io.github.agonxhaferi.springddd.exceptions.ArgumentNotProvidedException;

import java.util.Objects;

/**
 * Base class for value objects.
 *
 * <p>Port of {@code value-object.base.ts}. A value object is defined by its
 * attributes, not an identity.</p>
 *
 * <p><b>Note:</b> in Java a {@code record} already <i>is</i> a value object —
 * immutable, with structural {@code equals}/{@code hashCode} for free. This base
 * exists only to standardize the {@link #validate(Object)} invariant hook and the
 * empty-check across single-value and composite value objects. If you don't need
 * that hook, a plain {@code record} is the idiomatic choice. Equality here
 * delegates to {@code props.equals(...)}, so {@code props} should be a
 * {@code record} (such as {@link DomainPrimitive}) or otherwise override
 * {@code equals}.</p>
 *
 * @param <T> the props type ({@link DomainPrimitive} for single-value objects,
 *            or a composite record for multi-field objects)
 */
public abstract class ValueObject<T> {

    protected final T props;

    protected ValueObject(T props) {
        checkNotEmpty(props);
        validate(props);
        this.props = props;
    }

    /**
     * Enforce invariants for this value object. Called from the constructor;
     * throw a domain exception if {@code props} are invalid.
     */
    protected abstract void validate(T props);

    public static boolean isValueObject(Object obj) {
        return obj instanceof ValueObject;
    }

    /**
     * Unpacks this value object into its raw representation: the inner value for
     * a {@link DomainPrimitive}, or the composite props record otherwise.
     */
    public Object unpack() {
        if (props instanceof DomainPrimitive<?> primitive) {
            return primitive.value();
        }
        return props;
    }

    private void checkNotEmpty(T props) {
        if (props == null) {
            throw new ArgumentNotProvidedException("Property cannot be empty");
        }
        if (props instanceof DomainPrimitive<?> primitive) {
            Object value = primitive.value();
            boolean blank = value == null
                    || (value instanceof CharSequence cs && cs.toString().isBlank());
            if (blank) {
                throw new ArgumentNotProvidedException("Property cannot be empty");
            }
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        ValueObject<?> that = (ValueObject<?>) o;
        return Objects.equals(this.props, that.props);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), props);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" + props + ")";
    }
}

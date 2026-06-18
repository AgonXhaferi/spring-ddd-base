package io.github.agonxhaferi.springddd.ddd;

import io.github.agonxhaferi.springddd.exceptions.ArgumentNotProvidedException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Behavioural checks mirroring the semantics of the entity / value-object /
 * aggregate-root kernel.
 */
class EntityAndValueObjectTest {

    // --- Test fixtures -----------------------------------------------------

    static final class EmailVO extends ValueObject<DomainPrimitive<String>> {
        EmailVO(String value) {
            super(new DomainPrimitive<>(value));
        }

        @Override
        protected void validate(DomainPrimitive<String> props) {
            if (!props.value().contains("@")) {
                throw new IllegalArgumentException("invalid email");
            }
        }
    }

    record UserProps(String email, EmailVO emailVo) {
    }

    static final class UserCreated extends DomainEvent {
        UserCreated(String aggregateId) {
            super(aggregateId);
        }
    }

    static final class User extends AggregateRoot<UserProps> {
        User(String id, UserProps props) {
            super(CreateEntityProps.of(id, props));
        }

        void register() {
            registerEvent(new UserCreated(getId()));
        }

        @Override
        public void validate() {
            if (getProps().email() == null) {
                throw new ArgumentNotProvidedException("email required");
            }
        }
    }

    // --- Value objects -----------------------------------------------------

    @Test
    void valueObjectsAreStructurallyEqualAndUnpack() {
        EmailVO a = new EmailVO("a@b.com");
        EmailVO b = new EmailVO("a@b.com");
        assertThat(a).isEqualTo(b);
        assertThat(a.hashCode()).isEqualTo(b.hashCode());
        assertThat(a.unpack()).isEqualTo("a@b.com");
    }

    @Test
    void emptyValueObjectIsRejected() {
        assertThatThrownBy(() -> new EmailVO("  "))
                .isInstanceOf(ArgumentNotProvidedException.class);
    }

    // --- Entities ----------------------------------------------------------

    @Test
    void entitiesAreComparedById() {
        UserProps props = new UserProps("a@b.com", new EmailVO("a@b.com"));
        User u1 = new User("id-1", props);
        User u2 = new User("id-1", new UserProps("c@d.com", new EmailVO("c@d.com")));
        User u3 = new User("id-2", props);

        assertThat(u1).isEqualTo(u2);    // same id
        assertThat(u1).isNotEqualTo(u3); // different id
        assertThat(u1.getCreatedAt()).isNotNull();
    }

    @Test
    void emptyPropsAreRejected() {
        assertThatThrownBy(() -> new User("id", null))
                .isInstanceOf(ArgumentNotProvidedException.class);
    }

    // --- Aggregate root / domain events -----------------------------------

    @Test
    void aggregateRecordsAndClearsEvents() {
        User user = new User("id-1", new UserProps("a@b.com", new EmailVO("a@b.com")));
        user.register();

        assertThat(user.getDomainEvents()).hasSize(1);
        DomainEvent event = user.getDomainEvents().get(0);
        assertThat(event).isInstanceOf(UserCreated.class);
        assertThat(event.getAggregateId()).isEqualTo("id-1");
        assertThat(event.getMetadata().timestamp()).isNotNull();

        user.clearDomainEvents();
        assertThat(user.getDomainEvents()).isEmpty();
    }

    @Test
    void recordedEventsListIsUnmodifiable() {
        User user = new User("id-1", new UserProps("a@b.com", new EmailVO("a@b.com")));
        assertThatThrownBy(() -> user.getDomainEvents().add(new UserCreated("x")))
                .isInstanceOf(UnsupportedOperationException.class);
    }
}

package io.github.agonxhaferi.springddd.ddd;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Base class for aggregate roots.
 *
 * <p>Port of {@code aggregate-root.base.ts}, reduced to its essential domain
 * responsibility: <b>recording</b> {@link DomainEvent}s. It deliberately does
 * <i>not</i> publish them. The original published synchronously through NestJS's
 * {@code EventEmitter2}; in Spring that's infrastructure work — a repository
 * adapter reads {@link #getDomainEvents()} after a successful save, publishes
 * each through {@code ApplicationEventPublisher}, and calls
 * {@link #clearDomainEvents()}.</p>
 *
 * <p>This mirrors Spring Data's own {@code AbstractAggregateRoot} /
 * {@code @DomainEvents} convention while keeping the domain free of framework
 * imports. (If you'd rather Spring Data auto-publish on save, extend its
 * {@code AbstractAggregateRoot} instead and accept the coupling.)</p>
 *
 * @param <EntityProps> the domain props type
 */
public abstract class AggregateRoot<EntityProps> extends Entity<EntityProps> {

    private final List<DomainEvent> domainEvents = new ArrayList<>();

    protected AggregateRoot(CreateEntityProps<EntityProps> create) {
        super(create);
    }

    public List<DomainEvent> getDomainEvents() {
        return Collections.unmodifiableList(domainEvents);
    }

    /** Records a domain event and returns it (handy for fluent use). */
    protected <E extends DomainEvent> E registerEvent(E domainEvent) {
        domainEvents.add(domainEvent);
        return domainEvent;
    }

    public void clearDomainEvents() {
        domainEvents.clear();
    }
}

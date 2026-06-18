package io.github.agonxhaferi.springddd.ddd;

import io.github.agonxhaferi.springddd.exceptions.ArgumentNotProvidedException;

import java.time.Instant;
import java.util.UUID;

/**
 * Base class for domain events.
 *
 * <p>Port of {@code domain-event.base.ts}. Concrete events extend this and add
 * their own payload fields, passing the {@code aggregateId} (and optionally
 * pre-built {@link DomainEventMetadata}) up to this base.</p>
 *
 * <p>The TypeScript version defaulted {@code correlationId} from a custom request
 * context. Here that is left {@code null} unless supplied: in Spring, the
 * correlation id lives in SLF4J's {@code MDC} / Micrometer Tracing and is best
 * stamped by the infrastructure publisher at publication time, keeping the domain
 * event free of request-scoped lookups.</p>
 */
public abstract class DomainEvent {

    private final String id;
    /** Aggregate id where the domain event occurred. */
    private final String aggregateId;
    private final DomainEventMetadata metadata;

    protected DomainEvent(String aggregateId) {
        this(aggregateId, null);
    }

    protected DomainEvent(String aggregateId, DomainEventMetadata metadata) {
        if (aggregateId == null || aggregateId.isBlank()) {
            throw new ArgumentNotProvidedException("DomainEvent aggregateId should not be empty");
        }
        this.id = UUID.randomUUID().toString();
        this.aggregateId = aggregateId;
        this.metadata = resolveMetadata(metadata);
    }

    private static DomainEventMetadata resolveMetadata(DomainEventMetadata source) {
        Instant timestamp = source != null && source.timestamp() != null
                ? source.timestamp()
                : Instant.now();
        String correlationId = source != null ? source.correlationId() : null;
        String causationId = source != null ? source.causationId() : null;
        String userId = source != null ? source.userId() : null;
        return new DomainEventMetadata(timestamp, correlationId, causationId, userId);
    }

    public String getId() {
        return id;
    }

    public String getAggregateId() {
        return aggregateId;
    }

    public DomainEventMetadata getMetadata() {
        return metadata;
    }
}

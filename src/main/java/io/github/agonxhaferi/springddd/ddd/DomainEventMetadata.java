package io.github.agonxhaferi.springddd.ddd;

import java.time.Instant;

/**
 * Metadata attached to every {@link DomainEvent}.
 *
 * <p>Port of the {@code DomainEventMetadata} type.</p>
 *
 * @param timestamp     when the event occurred
 * @param correlationId id for correlation (integration events, log correlation, ...)
 * @param causationId   id used to reconstruct execution order, if needed
 * @param userId        id of the acting user, for debugging/logging
 */
public record DomainEventMetadata(
        Instant timestamp,
        String correlationId,
        String causationId,
        String userId
) {
}

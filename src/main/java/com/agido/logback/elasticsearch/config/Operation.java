package com.agido.logback.elasticsearch.config;

import java.util.Optional;

/**
 * Elasticsearch Bulk API operations supported by this appender.
 * These operations correspond to the actions supported by the Elasticsearch Bulk API.
 *
 * @see <a href="https://www.elastic.co/guide/en/elasticsearch/reference/current/docs-bulk.html">Bulk API actions</a>
 */
public enum Operation {

    index,
    create,
    update,
    delete;

    /**
     * Parses a string into an {@link Operation}.
     *
     * @param value operation name
     * @return an {@link Optional} containing the matching operation,
     * or {@link Optional#empty()} if the value does not match any operation
     */
    public static Optional<Operation> of(String value) {
        try {
            return Optional.of(valueOf(value));
        } catch (IllegalArgumentException ignored) {
        }

        return Optional.empty();
    }
}

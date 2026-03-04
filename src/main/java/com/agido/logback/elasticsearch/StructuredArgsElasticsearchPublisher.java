package com.agido.logback.elasticsearch;

import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.Context;
import com.agido.logback.elasticsearch.config.ElasticsearchProperties;
import com.agido.logback.elasticsearch.config.HttpRequestHeaders;
import com.agido.logback.elasticsearch.config.Settings;
import com.agido.logback.elasticsearch.util.ErrorReporter;
import com.fasterxml.jackson.core.JsonGenerator;
import net.logstash.logback.marker.ObjectAppendingMarker;

import java.io.IOException;
import java.lang.reflect.Field;

public class StructuredArgsElasticsearchPublisher extends ClassicElasticsearchPublisher {

    private final String keyPrefix;
    private final Field field;
    private final ErrorReporter errorReporter;

    public StructuredArgsElasticsearchPublisher(Context context,
                                                ErrorReporter errorReporter,
                                                Settings settings,
                                                ElasticsearchProperties properties,
                                                HttpRequestHeaders headers) throws IOException {

        super(context, errorReporter, settings, properties, headers);
        this.errorReporter = errorReporter;

        String prefix = "";
        if (settings != null && settings.getKeyPrefix() != null) {
            prefix = settings.getKeyPrefix();
        }
        this.keyPrefix = prefix;

        Field tmp = null;
        try {
            tmp = ObjectAppendingMarker.class.getDeclaredField("fieldValue");
            tmp.setAccessible(true);
        } catch (NoSuchFieldException e) {
            errorReporter.logError("error in logging with object serialization", e);
        }
        this.field = tmp;
    }

    @Override
    protected void serializeCommonFields(JsonGenerator gen, ILoggingEvent event) throws IOException {
        super.serializeCommonFields(gen, event);

        if (event.getArgumentArray() == null) {
            return;
        }

        for (Object eventArg : event.getArgumentArray()) {

            if (!(eventArg instanceof ObjectAppendingMarker marker)) {
                continue;
            }

            Object value = null;

            if (field != null) {
                try {
                    value = field.get(marker);
                } catch (IllegalAccessException ignored) {
                }
            }

            if (value == null) {
                value = marker.toString();
            }

            if (field != null
                    && settings != null
                    && settings.isObjectSerialization()
                    && value.toString().contains("@")) {

                try {
                    Object obj = field.get(marker);
                    if (obj != null) {
                        gen.writeObjectField(keyPrefix + marker.getFieldName(), obj);
                    }
                } catch (IllegalAccessException e) {
                    errorReporter.logError("error in logging with object serialization", e);
                }

            } else {
                gen.writeObjectField(keyPrefix + marker.getFieldName(), value);
            }
        }
    }
}

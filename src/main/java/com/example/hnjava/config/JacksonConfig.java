package com.example.hnjava.config;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Instant;
import java.time.format.DateTimeFormatter;

@Configuration
public class JacksonConfig {

    @Bean
    public Jackson2ObjectMapperBuilderCustomizer jsonCustomizer() {
        return builder -> {
            builder.modules(new Jdk8Module(), new JavaTimeModule());

            SimpleModule time = new SimpleModule();
            time.addSerializer(Instant.class, new ToStringSerializer() {
                private final DateTimeFormatter ISO = DateTimeFormatter.ISO_INSTANT;
                @Override
                public void serialize(Object value, com.fasterxml.jackson.core.JsonGenerator gen,
                                      SerializerProvider serializers) throws java.io.IOException {
                    gen.writeString(ISO.format((Instant) value));
                }
            });
            builder.modules(time);

            builder.serializationInclusion(JsonInclude.Include.NON_NULL);
            builder.featuresToDisable(
                    SerializationFeature.WRITE_DATES_AS_TIMESTAMPS
            );
            builder.featuresToEnable(
                    DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES
            );
        };
    }
}

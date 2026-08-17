package com.skytex.config;

import ch.qos.logback.classic.LoggerContext;
import com.skytex.logging.InMemoryAppLogStore;
import com.skytex.logging.RingBufferLogAppender;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LoggingConfig {

    @Bean
    RingBufferLogAppender ringBufferLogAppender(InMemoryAppLogStore store) {
        LoggerContext context = (LoggerContext) LoggerFactory.getILoggerFactory();

        RingBufferLogAppender appender = new RingBufferLogAppender();
        appender.setStore(store);
        appender.setName("RING_BUFFER");
        appender.setContext(context);
        appender.start();

        context.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME).addAppender(appender);
        return appender;
    }
}

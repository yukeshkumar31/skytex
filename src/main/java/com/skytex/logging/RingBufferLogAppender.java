package com.skytex.logging;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.classic.spi.ThrowableProxyUtil;
import ch.qos.logback.core.AppenderBase;

public class RingBufferLogAppender extends AppenderBase<ILoggingEvent> {

    private InMemoryAppLogStore store;

    public void setStore(InMemoryAppLogStore store) {
        this.store = store;
    }

    @Override
    protected void append(ILoggingEvent event) {
        if (store == null || !isStarted()) {
            return;
        }

        Level level = event.getLevel();
        if (level.toInt() < Level.INFO.toInt()) {
            return;
        }

        String stackTrace = null;
        if (event.getThrowableProxy() != null) {
            stackTrace = ThrowableProxyUtil.asString(event.getThrowableProxy());
        }

        store.add(level.levelStr, event.getLoggerName(), event.getFormattedMessage(), stackTrace);
    }
}

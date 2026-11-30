package com.victorgponce.linen.common.advisor;

import org.apache.logging.log4j.core.Appender;
import org.apache.logging.log4j.core.LoggerContext;
import org.apache.logging.log4j.core.appender.AsyncAppender;
import org.apache.logging.log4j.core.config.ConfigurationSource;
import org.apache.logging.log4j.core.config.LoggerConfig;
import org.apache.logging.log4j.core.config.xml.XmlConfiguration;
import org.apache.logging.log4j.core.filter.CompositeFilter;
import org.apache.logging.log4j.core.filter.MarkerFilter;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AsyncLogConfigTest {

    @Test
    void routesEveryVanillaAppenderThroughOneAsyncAppender() throws Exception {
        try (InputStream stream = AsyncLogConfigTest.class.getResourceAsStream(AsyncLogConfig.RESOURCE)) {
            assertNotNull(stream);
            XmlConfiguration config = new XmlConfiguration(new LoggerContext("linen-async-log-test"), new ConfigurationSource(stream));
            config.start();
            try {
                Appender async = config.getAppender("Async");
                LoggerConfig root = config.getRootLogger();

                assertInstanceOf(AsyncAppender.class, async);
                assertEquals(List.of("SysOut", "File", "ServerGuiConsole"), List.of(((AsyncAppender) async).getAppenderRefStrings()));
                assertEquals(Set.of("Async"), root.getAppenders().keySet());
                assertTrue(Arrays.stream(assertInstanceOf(CompositeFilter.class, root.getFilter()).getFiltersArray()).anyMatch(MarkerFilter.class::isInstance));
            } finally {
                config.stop();
            }
        }
    }
}

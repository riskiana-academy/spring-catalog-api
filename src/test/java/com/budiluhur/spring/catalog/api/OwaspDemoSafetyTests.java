package com.budiluhur.spring.catalog.api;

import com.budiluhur.spring.catalog.api.demo.OwaspDemoSafetyConfig;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class OwaspDemoSafetyTests {
    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withInitializer(context -> context.getEnvironment().setActiveProfiles("owasp-demo"))
            .withUserConfiguration(OwaspDemoSafetyConfig.class);

    @Test
    void allowsOnlyLoopbackAndDisposableDatabase() {
        runner.withPropertyValues("server.address=127.0.0.1",
                        "spring.datasource.url=jdbc:h2:mem:catalog-demo;DB_CLOSE_DELAY=-1")
                .run(context -> assertThat(context).hasNotFailed());
        runner.withPropertyValues("server.address=0.0.0.0",
                        "spring.datasource.url=jdbc:h2:mem:catalog-demo;DB_CLOSE_DELAY=-1")
                .run(context -> assertThat(context).hasFailed());
        runner.withPropertyValues("server.address=127.0.0.1",
                        "spring.datasource.url=jdbc:mysql://localhost/catalog_db")
                .run(context -> assertThat(context).hasFailed());
    }
}

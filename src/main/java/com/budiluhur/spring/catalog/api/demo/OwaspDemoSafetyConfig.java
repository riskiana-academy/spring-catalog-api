package com.budiluhur.spring.catalog.api.demo;

import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;

@Profile("owasp-demo")
@Configuration
public class OwaspDemoSafetyConfig {
    @Bean
    static BeanFactoryPostProcessor requireLocalDemoEnvironment(Environment environment) {
        return beanFactory -> {
            if (!"127.0.0.1".equals(environment.getProperty("server.address"))
                    || !"jdbc:h2:mem:catalog-demo;DB_CLOSE_DELAY=-1"
                            .equals(environment.getProperty("spring.datasource.url"))) {
                throw new IllegalStateException(
                        "The owasp-demo profile requires 127.0.0.1 and its disposable H2 database");
            }
        };
    }
}

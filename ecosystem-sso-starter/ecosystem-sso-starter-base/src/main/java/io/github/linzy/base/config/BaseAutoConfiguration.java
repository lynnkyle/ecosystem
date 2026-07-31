package io.github.linzy.base.config;

import io.github.linzy.base.lifecycle.ExpirationPolicy;
import io.github.linzy.base.scheduler.ExpirationScheduler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.util.List;

@EnableScheduling
@Configuration
public class BaseAutoConfiguration {

    @Bean
    public ExpirationScheduler expirationScheduler(List<ExpirationPolicy> expirationList) {
        return new ExpirationScheduler(expirationList);
    }

}

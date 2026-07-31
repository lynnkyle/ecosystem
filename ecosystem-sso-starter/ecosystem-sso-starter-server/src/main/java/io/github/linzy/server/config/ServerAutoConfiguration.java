package io.github.linzy.server.config;

import io.github.linzy.server.config.propeties.ServerProperties;
import io.github.linzy.server.manager.AbstractCodeManager;
import io.github.linzy.server.manager.AbstractTokenManager;
import io.github.linzy.server.manager.local.LocalCodeManager;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties({ServerProperties.class})
public class ServerAutoConfiguration {
    @Bean
    @ConditionalOnMissingBean(AbstractCodeManager.class)
    public AbstractCodeManager codeManager(ServerProperties properties) {
        return new LocalCodeManager(properties.getCodeTimeout());
    }


    @Bean
    @ConditionalOnMissingBean(AbstractTokenManager.class)
    public AbstractTokenManager codeManager(ServerProperties properties) {

    }
}

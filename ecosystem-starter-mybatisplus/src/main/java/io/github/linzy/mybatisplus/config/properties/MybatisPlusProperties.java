package io.github.linzy.mybatisplus.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties("ecosystem.starter.mybatis-plus")
public class MybatisPlusProperties {
    private String pageDbType;
}

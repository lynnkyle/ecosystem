package com.example.sso.manager.impl.redis;

import cn.hutool.core.util.StrUtil;
import com.example.sso.manager.entity.CodeContent;
import com.example.sso.manager.AbstractCodeManager;
import com.example.sso.utils.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.concurrent.TimeUnit;

@Slf4j
public class RedisCodeManager extends AbstractCodeManager {

    private static final String CODE_KEY = "server_code_";

    private StringRedisTemplate redisTemplate;

    @Override
    public void create(String code, CodeContent codeContent) {
        redisTemplate.opsForValue().set(CODE_KEY + code, JsonUtils.toString(codeContent), getTimeout(), TimeUnit.SECONDS);
        log.info("授权码创建成功: {}", code);
    }

    @Override
    public CodeContent get(String code) {
        String codeContentJSON = redisTemplate.opsForValue().get(CODE_KEY + code);
        if (StrUtil.isBlank(codeContentJSON)) {
            return null;
        }
        return JsonUtils.parseObject(codeContentJSON, CodeContent.class);
    }

    @Override
    public void remove(String code) {
        redisTemplate.delete(CODE_KEY + code);
    }
}

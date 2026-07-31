package io.github.linzy.server.manager.local;

import io.github.linzy.base.lifecycle.ExpirationPolicy;
import io.github.linzy.base.lifecycle.ExpirationWrapper;
import io.github.linzy.server.entity.CodeContent;
import io.github.linzy.server.manager.AbstractCodeManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class LocalCodeManager extends AbstractCodeManager implements ExpirationPolicy {

    protected final Logger logger = LoggerFactory.getLogger(getClass());
    private Map<String, ExpirationWrapper<CodeContent>> codeMap = new ConcurrentHashMap<>();

    public LocalCodeManager(int timeout) {
        super(timeout);
    }

    @Override
    public void create(String code, CodeContent codeContent) {
        ExpirationWrapper<CodeContent> wrapper = new ExpirationWrapper<>(codeContent, getTimeout());
        codeMap.put(code, wrapper);
        logger.debug("授权码创建成功, code:{}", code);
    }

    @Override
    public CodeContent get(String code) {
        ExpirationWrapper<CodeContent> wrapper = codeMap.get(code);
        if (wrapper == null || wrapper.checkExpired()) {
            return null;
        }
        return wrapper.getObject();
    }

    @Override
    public void remove(String code) {
        codeMap.remove(code);
    }

    @Override
    public void verifyExpired() {
        codeMap.forEach((code, wrapper) -> {
            if (wrapper.checkExpired()) {
                remove(code);
                logger.debug("授权码已失效, code: {}", code);
            }
        });
    }
}

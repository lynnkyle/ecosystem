package io.github.linzy.server.manager.local;

import io.github.linzy.base.lifecycle.ExpirationPolicy;
import io.github.linzy.base.lifecycle.ExpirationWrapper;
import io.github.linzy.server.entity.TicketGrantingTicketContent;
import io.github.linzy.server.manager.AbstractTicketGrantingTicketManager;
import io.github.linzy.server.manager.AbstractTokenManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class LocalTicketGrantTicketManager extends AbstractTicketGrantingTicketManager implements ExpirationPolicy {

    private final Logger logger = LoggerFactory.getLogger(LocalTicketGrantTicketManager.class);
    private Map<String, ExpirationWrapper<TicketGrantingTicketContent>> tgtMap = new ConcurrentHashMap<>();

    public LocalTicketGrantTicketManager(AbstractTokenManager tokenManager, String cookieName, int timeout) {
        super(tokenManager, cookieName, timeout);
    }

    @Override
    public void create(String tgt, TicketGrantingTicketContent tgtContent) {
        ExpirationWrapper<TicketGrantingTicketContent> wrapper = new ExpirationWrapper<>(tgtContent, getTimeout());
        tgtMap.put(tgt, wrapper);
        logger.debug("登录凭证创建成功, tgt:{}", tgt);
    }

    @Override
    public TicketGrantingTicketContent get(String tgt) {
        ExpirationWrapper<TicketGrantingTicketContent> wrapper = tgtMap.get(tgt);
        if (wrapper == null || wrapper.checkExpired()) {
            return null;
        }
        return wrapper.getObject();
    }

    @Override
    public Map<String, TicketGrantingTicketContent> getTgtMap(Set<Long> userIds, Long current, Long size) {
        Map<String, TicketGrantingTicketContent> map = new LinkedHashMap<>();
        // 计算分页起始位置
        long start = (current - 1) * size;
        long end = start + size;
        long count = 0;
        for (Map.Entry<String, ExpirationWrapper<TicketGrantingTicketContent>> entry : tgtMap.entrySet()) {
            TicketGrantingTicketContent tgtContent = entry.getValue().getObject();
            if (count >= start && count < end) {
                map.put(entry.getKey(), tgtContent);
            }
            count++;
            if (count >= end) {
                break;
            }
        }
        return map;
    }

    @Override
    public void remove(String tgt) {
        tgtMap.remove(tgt);
        logger.debug("登录凭证删除成功, tgt:{}", tgt);
    }

    @Override
    public void refresh(String tgt) {
        ExpirationWrapper<TicketGrantingTicketContent> wrapper = tgtMap.get(tgt);
        if (wrapper != null) {
            wrapper.setExpired(System.currentTimeMillis() + getTimeout() * 1000);
        }
    }

    @Override
    public void verifyExpired() {
        tgtMap.forEach((tgt, wrapper) -> {
            if (wrapper.checkExpired()) {
                remove(tgt);
            }
        });
    }
}

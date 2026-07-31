package io.github.linzy.server.manager;

import io.github.linzy.base.lifecycle.LifeCycleManager;
import io.github.linzy.base.util.CookieUtils;
import io.github.linzy.server.entity.TicketGrantingTicketContent;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.util.StringUtils;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Data
@AllArgsConstructor
public abstract class AbstractTicketGrantingTicketManager implements LifeCycleManager<TicketGrantingTicketContent> {

    private AbstractTokenManager tokenManager;
    private String cookieName;
    private int timeout;

    private String create(String tgt, Long userId) {
        create(tgt, new TicketGrantingTicketContent(userId, tgt, System.currentTimeMillis()));
        return tgt;
    }

    public String getOrCreate(Long userId, HttpServletRequest req, HttpServletResponse resp) {
        String tgt = getCookieTgt(req);
        if (!StringUtils.hasLength(tgt)) {
            tgt = create("TGT-" + UUID.randomUUID().toString().replaceAll("-", ""), userId);
            CookieUtils.addCookie(cookieName, tgt, "/", req, resp);
        } else {
            create(tgt, userId);
        }
        return tgt;
    }

    /**
     * 获取TGT原始字符串,
     *
     * @param req
     * @return
     */
    public String get(HttpServletRequest req) {
        String tgt = getCookieTgt(req);
        if (!StringUtils.hasLength(tgt) || get(tgt) == null) {
            return null;
        } else {
            return tgt;
        }
    }

    /**
     * 获取TGT原始字符串
     *
     * @param req
     * @return
     */
    private String getCookieTgt(HttpServletRequest req) {
        return CookieUtils.getCookieValue(cookieName, req);
    }

    /**
     * TGT-用户会话信息的映射
     *
     * @param userIds
     * @param current
     * @param size
     * @return
     */
    public abstract Map<String, TicketGrantingTicketContent> getTgtMap(Set<Long> userIds, Long current, Long size);


    /**
     * 刷新时效
     *
     * @param tgt
     * @return
     */
    public abstract void refresh(String tgt);

}

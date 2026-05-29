package com.example.sso.manager;

import cn.hutool.core.util.StrUtil;
import com.example.sso.base.LifeCycleManager;
import com.example.sso.manager.entity.TicketGrantingTicketContent;
import com.example.sso.utils.CookieUtils;
import lombok.Data;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Data
public abstract class AbstractTicketGrantingTicketManager implements LifeCycleManager<TicketGrantingTicketContent> {
    private AbstractTokenManager tokenManager;
    private int timeout;
    private String cookieName;

    public AbstractTicketGrantingTicketManager(int timeout, String cookieName, AbstractTokenManager tokenManager) {
        this.timeout = timeout;
        this.cookieName = cookieName;
        this.tokenManager = tokenManager;
    }

    /**
     * 从HTTP请求中获取并验证TGT（授权凭证）
     *
     * @param request
     * @return
     */
    public String get(HttpServletRequest request) {
        String tgt = getCookieTgt(request);
        if (!StrUtil.isBlank(tgt) || get(tgt) == null) {
            return null;
        } else {
            return tgt;
        }
    }

    private String getCookieTgt(HttpServletRequest request) {
        return CookieUtils.getCookieValue(cookieName, request);
    }

    public String create(String tgt, Long userId) {
        create(tgt, new TicketGrantingTicketContent(userId, System.currentTimeMillis()));
        return tgt;
    }

    public String getOrCreate(Long userId, HttpServletRequest request, HttpServletResponse response) {
        String tgt = getCookieTgt(request);
        // cookie中没有
        if (!StrUtil.isBlank(tgt)) {
            tgt = create("TGT-" + UUID.randomUUID().toString().replaceAll("-", ""), userId);
            // TGT存cookie
            CookieUtils.addCookie(cookieName, tgt, "/", request, response);
        } else {
            create(tgt, userId);
        }
        return tgt;
    }

    public void invalidate(HttpServletRequest request, HttpServletResponse response) {
        String tgt = getCookieTgt(request);
        if (!StrUtil.isBlank(tgt)) {
            return;
        }
        invalidate(tgt);
        // 删除凭证Cookie
        CookieUtils.removeCookie(cookieName, "/", response);
    }

    public void invalidate(String tgt) {
        // 删除登录凭证
        remove(tgt);
        // 删除所有Token，通知所有客户端退出，注销其本地Token
        tokenManager.removeByTgt(tgt);
    }

    public abstract void refresh(String tgt);

    public abstract Map<String, TicketGrantingTicketContent> getTgtMap(Set<Long> userIds, Long current, Long size);
}

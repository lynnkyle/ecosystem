package com.example.sso.manager;

import com.example.sso.base.LifeCycleManager;
import com.example.sso.manager.entity.CodeContent;
import com.example.sso.manager.entity.TokenContent;
import com.example.sso.utils.HttpUtils;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.*;

@Slf4j
@Data
public abstract class AbstractTokenManager implements LifeCycleManager<TokenContent> {

    private int accessTokenTimeout;

    private int refreshTokenTimeout;

    protected final ExecutorService executorService;


    public AbstractTokenManager(int accessTokenTimeout, int refreshTokenTimeout, int threadPoolSize) {
        this.accessTokenTimeout = accessTokenTimeout;
        this.refreshTokenTimeout = refreshTokenTimeout;
        this.executorService = new ThreadPoolExecutor(threadPoolSize, threadPoolSize, 0L
                , TimeUnit.SECONDS, new LinkedBlockingQueue<>(1000), r -> {
            Thread t = new Thread(r, "token-manager-" + threadPoolSize);
            t.setDaemon(true);
            return t;
        }, new ThreadPoolExecutor.CallerRunsPolicy());
    }

    /**
     * 创建AccessToken
     *
     * @param tc
     * @return
     */
    public TokenContent create(TokenContent tc) {
        return create(tc, tc.getUserId(), tc.getLogoutUri());
    }

    /**
     * 创建AccessToken
     *
     * @param userId
     * @param logoutUri
     * @param codeContent
     * @return
     */
    public TokenContent create(CodeContent codeContent, Long userId, String logoutUri) {
        String accessToken = "AT-" + UUID.randomUUID().toString().replace("-", "");
        String refreshToken = "RT-" + UUID.randomUUID().toString().replace("-", "");
        TokenContent tc = new TokenContent(codeContent.getTgt(), codeContent.getClientId(), accessToken, refreshToken, userId, logoutUri);
        create(refreshToken, tc);
        return tc;
    }

    /**
     * 删除Token
     *
     * @param refreshToken
     */
    protected abstract void processRemoveToken(String refreshToken);

    /**
     * 删除Token(线程池)
     *
     * @param refreshTokenSet
     */
    protected void submitRemoveToken(Set<String> refreshTokenSet) {
        refreshTokenSet.forEach(refreshToken ->
                executorService.submit(() -> {
                    try {
                        processRemoveToken(refreshToken);
                    } catch (Exception e) {
                        log.error("执行删除Token操作出现异常, refreshToken: {}", refreshToken, e);
                    }
                })
        );
    }

    /**
     * 客户端退出请求
     *
     * @param redirectUri
     * @param accessToken
     */
    protected void sendLogoutRequest(String redirectUri, String accessToken) {
        Map<String, String> headerMap = new HashMap<>();
        headerMap.put("logoutRequest", accessToken);
        //失败记录
        String result = HttpUtils.postHeader(redirectUri, headerMap);
        if (result == null) {
            log.warn("客户端退出通知失败, redirectUri: {}", redirectUri);
        }
    }

    /**
     * 通过AccessToken获取
     *
     * @param accessToken
     * @return
     */
    public abstract TokenContent getByAccessToken(String accessToken);

    /**
     *
     * @param tgtSet
     * @return
     */
    public abstract Map<String, Set<String>> getClientIdMapByTgt(Set<String> tgtSet);

    /**
     * 通过TGT移除
     *
     * @param tgt
     */
    public abstract void removeByTgt(String tgt);

}

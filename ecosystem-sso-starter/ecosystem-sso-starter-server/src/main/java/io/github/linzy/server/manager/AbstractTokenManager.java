package io.github.linzy.server.manager;

import io.github.linzy.base.constant.BaseConstant;
import io.github.linzy.base.lifecycle.LifeCycleManager;
import io.github.linzy.base.util.HttpUtils;
import io.github.linzy.server.entity.CodeContent;
import io.github.linzy.server.entity.TokenContent;
import lombok.Data;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;


@Data
public abstract class AbstractTokenManager implements LifeCycleManager<TokenContent> {

    protected final Logger logger = LoggerFactory.getLogger(getClass());

    private int accessTokenTimeout;

    private int refreshTokenTimeout;

    protected final ExecutorService executorService;

    public AbstractTokenManager(int accessTokenTimeout, int refreshTokenTimeout, int threadPoolSize) {
        this.accessTokenTimeout = accessTokenTimeout;
        this.refreshTokenTimeout = refreshTokenTimeout;
        this.executorService = new ThreadPoolExecutor(threadPoolSize, threadPoolSize, 0L, TimeUnit.SECONDS, new LinkedBlockingQueue<>(1000), r -> {
            Thread t = new Thread(r, "token-manager-" + threadPoolSize);
            t.setDaemon(true);
            return t;
        }, new ThreadPoolExecutor.CallerRunsPolicy());
    }

    /**
     * 创建TokenContent
     *
     * @param tc
     * @return
     */
    public TokenContent create(TokenContent tc) {
        return create(tc.getUserId(), tc.getLogoutUri(), tc);
    }

    /**
     * 创建TokenContent
     *
     * @param userId
     * @param logoutUri
     * @param codeContent
     * @return
     */
    public TokenContent create(Long userId, String logoutUri, CodeContent codeContent) {
        String accessToken = "AT" + UUID.randomUUID().toString().replaceAll("-", "");
        String refreshToken = "RT" + UUID.randomUUID().toString().replaceAll("-", "");
        TokenContent tc = new TokenContent(codeContent.getTgt(), codeContent.getClientId(), userId, accessToken, refreshToken, logoutUri);
        create(refreshToken, tc);
        return tc;
    }

    /**
     * 通过accessToken获取
     *
     * @param accessToken
     * @return
     */
    public abstract TokenContent getByAccessToken(String accessToken);

    /**
     * 通过refreshToken移除
     *
     * @param refreshToken
     */
    public abstract void processRemoveToken(String refreshToken);

    /**
     * 通过refreshToken移除(多线程)
     *
     * @param refreshTokenSet
     */
    protected void submitRemoveToken(Set<String> refreshTokenSet) {
        refreshTokenSet.forEach(refreshToken ->
                executorService.submit(() -> {
                    try {
                        processRemoveToken(refreshToken);
                    } catch (Exception e) {
                        logger.error("执行删除Token操作出现异常, refreshToken: {}", refreshToken, e);
                    }
                })
        );
    }

    /**
     * 通过tgt获取ClientIdMap
     *
     * @param tgtSet
     * @return
     */
    public abstract Map<String, Set<String>> getClientIdMapByTgt(Set<String> tgtSet);

    /**
     * 通过tgt移除
     *
     * @param tgt
     */
    public abstract void removeByTgt(String tgt);

    /**
     * 发起客户端退出请求
     *
     * @param redirectUri
     * @param accessToken
     */
    protected void sendLogoutRequest(String redirectUri, String accessToken) {
        Map<String, String> headerMap = new HashMap<>();
        headerMap.put(BaseConstant.LOGOUT_PARAMETER_NAME, accessToken);
        // 失败记录
        String result = HttpUtils.postHeader(redirectUri, headerMap);
        if (result == null) {
            logger.warn("客户端退出通知失败, redirectUri: {}", redirectUri);
        }
    }
}

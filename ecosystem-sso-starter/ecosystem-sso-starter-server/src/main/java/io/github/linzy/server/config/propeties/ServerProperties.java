package io.github.linzy.server.config.propeties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties("sso.server")
public class ServerProperties {

    /**
     * 授权码失效时间，默认为10分钟
     */
    private int codeTimeout = 600;

    /**
     * 调用凭证accessToken失效时间，默认为30分钟（单位秒）
     */
    private int accessTokenTimeout = 1800;

    /**
     * 单点登录失效时间，默认2小时（单位秒）
     * 注：刷新凭证refreshToken和登录服务端凭证TGT共用的失效时间
     */
    private int timeout = 7200;

    /**
     * cookie中TGT名称，和CAS概念保持一致
     */
    private String cookieName = "TGC";

    /**
     * 执行远程通知客户端退出请求线程池大小
     */
    private int threadPoolSize = 2;
}

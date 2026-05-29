package com.example.sso.constant;

public interface SsoConstant {

    /**
     * 认证路径
     */
    String AUTH_PATH = "/sso/oauth2";

    /**
     * 服务端回调客户端地址参数名称
     */
    String REDIRECT_URI = "redirectUri";

    /**
     * 登出回调客户端地址参数名称
     */
    String LOGOUT_URI = "logoutUri";

    /**
     * 客户端ID
     */
    String CLIENT_ID = "clientId";

    /**
     * 客户端秘钥
     */
    String CLIENT_SECRET = "clientSecret";

    /**
     * 授权码Code
     */
    String AUTH_CODE = "code";

    /**
     * 授权方式
     */
    String GRANT_TYPE = "grantType";

    /**
     * 访问token
     */
    String ACCESS_TOKEN = "accessToken";

    /**
     * 刷新token
     */
    String REFRESH_TOKEN = "refreshToken";
}

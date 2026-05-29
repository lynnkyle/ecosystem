package com.example.sso.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 服务端回传凭证Token对象
 *
 * @author Joe
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Token {
    /**
     * 调用凭证
     */
    private String accessToken;
    /**
     * 调用凭证accessToken超时时间，单位（秒）
     */
    private int expiresIn;
    /**
     * 刷新凭证
     */
    private String refreshToken;
    /**
     * 刷新凭证refreshToken超时时间，单位（秒）
     */
    private int refreshExpiresIn;
    /**
     * 用户信息
     */
    private TokenUser tokenUser;
}
package com.example.sso.manager.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TokenContent extends CodeContent {
    private String accessToken;
    private String refreshToken;
    private Long userId;
    private String logoutUri;

    public TokenContent(String tgt, String clientId, String accessToken, String refreshToken, Long userId, String logoutUri) {
        super(tgt, clientId);
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.userId = userId;
        this.logoutUri = logoutUri;
    }
}

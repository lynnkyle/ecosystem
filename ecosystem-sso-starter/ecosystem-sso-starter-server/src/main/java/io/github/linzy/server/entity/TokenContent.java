package io.github.linzy.server.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class TokenContent extends CodeContent {

    private Long userId;

    private String accessToken;

    private String refreshToken;

    private String logoutUri;

    public TokenContent() {
        super();
    }

    public TokenContent(String tgt, String clientId, Long userId, String accessToken, String refreshToken, String logoutUri) {
        super(tgt, clientId);
        this.userId = userId;
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.logoutUri = logoutUri;
    }

}

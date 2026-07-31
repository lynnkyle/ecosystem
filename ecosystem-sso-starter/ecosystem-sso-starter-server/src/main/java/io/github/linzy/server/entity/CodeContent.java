package io.github.linzy.server.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 授权码存储信息
 */

@Data
public class CodeContent {

    /**
     * 全局会话凭据
     */
    private String tgt;

    /**
     * 授权码
     */
    private String code;

    /**
     * 客户端标识
     */
    private String clientId;

    public CodeContent() {

    }

    public CodeContent(String tgt, String clientId) {
        this.tgt = tgt;
        this.clientId = clientId;
    }

    public CodeContent(String tgt, String code, String clientId) {
        this.tgt = tgt;
        this.code = code;
        this.clientId = clientId;
    }
}

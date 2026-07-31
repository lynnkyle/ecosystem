package io.github.linzy.server.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 登录凭证（TGT）存储信息
 */
@Data
public class TicketGrantingTicketContent {

    /**
     * 登录用户的唯一标识
     */
    private Long userId;

    /**
     * 登录凭证
     */
    private String tgt;

    /**
     * 创建时间戳
     */
    private Long createTime;

    public TicketGrantingTicketContent() {

    }

    public TicketGrantingTicketContent(Long userId, Long createTime) {
        this.userId = userId;
        this.createTime = createTime;
    }

    public TicketGrantingTicketContent(Long userId, String tgt, Long createTime) {
        this.userId = userId;
        this.tgt = tgt;
        this.createTime = createTime;
    }

}

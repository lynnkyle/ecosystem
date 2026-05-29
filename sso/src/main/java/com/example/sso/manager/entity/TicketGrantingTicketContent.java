package com.example.sso.manager.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TicketGrantingTicketContent {
    private Long userId;
    private Long createTime;
}

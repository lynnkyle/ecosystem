package com.example.sso.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TokenUser {
    /**
     * 用户ID
     */
    private Long id;
    /**
     * 用户名
     */
    private String username;
}

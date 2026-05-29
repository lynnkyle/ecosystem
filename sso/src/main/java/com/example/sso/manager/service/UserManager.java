package com.example.sso.manager.service;

import com.example.sso.entity.User;
import com.example.sso.entity.TokenUser;

public interface UserManager {
    /**
     * 校验
     *
     * @param account  账户
     * @param password 密码
     * @return
     */
    User validate(String account, String password);

    /**
     * 获取Token需要的用户信息
     *
     * @param userId 用户ID
     * @return
     */
    TokenUser getTokenUser(Long userId);
}

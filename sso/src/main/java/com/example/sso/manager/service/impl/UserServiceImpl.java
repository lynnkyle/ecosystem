package com.example.sso.manager.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.sso.entity.TokenUser;
import com.example.sso.entity.User;
import com.example.sso.manager.service.UserManager;
import com.example.sso.mapper.UserMapper;
import com.example.sso.service.UserService;
import com.example.sso.utils.PasswordHelper;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * @author linzy
 * @description 针对表【sys_user(用户表)】的数据库操作Service实现
 * @createDate 2026-05-19 15:43:11
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService, UserManager {

    /**
     * 验证
     *
     * @param account  账户
     * @param password 密码
     * @return
     */
    @Override
    public User validate(String account, String password) {
        User user = selectByAccount(account);
        if (user != null && user.getPassword().equals(PasswordHelper.encrypt(password)) && user.getIsEnable()) {
            user.setLoginCount(user.getLoginCount() + 1);
            user.setLastLoginTime(new Date());
            updateById(user);
            return user;
        }
        return null;
    }

    @Override
    public TokenUser getTokenUser(Long userId) {
        User user = getById(userId);
        if (user == null) {
            return null;
        }
        return new TokenUser(user.getId(), user.getAccount());
    }

    private User selectByAccount(String username) {
        LambdaQueryWrapper<User> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(User::getAccount, username);
        return getOne(wrapper);
    }
}





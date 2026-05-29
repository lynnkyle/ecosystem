package com.example.sso.manager.service.impl;


import cn.hutool.core.util.ObjUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.sso.entity.App;
import com.example.sso.manager.service.AppManager;
import com.example.sso.mapper.AppMapper;
import com.example.sso.service.AppService;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * @author linzy
 * @description 针对表【app(应用表)】的数据库操作Service实现
 * @createDate 2026-05-19 14:35:42
 */
@Service
public class AppServiceImpl extends BaseService<App> implements AppService, AppManager {

    @Override
    public App selectByClientId(String clientId) {
        LambdaQueryWrapper<App> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(App::getClientId, clientId);
        App app = getOne(wrapper);
        if (app != null && app.getIsEnable()) {
            return app;
        } else {
            return null;
        }
    }

    @Override
    public String generateClientId() {
        LambdaQueryWrapper<App> wrapper = Wrappers.lambdaQuery();
        wrapper.orderByDesc(App::getClientId);
        App app = getOne(wrapper, false);
        if (app == null) {
            return "1000";
        } else {
            return String.valueOf(Integer.valueOf(app.getClientId()) + 1);
        }
    }

    @Override
    public boolean validate(String clientId) {
        App app = selectByClientId(clientId);
        if (!ObjUtil.isAllNotEmpty(app, app.getId())) {
            return false;
        }
        return true;
    }

    @Override
    public boolean validate(String clientId, String clientSecret) {
        App app = selectByClientId(clientId);
        if (app == null || !Objects.equals(app.getClientSecret(), clientSecret)) {
            return false;
        }
        return true;
    }
}





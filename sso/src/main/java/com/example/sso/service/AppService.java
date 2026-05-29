package com.example.sso.service;

import com.example.sso.entity.App;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @author linzy
 * @description 针对表【app(应用表)】的数据库操作Service
 * @createDate 2026-05-19 14:35:42
 */
public interface AppService extends IService<App> {
    /**
     * 根据clientId查询应用
     *
     * @param clientId
     * @return
     */
    App selectByClientId(String clientId);

    selectPage(name, current, size)

    /**
     * 生成clientId
     */
    String generateClientId();
}

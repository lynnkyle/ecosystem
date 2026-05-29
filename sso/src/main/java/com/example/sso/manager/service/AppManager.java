package com.example.sso.manager.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.sso.entity.App;

public interface AppManager extends IService<App> {
    /**
     * 校验应用是否存在
     *
     * @param clientId
     * @return
     */
    boolean validate(String clientId);

    /**
     * 校验应用的登记信息
     *
     * @param clientId
     * @param clientSecret
     * @return
     */
    boolean validate(String clientId, String clientSecret);
}

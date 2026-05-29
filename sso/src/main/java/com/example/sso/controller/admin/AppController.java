package com.example.sso.controller.admin;

import com.example.sso.base.common.ResultUtils;
import com.example.sso.base.common.entity.BaseResponse;
import com.example.sso.entity.App;
import com.example.sso.service.AppService;
import com.example.sso.utils.ClientCredentialsGenerator;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.Date;

@Tag(name = "应用管理")
@RestController
@RequestMapping("/admin/app")
public class AppController {
    @Resource
    private AppService appService;

    @Operation(summary = "新增/修改提交")
    @ResponseBody
    @RequestMapping(value = "/saveOrUpdate", method = RequestMethod.POST)
    public BaseResponse<Long> saveOrUpdate(
            @RequestParam(required = false) Long id,
            @RequestParam String name,
            @RequestParam String code,
            @RequestParam Boolean isEnable,
            @RequestParam Integer sort) {
        App app;
        if (id == null) {
            app = new App();
            app.setClientId(appService.generateClientId());
            app.setClientSecret(ClientCredentialsGenerator.generateClientSecret(app.getClientId()));
            app.setCreateTime(new Date());
        } else {
            app = appService.getById(id);
        }
        app.setCode(code);
        app.setName(name);
        app.setSort(sort);
        app.setIsEnable(isEnable);
        appService.saveOrUpdate(app);
        return ResultUtils.success(app.getId());
    }

    @Operation(summary = "列表")
    @ResponseBody
    @RequestMapping(value = "/page", method = RequestMethod.GET)
    public BaseResponse<App> page(
            @RequestParam(required = false) String name,
            @RequestParam Long current,
            @RequestParam Long size) {
        return ResultUtils.success(appService.selectPage(name, current, size));
    }

}

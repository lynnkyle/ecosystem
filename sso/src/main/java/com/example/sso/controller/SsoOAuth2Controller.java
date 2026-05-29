package com.example.sso.controller;

import com.example.sso.base.common.ResultUtils;
import com.example.sso.base.common.ThrowUtils;
import com.example.sso.base.common.entity.BaseResponse;
import com.example.sso.base.common.enums.ErrorCode;
import com.example.sso.constant.SsoConstant;
import com.example.sso.entity.Token;
import com.example.sso.entity.TokenUser;
import com.example.sso.manager.entity.enums.GrantTypeEnum;
import com.example.sso.manager.AbstractCodeManager;
import com.example.sso.manager.AbstractTicketGrantingTicketManager;
import com.example.sso.manager.AbstractTokenManager;
import com.example.sso.manager.entity.*;
import com.example.sso.manager.service.AppManager;
import com.example.sso.manager.service.UserManager;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;

/**
 * OAuth2.0授权服务控制器
 */
@RestController
@RequestMapping(SsoConstant.AUTH_PATH)
public class SsoOAuth2Controller {

    @Resource
    private AppManager appManager;

    @Resource
    private AbstractCodeManager codeManager;

    @Resource
    private AbstractTicketGrantingTicketManager tgtManager;

    @Resource
    private AbstractTokenManager tokenManager;

    @Resource
    private UserManager userManager;

    @Resource


    /**
     * 获取accessToken
     *
     * @param clientId
     * @param clientSecret
     * @param code
     * @return
     */
    @RequestMapping(value = "/access-token", method = RequestMethod.GET)
    public BaseResponse<Token> getAccessToken(
            @RequestParam(value = SsoConstant.GRANT_TYPE) String grantType,
            @RequestParam(value = SsoConstant.CLIENT_ID) String clientId,
            @RequestParam(value = SsoConstant.CLIENT_SECRET) String clientSecret,
            @RequestParam(value = SsoConstant.AUTH_CODE) String code,
            @RequestParam(value = SsoConstant.LOGOUT_URI) String logoutUri) {
        // 校验授权码方式
        ThrowUtils.throwIf(!GrantTypeEnum.AUTHORIZATION_CODE.getValue().equals(grantType), ErrorCode.PARAMS_ERROR, "仅支持授权码方式");
        // 校验应用
        boolean appIsExist = appManager.validate(clientId, clientSecret);
        ThrowUtils.throwIf(!appIsExist, ErrorCode.PARAMS_ERROR, "ClientId或者ClientSecret有误");
        // 校验授权码
        CodeContent codeContent = codeManager.get(code);
        ThrowUtils.throwIf(codeContent == null || !codeContent.getClientId().equals(clientId), ErrorCode.PARAMS_ERROR, "授权码Code有误");
        codeManager.remove(code);
        // 校验TGT凭证
        TicketGrantingTicketContent tgtContent = tgtManager.get(codeContent.getTgt());
        ThrowUtils.throwIf(tgtContent == null, ErrorCode.PARAMS_ERROR, "TGT凭证有误");
        // 获取用户信息(TokenUser脱敏用户信息)
        TokenUser userResult = userManager.getTokenUser(tgtContent.getUserId());
        ThrowUtils.throwIf(userResult == null, ErrorCode.OPERATION_ERROR, "用户信息有误");
        // 创建token(绑定的是tgt=>tokenContent(accessToken, refreshToken))
        TokenContent tc = tokenManager.create(codeContent, tgtContent.getUserId(), logoutUri);
        // 刷新服务端凭证时效
        tgtManager.refresh(tc.getTgt());
        // 返回token
        Token token = new Token(tc.getAccessToken(), tokenManager.getAccessTokenTimeout(), tc.getRefreshToken(),
                tokenManager.getRefreshTokenTimeout(), userResult);
        return ResultUtils.success(token);
    }

    /**
     * 刷新accessToken，并延长TGT超时时间
     *
     * @param clientId
     * @param refreshToken
     * @return
     */
    @RequestMapping(value = "/refresh-token", method = RequestMethod.GET)
    public BaseResponse<Token> getRefreshToken(
            @RequestParam(value = SsoConstant.CLIENT_ID) String clientId,
            @RequestParam(value = SsoConstant.REFRESH_TOKEN) String refreshToken) {
        // 校验应用
        boolean appIsExist = appManager.validate(clientId);
        ThrowUtils.throwIf(!appIsExist, ErrorCode.PARAMS_ERROR, "ClientId有误");
        // 校验refreshToken
        TokenContent refreshTokenContent = tokenManager.get(refreshToken);
        ThrowUtils.throwIf(refreshTokenContent == null, ErrorCode.PARAMS_ERROR, "refreshToken有误或已过期");
        // 校验用户
        TokenUser userResult = userManager.getTokenUser(refreshTokenContent.getUserId());
        ThrowUtils.throwIf(userResult == null, ErrorCode.OPERATION_ERROR, "用户信息有误");
        // 删除原有token
        tokenManager.remove(refreshToken);
        // 创建新token
        TokenContent tc = tokenManager.create(refreshTokenContent);
        // 刷新服务端凭证时效
        tgtManager.refresh(tc.getTgt());
        // 返回新token
        return ResultUtils.success(new Token(tc.getAccessToken(), tokenManager.getAccessTokenTimeout(), tc.getRefreshToken(),
                tokenManager.getRefreshTokenTimeout(), userResult));
    }
}

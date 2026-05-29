package com.example.sso.controller;

import cn.hutool.core.util.StrUtil;
import com.example.sso.base.common.entity.BaseResponse;
import com.example.sso.constant.SsoConstant;
import com.example.sso.entity.User;
import com.example.sso.manager.AbstractCodeManager;
import com.example.sso.manager.AbstractTicketGrantingTicketManager;
import com.example.sso.manager.service.AppManager;
import com.example.sso.manager.service.UserManager;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMethod;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;

/**
 * SSO单点登录控制器
 */
@Controller
@RequestMapping("/sso/login")
public class SsoLoginController {
    @Resource
    private AbstractTicketGrantingTicketManager tgtManager;
    @Resource
    private AbstractCodeManager codeManager;
    @Resource
    private AppManager appManager;
    @Resource
    private UserManager userManager;

    @RequestMapping(method = RequestMethod.GET)
    public String login(
            @RequestParam(value = SsoConstant.REDIRECT_URI) String redirectUri,
            @RequestParam(value = SsoConstant.CLIENT_ID) String clientId,
            HttpServletRequest request) throws UnsupportedEncodingException {
        String tgt = tgtManager.get(request);
        // 服务端不存在登录凭证，重定向到登录页面
        if (!StrUtil.isBlank(tgt)) {
            return goLoginPage(redirectUri, clientId, request);
        }
        // 服务端存在登录凭证，重定向到目标页面
        return generateCodeAndRedirect(tgt, clientId, redirectUri);
    }

    /**
     * 登录提交
     *
     * @param redirectUri
     * @param clientId
     * @param account
     * @param password
     * @param request
     * @param response
     * @return
     */
    @RequestMapping(method = RequestMethod.POST)
    public String login(
            @RequestParam(value = SsoConstant.REDIRECT_URI) String redirectUri,
            @RequestParam(value = SsoConstant.CLIENT_ID) String clientId,
            @RequestParam String account,
            @RequestParam String password,
            HttpServletRequest request, HttpServletResponse response) throws UnsupportedEncodingException {

        // 验证客户端信息
        boolean appIsExist = appManager.validate(clientId);
        if (!appIsExist) {
            return goLoginPage(redirectUri, clientId, request);
        }
        // 验证用户信息(result是用户ID)
        User user = userManager.validate(account, password);
        if (user == null) {
            return goLoginPage(redirectUri, clientId, request);
        }
        String tgt = tgtManager.getOrCreate(user.getId(), request, response);
        return generateCodeAndRedirect(tgt, clientId, redirectUri);
    }


    /**
     * 设置request的redirectUri和clientId参数，跳转到登录页
     *
     * @param redirectUri
     * @param request
     * @return
     */
    private String goLoginPage(String redirectUri, String clientId, HttpServletRequest request) {
        request.setAttribute(SsoConstant.REDIRECT_URI, redirectUri);
        request.setAttribute(SsoConstant.CLIENT_ID, clientId);
        return "/login";
    }

    /**
     * 生成授权码code并重定向
     *
     * @param tgt
     * @param clientId
     * @param redirectUri
     * @return
     */
    private String generateCodeAndRedirect(String tgt, String clientId, String redirectUri) throws UnsupportedEncodingException {
        String code = codeManager.create(tgt, clientId);
        return "redirect:" + authRedirectUri(redirectUri, code);
    }

    /**
     * 授权码拼接到回调URL
     *
     * @param redirectUri
     * @param code
     * @return
     */
    private String authRedirectUri(String redirectUri, String code) throws UnsupportedEncodingException {
        StringBuilder sbf = new StringBuilder(redirectUri);
        if (redirectUri.indexOf("?") > -1) {
            sbf.append("&");
        } else {
            sbf.append("?");
        }
        sbf.append(SsoConstant.AUTH_CODE).append("=").append(code);
        return URLDecoder.decode(sbf.toString(), "utf-8");
    }
}

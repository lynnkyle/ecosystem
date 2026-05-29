package com.example.sso.controller;


import com.example.sso.constant.SsoConstant;
import com.example.sso.manager.AbstractTicketGrantingTicketManager;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * SSO单点登出控制器
 */
@Controller
@RequestMapping("/sso/logout")
public class SsoLogoutController {
    @Resource
    private AbstractTicketGrantingTicketManager tgtManager;

    /**
     * 登出
     *
     * @param redirectUri
     * @param request
     * @param response
     * @return
     */
    @RequestMapping(method = RequestMethod.GET)
    public String logout(@RequestParam(value = SsoConstant.REDIRECT_URI) String redirectUri,
                         HttpServletRequest request, HttpServletResponse response) {
        tgtManager.invalidate(request, response);
        return "redirect:" + redirectUri;
    }
}

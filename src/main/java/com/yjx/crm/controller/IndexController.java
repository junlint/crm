package com.yjx.crm.controller;

import com.yjx.crm.base.BaseController;
import com.yjx.crm.service.UserService;
import com.yjx.crm.utils.LoginUserUtil;
import com.yjx.crm.vo.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import javax.servlet.http.HttpServletRequest;

@Controller
public class IndexController extends BaseController {


    @Autowired
    private UserService userService;

    /**
     * 系统登录页
     * @return
     */
    @RequestMapping("index")
    public String index() {
        return "index";
    }

    // 系统界面欢迎页
    @RequestMapping("welcome")
    public String welcome() {
        return "welcome";
    }

    /**
     * 后端管理主页面
     * @return
     */
    @RequestMapping("main")
    public String main(HttpServletRequest request) {
        Integer userId= LoginUserUtil.releaseUserIdFromCookie(request);
        User user=userService.selectByPrimaryKey(userId);
        request.getSession().setAttribute("user",user);
        return "main";
    }
}
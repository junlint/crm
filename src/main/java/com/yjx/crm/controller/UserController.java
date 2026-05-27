package com.yjx.crm.controller;

import com.yjx.crm.base.BaseController;
import com.yjx.crm.base.ResultInfo;
import com.yjx.crm.exceptions.ParamsException;
import com.yjx.crm.model.UserModel;
import com.yjx.crm.service.UserService;
import com.yjx.crm.utils.LoginUserUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;


@Controller
@RequestMapping("/user")
public class UserController extends BaseController {
    @Autowired
    private UserService userService;


    @PostMapping("login")
    @ResponseBody
    public ResultInfo userLogin(String userName,String userPwd)
    {
        ResultInfo resultInfo = new ResultInfo();
        //通过try—-catch捕获service层抛出的异常
        try{
            UserModel userModel=userService.userLogin(userName,userPwd);
            resultInfo.setResult(userModel);
        }catch(ParamsException e){
            e.printStackTrace();
            //设置状态码和提示信息
            resultInfo.setCode(e.getCode());
            resultInfo.setMsg(e.getMsg());
        }catch(Exception e){
            e.printStackTrace();
            resultInfo.setCode(500);
            resultInfo.setMsg("操作失败！");
        }
        return resultInfo;
    }


    /**
     * 修改密码
     * 通过形参接收前端传递的参数（原始密码、新密码、确认密码）
     * 通过request对象，获取设置在cookie中的用户ID
     * 使用Service层修改密码的功能，得到ResultInfo对象
     * 返回ResultInfo对象
     */
    @PostMapping("updatePwd")
    @ResponseBody
    public ResultInfo updateUserPassword(HttpServletRequest request,
                                         String oldPassword,
                                         String newPassword,
                                         String repeatPassword) {
        // 创建ResultInfo对象，获取结果
        ResultInfo resultInfo = new ResultInfo();
        // 获取cookie中的userId
        Integer userId = LoginUserUtil.releaseUserIdFromCookie(request);
        // 调用service层的修改密码方法
        userService.updatePassword(userId, oldPassword, newPassword, repeatPassword);
        return resultInfo;
    }

    /**
     * 进入修改密码的页面
     * @return
     */
    @RequestMapping("toPasswordPage")
    public String toPasswordPage(){
        return "user/password";
    }
}

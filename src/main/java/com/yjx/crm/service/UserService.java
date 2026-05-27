package com.yjx.crm.service;

import com.yjx.crm.base.BaseService;
import com.yjx.crm.mapper.UserMapper;
import com.yjx.crm.model.UserModel;
import com.yjx.crm.utils.AssertUtil;
import com.yjx.crm.utils.Md5Util;
import com.yjx.crm.vo.User;
import com.yjx.crm.utils.UserIDBase64;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

/**
 * 用户服务类
 */
@Service
public class UserService extends BaseService<User, Integer> {

    @Resource
    private UserMapper userMapper;

    /**
     * 用户登录
     *
     * @param userName 用户名
     * @param userPwd  用户密码
     * @return 用户模型信息
     */
    public UserModel userLogin(String userName, String userPwd) {
        // 1. 验证参数
        checkLoginParams(userName, userPwd);

        // 2. 根据用户名，查询用户对象
        User user = userMapper.queryUserByUserName(userName);

        // 3. 判断用户是否存在（用户对象为空，记录不存在，方法结束）
        AssertUtil.isTrue(null == user, "用户不存在或已注销！");

        // 4. 用户对象不为空（用户存在，校验密码。密码不正确，方法结束）
        checkLoginPwd(userPwd, user.getUserPwd());

        // 5. 密码正确（用户登录成功，返回用户的相关信息）
        return buildUserInfo(user);
    }

    /**
     * 构建返回的用户信息
     *
     * @param user 用户对象
     * @return 用户模型
     */
    private UserModel buildUserInfo(User user) {
        UserModel userModel = new UserModel();

        // 设置用户信息
        userModel.setUserIdStr(UserIDBase64.encoderUserID(user.getId()));
        userModel.setUserName(user.getUserName());
        userModel.setTrueName(user.getTrueName());

        return userModel;
    }

    /**
     * 验证登录密码
     *
     * @param userPwd 前台传递的密码
     * @param upwd    数据库中查询到的密码
     */
    private void checkLoginPwd(String userPwd, String upwd) {
        // 数据库中的密码是经过加密的，将前台传递的密码先加密，再与数据库中的密码作比较
        userPwd = Md5Util.encode(userPwd);

        // 比较密码
        AssertUtil.isTrue(!userPwd.equals(upwd), "用户密码不正确！");
    }

    /**
     * 验证用户登录参数
     *
     * @param userName 用户名
     * @param userPwd  用户密码
     */
    private void checkLoginParams(String userName, String userPwd) {
        // 判断用户姓名不能为空
        AssertUtil.isTrue(StringUtils.isBlank(userName), "用户姓名不能为空！");

        // 判断用户密码不能为空
        AssertUtil.isTrue(StringUtils.isBlank(userPwd), "用户密码不能为空！");
    }


    /**
     * 1.接收四个参数（用户ID、原始密码、新密码、确认密码）
     * 2.通过用户ID查询用户记录，返回用户对象
     * 3.参数校验
     *    - 待更新用户记录是否存在（用户对象是否为空）
     *    - 判断该加密信息是否为空
     *    - 判断该密钥是否正确（查询的用户对象中的用户密码是否与原始密码一致）
     *    - 判断新密钥是否为空
     *    - 判断新密码是否与原始密码一致（不允许新密码与原始密码相同）
     *    - 判断确认密码是否为空
     *    - 判断确认密码是否与新密码一致
     * 4.设置用户的新密码
     *    - 需要将新密码通过指定算法进行加密（md5加密）
     * 5.执行更新操作，判断受影响的行数
     */
    @Transactional(propagation = Propagation.REQUIRED)
    public void updatePassword(Integer userId, String oldPwd, String newPwd, String repeatPwd) {
        // 1.通过用户ID查询用户记录，返回用户对象
        User user = userMapper.selectByPrimaryKey(userId);
        // 2.判断用户记录是否存在
        AssertUtil.isTrue(user == null, "待更新用户记录不存在！");
        // 3.参数校验
        checkPasswordParams(user, oldPwd, newPwd, repeatPwd);
        // 4.设置用户的新密码
        user.setUserPwd(Md5Util.encode(newPwd));
        // 5.执行更新操作，判断受影响的行数
        AssertUtil.isTrue(userMapper.updateByPrimaryKeySelective(user) < 1, "用户修改密码失败！");
    }

    /**
     * 待更新用户记录是否存在（用户对象是否为空）
     * 判断该加密信息是否为空
     * 判断该密钥是否正确（查询的用户对象中的用户密码是否与原始密码一致）
     * 判断新密钥是否为空
     * 判断新密码是否与原始密码一致（不允许新密码与原始密码相同）
     * 判断确认密码是否为空
     * 判断确认密码是否与新密码一致
     *
     * @param user      用户对象
     * @param oldPwd    原始密码
     * @param newPwd    新密码
     * @param repeatPwd 确认密码
     */
    public void checkPasswordParams(User user, String oldPwd, String newPwd, String repeatPwd) {
        // user对象非空验证
        AssertUtil.isTrue(null == user, "用户未登录或不存在！");
        // 判断原始密码是否为空
        AssertUtil.isTrue(StringUtils.isBlank(oldPwd), "原始密码不能为空！");
        // 判断原始密码是否正确（查询的用户对象中的用户密码是否与原始密码一致）
        AssertUtil.isTrue(!user.getUserPwd().equals(Md5Util.encode(oldPwd)), "原始密码不正确！");

        // 判断新密码是否为空
        AssertUtil.isTrue(StringUtils.isBlank(newPwd), "新密码不能为空！");
        // 判断新密码是否与原始密码一致
        AssertUtil.isTrue(oldPwd.equals(newPwd), "新密码不能与原始密码一致！");
        // 判断确认密码是否与新密码一致
        AssertUtil.isTrue(!newPwd.equals(repeatPwd), "确认密码与新密码不一致！");
    }
}
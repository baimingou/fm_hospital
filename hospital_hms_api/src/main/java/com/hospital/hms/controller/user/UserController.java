package com.hospital.hms.controller.user;
import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.json.JSONUtil;
import com.hospital.hms.common.CommonResult;
import com.hospital.hms.controller.form.LoginForm;
import com.hospital.hms.controller.form.UpdateUserPasswordForm;
import com.hospital.hms.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
    Oauthor zms
   Ocreate 2025- 0509-下午12:41
*/
@RestController
@RequestMapping("/user")
@Tag(name = "UserController", description = "用户管理接口")
@Slf4j
public class UserController {
        @Autowired
    UserService userService;
     @PostMapping("/login")
     @Operation(summary = "用户登录")
   public CommonResult userlogin(@Valid @RequestBody LoginForm loginForm){
            HashMap hashMap = JSONUtil.parse(loginForm).toBean(HashMap.class);
         Map<String, Object> map = BeanUtil.beanToMap(loginForm);
         Integer userId = userService.userlogin(hashMap);
            CommonResult result=CommonResult.ok();
            //登录成功
            if (userId!=null){
                // 登录成功，设置 token 并返回给客户端
                StpUtil.login(userId); // 使用 Sa-Token 生成登录凭证并保存到 Redis
                // 获取生成的 token 和 tokenName
                String token = StpUtil.getTokenValue();
                String tokenName = StpUtil.getTokenName();
                // 查询该用户的权限信息集合
                Set<String> privileges = userService.selectUserPrivileges(userId);
                result.put("result", "登录成功");
                result.put("permissions", privileges);
                result.put("token", token);
                result.put("tokenName", tokenName);
                log.info("User logged in: userId={}, token={}, tokenName={}", userId, token, tokenName);
            } else {
                // 登录失败，返回相应的信息
                result.put(CommonResult.RETURN_RESULT, "登录失败");
            }
            return result;
   }

   @GetMapping("/logout")
   @SaCheckLogin  //检查登录状态
   @Operation(summary = "退出登录")
public CommonResult logout(){
       //删除reids中的Token信息
       StpUtil.logout();
       return CommonResult.ok();
   }


   @PostMapping("/updatePassword")
   @SaCheckLogin
    @Operation(summary ="修改密码" )
    public CommonResult updatePassword(@Valid @RequestBody UpdateUserPasswordForm form){
            //获取用户登录的token
         int userId = StpUtil.getLoginIdAsInt();
         //获取用户输入的密码
       Map map = BeanUtil.beanToMap(form);

       map.put("userId",userId);
       int row = userService.updateUserPassword(map);
       return CommonResult.ok().put(CommonResult.RETURN_RESULT,row);

   }


}

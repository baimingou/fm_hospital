package com.hospital.wx.controller.PatientUser;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.map.MapUtil;
import com.hospital.wx.Service.PatientUserService;
import com.hospital.wx.common.CommonResult;
import com.hospital.wx.controller.form.LoginOrRegisterForm;
import com.hospital.wx.exception.WxErrorCode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;

/**
 * Oauthor zms
 * Ocreate 2025- 0519-下午9:42
 */
@RestController
@RequestMapping("/patient/user")
@Tag(name = "PatientUserController",description = "患者登录注册接口")
@Slf4j
public class PatientUserController {

 @Autowired
 PatientUserService patientUserService;

 @PostMapping("/loginOrRegister")
  @Operation(summary = "患者登录或注册")
 public CommonResult loginOrRegister(@RequestBody @Valid LoginOrRegisterForm form){

  try {
   Map<String, Object> map = patientUserService.loginOrRegister(form.getCode(), form.getNickname(), form.getPhoto(), form.getSex());
   String msg = MapUtil.getStr(map, "msg");
   Integer id = MapUtil.getInt(map, "id");
   //登录失败
   if (msg==null||id==null) {
    return CommonResult.failed(WxErrorCode.LOGIN_OR_REGISTER_FAILED);
   }
//登录成功
   //获取taken
   StpUtil.login(id);
   String tokenValue = StpUtil.getTokenValue();
   return CommonResult.ok(msg).put(CommonResult.RETURN_TOKEN,tokenValue);
  } catch (Exception e) {
   // 记录异常日志
   log.error("登录或注册过程中发生异常", e);
   // 返回通用错误响应，给前端提示
   return CommonResult.failed(WxErrorCode.LOGIN_OR_REGISTER_FAILED);
  }

 }

 @GetMapping("/selectUserInfo")
 @Operation(summary = "查询患者信息")
 public CommonResult selectUserInfo() {
  int userId = StpUtil.getLoginIdAsInt();
  HashMap map = patientUserService.selectUserInfoById(userId);
  return CommonResult.ok().put(CommonResult.RETURN_RESULT, map);
 }
}

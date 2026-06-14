package com.hospital.wx.controller.PatientRegister;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.map.MapUtil;
import com.hospital.common.utils.PageUtils;
import com.hospital.wx.Service.MedicalDeptService;
import com.hospital.wx.Service.MedicalRegistrationService;
import com.hospital.wx.common.CommonResult;
import com.hospital.wx.controller.form.mobile.*;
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
 * Ocreate 2025- 0524-下午4:08
 */
@RestController
@RequestMapping("/patient/registration")
@Tag(name = "PatientRegisterController",description = "患者挂号模块")
@Slf4j

public class PatientRegisterController {

    @Autowired
    MedicalRegistrationService medicalRegistrationServic;

    @RequestMapping("/checkRegisterCondition")
    @SaCheckLogin
    @Operation(summary = "门诊挂号查看接口")
    public CommonResult SelectMedicalRegisyer(@RequestBody @Valid CheckRegisterConditionForm form) {
        try {
            int userId = StpUtil.getLoginIdAsInt();
            form.setUserId(userId);
            Map param = BeanUtil.beanToMap(form);
            String result = medicalRegistrationServic.checkRegisterCondition(param);
            return CommonResult.ok().put(CommonResult.RETURN_RESULT, result);
        } catch (Exception e) {
            // 记录异常日志，便于排查问题
            log.error("检查挂号条件时出错，form: {}", form, e);
            // 返回失败信息
            return CommonResult.failed(WxErrorCode.CHECK_REGISTER_CONDITION_FAILED);
        }

    }
    @PostMapping("/registerMedicalAppointment")
    @SaCheckLogin
    @Operation(summary = "患者挂号")
    public CommonResult registerMedicalAppointment(@RequestBody @Valid PatientRegistrationAppointmentForm form) {
        try {
            int userId = StpUtil.getLoginIdAsInt();
            Map param = BeanUtil.beanToMap(form);
            param.put("userId", userId);
            HashMap result = medicalRegistrationServic.registerMedicalAppointment(param);
            return CommonResult.ok(result != null ? result : new HashMap<>());
        } catch (Exception e) {
            log.error("预约挂号时出错，form: {}", form, e);
            return CommonResult.failed(WxErrorCode.REGISTER_MEDICAL_APPOINTMENT_FAILED);
        }
    }


    @PostMapping("/selectPaymentResult")
    @SaCheckLogin
    @Operation(summary = "查询患者支付结果")
    public CommonResult searchPaymentResult(@RequestBody @Valid SelectPaymentResultForm form) {
        boolean bool = medicalRegistrationServic.searchPaymentResult(form.getOutTradeNo());
        return CommonResult.ok().put(CommonResult.RETURN_RESULT, bool);
    }


    @PostMapping("/selectRegistrationByPage")
    @SaCheckLogin
    @Operation(summary = "查询挂号订单")
    public CommonResult selectRegistrationByPage(@RequestBody @Valid SelectRegistrationByPageForm form) {
        try {
            // 获取当前用户ID
            int userId = StpUtil.getLoginIdAsInt();
            form.setUserId(userId);
            Map param = BeanUtil.beanToMap(form);
            param.put("start", (form.getPage() - 1) * form.getLength());
            PageUtils pageUtils = medicalRegistrationServic.selectRegistrationByPage(param);
            return CommonResult.ok().put("result", pageUtils);
        } catch (Exception e) {
            // 记录异常日志
            log.error("查询挂号信息时出错，form: {}", form, e);
            // 返回通用失败信息
            return CommonResult.failed(WxErrorCode.REGISTRATION_QUERY_FAILED);
        }
    }

    @PostMapping("/selectRegistrationInfo")
    @SaCheckLogin
    @Operation(summary = "订单详细信息")
    public CommonResult selectRegistrationInfo(@RequestBody @Valid SelectRegistrationInfoForm form) {
        try {
            int userId = StpUtil.getLoginIdAsInt();
            form.setUserId(userId);
            Map param = BeanUtil.beanToMap(form);
            HashMap map = medicalRegistrationServic.selectRegistrationInfo(param);
            return CommonResult.ok(map);
        } catch (Exception e) {
            // 记录异常日志
            log.error("查询挂号详情时出错，form: {}", form, e);
            return CommonResult.failed(WxErrorCode.REGISTRATION_DETAIL_QUERY_FAILED);
        }
    }
}

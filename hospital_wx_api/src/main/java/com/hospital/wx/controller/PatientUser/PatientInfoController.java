package com.hospital.wx.controller.PatientUser;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONUtil;
import com.hospital.wx.Service.PatientInfoService;
import com.hospital.wx.common.CommonResult;
import com.hospital.wx.controller.form.InsertPatientUserInfoForm;
import com.hospital.wx.controller.form.UpdatePatientUserInfoForm;
import com.hospital.wx.exception.WxErrorCode;
import com.hospital.wx.pojo.PatientUserInfo;
import com.tencentcloudapi.mrs.v20200910.models.PatientInfo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.checkerframework.checker.units.qual.C;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;

/**
 * Oauthor zms
 * Ocreate 2025- 0520-上午11:19
 */

@RestController
@RequestMapping("/patient/user/info")
@Tag(name = "PatientInfoController", description = "患者详细信息记录接口")
@Slf4j
public class PatientInfoController {

    @Autowired
    PatientInfoService patientInfoService;

    @PostMapping("/insert")
    @SaCheckLogin
    @Operation(summary = "就诊信息保存卡")
    public CommonResult InsertPatientInfo(@RequestBody @Valid InsertPatientUserInfoForm form) {
        try {
            PatientUserInfo patientUserInfo = BeanUtil.toBean(form, PatientUserInfo.class);
//        利用taken获取当前用户的Id
            int userId = StpUtil.getLoginIdAsInt();
            patientUserInfo.setUserId(userId);
//        随机生成患者的id号
            patientUserInfo.setUuid(IdUtil.simpleUUID());

            String json = JSONUtil.parseArray(form.getMedicalHistory()).toString();
            patientUserInfo.setMedicalHistory(json);

//       插入人脸信息，默认为flash
            patientUserInfo.setExistFaceModel(false);
            patientInfoService.InsertPatientInfo(patientUserInfo);
            return CommonResult.ok();
        } catch (Exception e) {
            log.error("保存就诊卡失败", e);
            return CommonResult.failed(WxErrorCode.SAVE_PATIENT_INFO_FAILED);
        }
    }

    @GetMapping("/selectPatientUserInfoByUserId")
    @SaCheckLogin
    @Operation(summary = "诊卡信息查询接口开发")
    public CommonResult selectPatientUserInfoByUserId() {
        try {
            // 基于 token 获得 userId
            int userId = StpUtil.getLoginIdAsInt();

            // 查询患者信息
            HashMap<String, Object> map = patientInfoService.selectPatientUserInfoByuserId(userId);

            // 判断查询结果是否为空
            if (MapUtil.isEmpty(map)) {
                return CommonResult.ok(CommonResult.failed(WxErrorCode.CARD_INFO_QUERY_FAILED));
            }
            return CommonResult.ok(map);
        } catch (Exception e) {
            // 记录异常日志
            log.error("查询患者信息时出错，userId: {}", StpUtil.getLoginIdAsInt(), e);

            // 返回通用的失败信息
            return CommonResult.failed(WxErrorCode.CARD_INFO_QUERY_FAILED);
        }
    }
    @PostMapping("/update")
    @SaCheckLogin
    @Operation(summary = "诊卡信息更新")
    public CommonResult updatePatientUserInfo(@RequestBody @Valid UpdatePatientUserInfoForm form){
        try {
            PatientUserInfo patientUserIfo = BeanUtil.toBean(form, PatientUserInfo.class);
//        将数组转换为字符串
            String JSON = JSONUtil.parseArray(form.getMedicalHistory()).toString();
            patientUserIfo.setMedicalHistory(JSON);
            //更新操作
        patientInfoService.updatePatientUserInfo(patientUserIfo);
            return CommonResult.ok();
        } catch (Exception e) {
            log.error("更新患者信息错误",e);
            return CommonResult.failed(WxErrorCode. UPDATE_PATIENT_INFO_FAILED);
        }
    }
    @GetMapping("/checkPatientExistsByUserId")
    @SaCheckLogin
    @Operation(summary = "判断患者信息是否存在")
    public  CommonResult SelectPatientInfoById(){
        Boolean b = patientInfoService.SelectPatientUserInfoById();
        if (b!=true){
            return CommonResult.failed(WxErrorCode.USER_EXISTS_QUERY_FAILED);
        }
        return CommonResult.ok().put(CommonResult.RETURN_RESULT,"true");
    }
}
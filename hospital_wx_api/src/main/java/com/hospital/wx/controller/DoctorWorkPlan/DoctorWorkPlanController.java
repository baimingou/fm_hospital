package com.hospital.wx.controller.DoctorWorkPlan;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.hutool.core.bean.BeanUtil;
import com.hospital.wx.Service.DoctorWorkPlanService;
import com.hospital.wx.common.CommonResult;
import com.hospital.wx.controller.form.SelectDoctorWorkPlanInTime;
import com.hospital.wx.controller.form.mobile.SelectCanRegisterInDateRangeForm;
import com.hospital.wx.controller.form.mobile.SelectDoctorShiftDetailsBySubIdAndDateForm;
import com.hospital.wx.controller.form.mobile.SelectDoctorWorkPlanScheduleForm;
import com.hospital.wx.exception.WxErrorCode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * Oauthor zms
 * Ocreate 2025- 0523-下午10:22
 */
@RestController
@RequestMapping("/doctor/work/plan")
@Tag(name = "DoctorWorkPlanController",description = "医生门诊信息")
@Slf4j
public class DoctorWorkPlanController {
    @Autowired
    DoctorWorkPlanService doctorWorkPlanService;

    @PostMapping("/selectDoctorScheduleBySubIdAndDate")
    @SaCheckLogin
    @Operation(summary = "查询医生出诊")
    public CommonResult selectDoctprWorkPlan(@RequestBody @Valid SelectCanRegisterInDateRangeForm form) {
        try {
            HashMap map = (HashMap) BeanUtil.beanToMap(form);
            ArrayList<HashMap> hashMaps = doctorWorkPlanService.SelectDoctorWorkPlanByDataAndDeptSubId(map);
            return CommonResult.ok().put(CommonResult.RETURN_RESULT, hashMaps);
        } catch (Exception e) {
            return CommonResult.failed(WxErrorCode.SHIBAI);
        }
    }
    @PostMapping("/getDoctorShiftDetailsBySubIdAndDate")
    @SaCheckLogin
    @Operation(summary = "查询指定日期的出诊医生")
    public CommonResult getDoctorShiftDetailsBySubIdAndDate(@RequestBody @Valid SelectDoctorShiftDetailsBySubIdAndDateForm form) {
        try {
            Map param = BeanUtil.beanToMap(form);
            ArrayList<HashMap> list = doctorWorkPlanService.getDoctorShiftDetailsBySubIdAndDate(param);
            return CommonResult.ok().put(CommonResult.RETURN_RESULT, list);
        } catch (Exception e) {
            // 记录异常日志，便于排查问题
            log.error("查询医生排班详情信息时出错，form: {}", form, e);
            // 返回失败信息
            return CommonResult.failed(WxErrorCode.DOCTOR_SCHEDULE_QUERY_FAILED);
        }

    }
    @PostMapping("/selectDoctorWorkPlanSchedule")
    @SaCheckLogin
    @Operation(summary = "挂号时段列表展示接口")
    public CommonResult selectDoctorWorkPlanSchedule(@RequestBody @Valid SelectDoctorWorkPlanScheduleForm form) {
        try {
            Map param = BeanUtil.beanToMap(form);
            ArrayList<HashMap> list = doctorWorkPlanService.selectDoctorWorkFromSlot(param);
            return CommonResult.ok().put(CommonResult.RETURN_RESULT, list);
        } catch (Exception e) {
            log.error("查询医生挂号时段信息出错，form: {}", form, e);
            return CommonResult.failed(WxErrorCode.DOCTOR_REGISTRATION_SLOT_QUERY_FAILED);
        }
    }
}

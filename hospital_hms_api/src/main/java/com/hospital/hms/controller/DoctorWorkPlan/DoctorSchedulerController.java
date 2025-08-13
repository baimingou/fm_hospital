package com.hospital.hms.controller.DoctorWorkPlan;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaMode;
import cn.hutool.core.bean.BeanUtil;
import com.hospital.hms.common.CommonResult;
import com.hospital.hms.controller.form.DeleteWorkPlanForm;
import com.hospital.hms.controller.form.SelectDoctorScheduleByDeptSubIdAndDateForm;
import com.hospital.hms.controller.form.SelectScheduleByWorkPlanIdForm;
import com.hospital.hms.controller.form.UpdateDoctorScheduleForm;
import com.hospital.hms.exception.HMSErrorCode;
import com.hospital.hms.service.DoctorWorkPlanScheduleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * Oauthor zms
 * Ocreate 2025- 0521-下午7:46
 */
@RestController
@RequestMapping("doctor/work_plan/schedule")
@Log4j2
@Tag(name = "DoctorSchedulerController",description = "出诊管理接口")
public class DoctorSchedulerController {

    @Autowired
    DoctorWorkPlanScheduleService doctorWorkPlanScheduleService;

    @RequestMapping("/selectDoctorScheduleByDeptSubIdAndDate")
    @Operation(summary = "通过诊室id和日期来查询医生出诊日期")
    @SaCheckPermission(value = {"ROOT", "SCHEDULE:SELECT"}, mode = SaMode.OR)
    public CommonResult selectDoctorScheduleByDeptSubIdAndDate(@RequestBody @Valid SelectDoctorScheduleByDeptSubIdAndDateForm form){

        try {
            Map<String, Object> parm = BeanUtil.beanToMap(form);
            ArrayList<HashMap> hashMaps = doctorWorkPlanScheduleService.selectScheduleByDateAndByDeptSubId(parm);
            return CommonResult.ok().put(CommonResult.RETURN_RESULT,hashMaps);
        } catch (Exception e) {
            return CommonResult.failed(HMSErrorCode.PLAN_NOT_FOUND);
        }
    }
    @Operation(summary = "通过WorkPlanId查询医生出诊排班时出错")
    @PostMapping("/selectScheduleByWorkPlanId")
    @SaCheckPermission(value = {"ROOT", "SCHEDULE:SELECT"}, mode = SaMode.OR)
    public CommonResult selectDoctorByWorkId(@RequestBody @Valid SelectScheduleByWorkPlanIdForm form){
//        Map<String, Object> parm = BeanUtil.beanToMap(form);
        try {
            HashMap map = doctorWorkPlanScheduleService.selectScheduleByWorkPlanId(form.getWorkPlanId());

                return CommonResult.ok().put(CommonResult.RETURN_RESULT,map);

        } catch (Exception e) {
            log.error("查询出错",e);
            return CommonResult.failed(HMSErrorCode.PLAN_NOT_FOUND);
        }
    }

    @Operation(summary = "修改排医生门诊信息")
    @PostMapping("/updateSchedule")
    @SaCheckPermission(value = {"ROOT", "SCHEDULE:UPDATE"}, mode = SaMode.OR)
    public CommonResult UpdateSchedule(@RequestBody @Valid UpdateDoctorScheduleForm form){
        try {
            Map<String, Object> map = BeanUtil.beanToMap(form);
            doctorWorkPlanScheduleService.update(map);
            return CommonResult.ok();
        } catch (Exception e) {
            return CommonResult.failed(HMSErrorCode.PLAN_UPDATE_FAILED);
        }
    }

    @Operation(summary = "删除出诊计划")
    @PostMapping("/deleteWorkPlan")
    @SaCheckLogin
    @SaCheckPermission(value = {"ROOT", "SCHEDULE:DELETE"}, mode = SaMode.OR)
    public CommonResult deleteWorkPlan(@RequestBody @Valid DeleteWorkPlanForm form) {
        try {
            doctorWorkPlanScheduleService.deleteWorkPlan(form.getWorkPlanId());
            return CommonResult.ok();
        } catch (Exception e) {
            log.error("删除医生出诊计划时出错，form: {}", form, e);
            return CommonResult.failed(HMSErrorCode.PLAN_DELETE_FAILED);
        }
    }
}

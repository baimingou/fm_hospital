package com.hospital.hms.controller.DoctorWorkPlan;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaMode;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateRange;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.json.JSONArray;
import com.hospital.hms.common.CommonResult;
import com.hospital.hms.controller.form.InsertWorkPlanForm;
import com.hospital.hms.controller.form.SelectDoctorWorkPlanInTime;
import com.hospital.hms.exception.HMSErrorCode;
import com.hospital.hms.service.DoctorWorkplanService;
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
import java.util.List;
import java.util.Map;

/**
 * Oauthor zms
 * Ocreate 2025- 0520-下午9:22
 */
@RestController
@RequestMapping("/doctor/work/plan")
@Tag(name = "DoctorWorkPlanCortoller",description = "门诊管理接口")
@Log4j2
public class DoctorWorkPlanController {
    @Autowired
    DoctorWorkplanService doctorWorkplanService;

    @Operation(summary = "添加医生出诊计划")
    @PostMapping("/insert")
    @SaCheckPermission(value = {"ROOT","SCHEDULE:INSERT"},mode = SaMode.OR)
    public CommonResult inset(@RequestBody @Valid InsertWorkPlanForm form){
        Map<String, Object> map = BeanUtil.beanToMap(form);
        String flag = doctorWorkplanService.insert(map);
        if (flag.equals("该医生已经有出诊计划了")) {
            return CommonResult.failed(HMSErrorCode.DUPLICATE_PLAN_SAVE);
        }
        return CommonResult.ok().put(CommonResult.RETURN_RESULT,HMSErrorCode.PLAN_SAVE_OK.getMessage());
    }

    @Operation(summary = "出诊计划查询")
    @PostMapping("/selectWorkPlanByTime")
    @SaCheckPermission(value = {"ROOT","SCHEDULE:INSERT"},mode = SaMode.OR)
    public CommonResult selectWorkPlanByTime(@RequestBody @Valid SelectDoctorWorkPlanInTime form){
        try {
        Map<String, Object> param = BeanUtil.beanToMap(form);

        List<String> dateList= generateDateList(form.getStartDate(), form.getEndDate(), false);

        JSONArray  workPlanData= doctorWorkplanService.selectWorkPlanBytime(param, dateList);

        return CommonResult.ok()
                .put(CommonResult.RETURN_RESULT, workPlanData)
                .put("dateList", dateList);
    } catch (Exception e) {
        log.error("查询医生出诊计划时出错，form: {}", form, e);
        return CommonResult.failed(HMSErrorCode.PLAN_QUERY_FAILED);
    }
}

//    @Operation(summary = "医生出诊信息查询")
//    @PostMapping("/selectWorkPlanByTime")
//    @SaCheckPermission(value = {"ROOT","SCHEDULE:INSERT"},mode = SaMode.OR)

    private List<String> generateDateList(String starDte,String endDate,boolean isFormatted){
        DateRange range = DateUtil.range(new DateTime(starDte), new DateTime(endDate), DateField.DAY_OF_MONTH);
        List<String> dateList=new ArrayList<>();
        range.forEach(date->{
            if(isFormatted){
                dateList.add(date.toString("MM月dd日")+"("+date.dayOfWeekEnum().toChinese()+")");
            }else {
                dateList.add(date.toDateStr());
            }
        });
        return dateList;
    }
}

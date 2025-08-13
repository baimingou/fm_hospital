package com.hospital.hms.controller.Medicaldept;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaMode;
import cn.hutool.core.bean.BeanUtil;
import com.hospital.common.utils.PageUtils;
import com.hospital.hms.common.CommonResult;
import com.hospital.hms.controller.form.*;
import com.hospital.hms.pojo.MedicalDept;
import com.hospital.hms.service.MedicalDeptService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Oauthor zms
 * Ocreate 2025- 0512-下午8:15
 */


@RestController
@RequestMapping("/medical/dept")
@Tag(name = "MedicaldeptController", description = "医疗科室管理")
@Slf4j
public class MedicaldeptController {
    @Autowired
    MedicalDeptService medicalDeptService;
    @PostMapping("/selectConditionByPage")
    @Operation(summary = "科室分页查询接口")
    @SaCheckPermission(value = {"ROOT", "MEDICAL_DEPT:SELECT"}, mode = SaMode.OR)
    public CommonResult selectConditionByPage(@RequestBody @Valid  SelectMedicalDeptByPageForm from){
        Map parmn = BeanUtil.beanToMap(from);
        int page=from.getPage();
        int  length=from.getLength();
        int start=(page-1)*length;
        parmn.put("start",start);
        PageUtils pageUtils = medicalDeptService.selectConditionByPage(parmn);
            return CommonResult.ok().put(CommonResult.RETURN_RESULT,pageUtils);
    }


    @PostMapping("/insert")
    @Operation(summary = "科室新增接口")
    @SaCheckPermission(value = {"ROOT", "MEDICAL_DEPT:INSERT"}, mode = SaMode.OR)
    public CommonResult Insert(@RequestBody @Valid InsertMedicalDeptForm from){
        InsertMedicalDeptForm bean = BeanUtil.toBean(from, InsertMedicalDeptForm.class);
        medicalDeptService.InsertMedicalDept(bean);
        return CommonResult.ok();
    }
    @PostMapping("/deleteByIds")
    @Operation(summary = "科室删除接口")
    @SaCheckPermission(value = {"ROOT", "MEDICAL_DEPT:DELETE"}, mode = SaMode.OR)
    public CommonResult deletdept(@RequestBody @Valid DeleteMedicalDeptByIdsForm from){
        medicalDeptService.deleteMedicalDept(from.getIds());
        return CommonResult.ok();
    }
    @PostMapping("/selectById")
    @Operation(summary = "查询修改的科室")
    @SaCheckPermission(value = {"ROOT", "MEDICAL_DEPT:SELECT"}, mode = SaMode.OR)
        public CommonResult SelectById(@RequestBody @Valid SelectMedicalDeptByIdForm from){
        HashMap map = medicalDeptService.selectMedicalDeptById(from.getId());
        return CommonResult.ok(map);
    }
    @PostMapping("/update")
    @Operation(summary = "修改科室")
    @SaCheckPermission(value = {"ROOT", "MEDICAL_DEPT:UPDATE"}, mode = SaMode.OR)
    public CommonResult updateMedicalDeptById(@RequestBody @Valid UpdateMedicalDeptForm form){
        MedicalDept medicalDept = BeanUtil.toBean(form, MedicalDept.class);
        medicalDeptService.updateMedicalDeptById(medicalDept);
        return CommonResult.ok();
    }


    @Operation(summary = "获取所有科室名称和ID")
    @GetMapping("/selectAllDeptNameAndId")
    @SaCheckLogin   /*检查登录状态*/
    public CommonResult selectAllDeptNameAndId(){
        List<HashMap> hashMaps = medicalDeptService.selectDeptAll();
        return CommonResult.ok().put(CommonResult.RETURN_RESULT,hashMaps);
    }

    @Operation(summary = "获取科室门诊信息")
    @GetMapping("/selectDeptAndSub")
    @SaCheckLogin
    public CommonResult searchDeptAndSub() {
        HashMap map = medicalDeptService.selectDeptandSub();
        return CommonResult.ok().put(CommonResult.RETURN_RESULT, map);
    }


}
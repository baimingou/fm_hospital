package com.hospital.hms.controller.Medicaldept;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaMode;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.map.MapUtil;
import com.hospital.common.utils.PageUtils;
import com.hospital.hms.common.CommonResult;
import com.hospital.hms.controller.form.*;
import com.hospital.hms.pojo.MedicalDeptSub;
import com.hospital.hms.service.MedicalDeptSubService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;

/**
 * Oauthor zms
 * Ocreate 2025- 0514-下午12:30
 */

@RestController
@RequestMapping("medical/dept/sub")
@Tag(name = "MedicaldeptSubController", description = "科室诊室")
@Slf4j
public class MedicalDeptSubController {
    @Autowired
    MedicalDeptSubService medicalDeptSubService;
    @PostMapping("/selectConditionByPage")
    @Operation(summary ="诊室分页查询")
    @SaCheckPermission(value = {"ROOT", "MEDICAL_DEPT_SUB:SELECT"}, mode = SaMode.OR)
    public CommonResult selectMedicalDeptSubConditonBypage(@RequestBody @Valid SelectMedicalDeptSubByPageForm form){
        /*将转换为Map数据类型*/
        Map  parm = BeanUtil.beanToMap(form);
        int page=form.getPage();
        int length=form.getLength();
        int start=(page-1)*length;
        parm.put("start",start);
        PageUtils pageUtils = medicalDeptSubService.SelectMeDeSuCondBypage(parm);
        return CommonResult.ok().put(CommonResult.RETURN_RESULT,pageUtils);
    }
    @PostMapping("/insert")
    @Operation(summary ="新增诊室接口")
    @SaCheckPermission(value = {"ROOT", "MEDICAL_DEPT_SUB:INSERT"}, mode = SaMode.OR)
    public CommonResult InsetMedicalDeptSub(@RequestBody @Valid InsertMedicalDeptSubForm form){
        Map map= BeanUtil.beanToMap(form);
        medicalDeptSubService.InsetMeicalDeptSub(map);
        return CommonResult.ok();
    }
    @PostMapping("/selectById")
    @Operation(summary ="单查询诊室接口")
    @SaCheckPermission(value = {"ROOT", "MEDICAL_DEPT_SUB:SELECT"}, mode = SaMode.OR)
    public CommonResult SelectMedicalDeptSubById(@RequestBody @Valid SelectMedicalDeptSubByIdForm form){
        HashMap map = medicalDeptSubService.SelectMedicalDeptById(form.getId());
        return CommonResult.ok(map);
    }
    @PostMapping("/deleteByIds")
    @Operation(summary ="删除诊室接口")
    @SaCheckPermission(value = {"ROOT", "MEDICAL_DEPT_SUB:Delete"}, mode = SaMode.OR)
    public CommonResult DeleteMedicalDeptSubByIds(@RequestBody @Valid DeleteMedicalDeptSubByIdsForm form){
        int i = medicalDeptSubService.DelecteMedicalDept(form.getIds());
        if (i>0){
            return CommonResult.ok();
        }
        return CommonResult.faild(202,"该诊室有医生删除失败");
    }
    @PostMapping("/update")
    @Operation(summary ="修改诊室接口")
    @SaCheckPermission(value = {"ROOT", "MEDICAL_DEPT_SUB:UPDATE"}, mode = SaMode.OR)
        public CommonResult UpdateMedicalDeptSub(@RequestBody @Valid UpdateMedicalDeptSubForm form){
        Map<String, Object> maps = BeanUtil.beanToMap(form);
        medicalDeptSubService.UpdateMedicalDept(maps);
        return CommonResult.ok()        ;
    }

}

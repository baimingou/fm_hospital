package com.hospital.wx.controller.MedicalDept;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.map.MapUtil;
import com.hospital.wx.Service.MedicalDeptService;
import com.hospital.wx.common.CommonResult;
import com.hospital.wx.controller.form.SelectMedicalDeptByIdForm;
import com.hospital.wx.controller.form.SelectMedicalDeptListForm;
import com.hospital.wx.controller.form.SelectMedicalDeptSubListForm;
import com.hospital.wx.pojo.MedicalDept;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * Oauthor zms
 * Ocreate 2025- 0523-下午8:17
 */

@RestController
@RequestMapping("/medical/dept")
@Tag(name = "MedicalDeptController",description = "门诊部门")
@Slf4j
public class MedicalDeptController {
    @Autowired
    MedicalDeptService medicalDeptService;

    @RequestMapping("/selectMedicalDeptList")
    @SaCheckLogin
    @Operation(summary = "查询门诊信息")
    public CommonResult SelectMedicalDept(@RequestBody @Valid SelectMedicalDeptListForm form){

        Map<String, Object> map = BeanUtil.beanToMap(form);
        ArrayList<HashMap> medicalDepts =
                medicalDeptService.SelectMedicalDeptByOutpatient(map);
        return CommonResult.ok().put(CommonResult.RETURN_RESULT,medicalDepts);
    }


}

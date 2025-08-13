package com.hospital.wx.controller.MedicalDeptSub;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.hospital.wx.Service.MedicalDeptService;
import com.hospital.wx.common.CommonResult;
import com.hospital.wx.controller.form.SelectMedicalDeptSubByIdForm;
import com.hospital.wx.controller.form.SelectMedicalDeptSubListForm;
import com.hospital.wx.exception.WxErrorCode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Oauthor zms
 * Ocreate 2025- 0523-下午8:55
 */
@RestController
@RequestMapping("/medical/dept/sub")
@Tag(name = "MedicalDeptSubController",description = "诊室查询")
@Slf4j
public class MedicalDeptSubController {
    @Autowired
    MedicalDeptService medicalDeptService;

    @PostMapping("/selectMedicalDeptSubList")
    @SaCheckLogin
    @Operation(summary = "根据科室ID查询诊室信息")
        public CommonResult selectMedicalDeptSubById(@RequestBody @Valid SelectMedicalDeptSubListForm form){
        try {
            ArrayList<HashMap> hashMaps = medicalDeptService.SelectMedicalDeptSubByid(form.getDeptId());
            return CommonResult.ok().put(CommonResult.RETURN_RESULT,hashMaps);
        } catch (Exception e) {
            return CommonResult.failed(WxErrorCode.SHIBAI);
        }
    }
}

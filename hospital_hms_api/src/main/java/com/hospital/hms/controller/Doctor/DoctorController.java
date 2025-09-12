package com.hospital.hms.controller.Doctor;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaMode;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.json.JSON;
import cn.hutool.json.JSONUtil;
import com.hospital.common.utils.PageUtils;
import com.hospital.hms.common.CommonResult;
import com.hospital.hms.controller.form.*;
import com.hospital.hms.service.DoctorDaoService;
import io.lettuce.core.dynamic.annotation.Param;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.checkerframework.checker.units.qual.A;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Oauthor zms
 * Ocreate 2025- 0514-下午4:45
 */
@RestController
@RequestMapping("/doctor")
@Tag(name = "DoctorController", description = "医生诊室查询")
@Slf4j
public class DoctorController {

    @Autowired
    DoctorDaoService doctorDaoService;

    @PostMapping("/selectConditionByPage")
    @Operation(summary = "医生分页查询")
//    @SaCheckRole("root")
    @SaCheckPermission(value = {"ROOT", "DOCTOR:SELECT"}, mode = SaMode.OR)
    public CommonResult SelectDoctorBypage(@RequestBody @Valid SelectDoctorByPageForm form) {
        Map<String, Object> maps = BeanUtil.beanToMap(form);
        Integer page = form.getPage();
        Integer length = form.getLength();
        Integer start = (page - 1) * length;
        maps.put("start", start);
        PageUtils pageUtils = doctorDaoService.SelectDoctor(maps);
        return CommonResult.ok().put(CommonResult.RETURN_RESULT, pageUtils);
    }

    @PostMapping("/selectDoctorDetailById")
    @Operation(summary = "查询医生详细信息")
    @SaCheckPermission(value = {"ROOT", "DOCTOR:SELECT"}, mode = SaMode.OR)
    public CommonResult selectByInformation(@RequestBody @Valid SelectDoctorByIdForm form) {
        Map map = doctorDaoService.SelectDoctorInformation(form.getId());
        return CommonResult.ok().put("doctor", map);
    }

    @PostMapping("/insert")
    @SaCheckLogin
    @SaCheckPermission(value = {"ROOT", "DOCTOR:INSERT"}, mode = SaMode.OR)
    @Operation(summary = "添加医生信息")
    public CommonResult InsertDoctor(@RequestBody @Valid InsertDoctorForm form) {
        Map<String, Object> map = BeanUtil.beanToMap(form);
        /*将tag数据类型装换为String类型*/
        String tag = JSONUtil.parseArray(form.getTag()).toString();
        map.replace("tag", tag);
//        随机生成医生的uuid
        String uuid = IdUtil.simpleUUID().toUpperCase();
        map.put("uuid", uuid);
        doctorDaoService.InsertDoctor(map);
        return CommonResult.ok();
    }

    @PostMapping("/selectById")
    @SaCheckLogin
    @SaCheckPermission(value = {"ROOT", "DOCTOR:SELECT"}, mode = SaMode.OR)
    @Operation(summary = "查询医生回显信息")
    public CommonResult selectById(@RequestBody @Valid SelectDoctorByIdForm form) {
        Map map = doctorDaoService.SelectDoctorByid(form.getId());
        return CommonResult.ok(map);
    }

    @PostMapping("/update")
    @SaCheckLogin
    @SaCheckPermission(value = {"ROOT", "DOCTOR:UPDATE"}, mode = SaMode.OR)
    @Operation(summary = "修改医生信息")
    public CommonResult UpdateDoctor(@RequestBody @Valid UpdateDoctorForm form) {
        try {
            Map<String, Object> parm = BeanUtil.beanToMap(form);
            /*将tag字符串转换为JSON数组字符串*/
            String tag = JSONUtil.parseArray(parm.get("tag")).toString();
            parm.replace("tag", tag);
            doctorDaoService.updateDoctor(parm);
            return CommonResult.ok();
        } catch (Exception e) {
            e.printStackTrace();
//            return CommonResult.faild(500,"修改失败");
            return CommonResult.faild(500,"修改失败");
        }
    }

    @PostMapping("/deleteDoctorByIds")
    @SaCheckLogin
    @SaCheckPermission(value = {"ROOT", "DOCTOR:DELETE"}, mode = SaMode.OR)
    @Operation(summary = "删除医生信息")
    public CommonResult deleteDoctor(@RequestBody @Valid DeleteDoctorByIdsForm form) {
        try {
            doctorDaoService.DeleteDoctoe(form.getIds());
            return CommonResult.ok();
        } catch (Exception e) {
            e.printStackTrace();
            return CommonResult.faild(500,"更新失败");
        }
    }

    @PostMapping("/updatePhoto")
    @SaCheckLogin
    @SaCheckPermission(value = {"ROOT", "DOCTOR:UPDATE"}, mode = SaMode.OR)
    @Operation(summary = "照片上传")
    public CommonResult UpdatePiture(@Param("file") MultipartFile file, @Param("doctorId") Integer doctorId) {
        doctorDaoService.updatePicture(file, doctorId);
        return CommonResult.ok();
    }

    @Operation(summary = "根据诊室ID查询医生信息")
    @PostMapping("/selectDoctorsBySubId")
    @SaCheckLogin
    public CommonResult selectDoctorsBySubId(@RequestBody @Valid SelectDoctorsBySubIdForm form) {
        try {
            ArrayList<HashMap> result = doctorDaoService.SelectDoctorBySubId(form.getDeptSubId());
            return CommonResult.ok().put(CommonResult.RETURN_RESULT, result);
        } catch (Exception e) {
            // 捕获异常并记录中文日志
            log.error("查询诊室ID为 {} 的医生信息时发生错误", form.getDeptSubId(), e);
            return CommonResult.faild(1003, "基于诊室ID查询医生信息失");
        }
    }
}

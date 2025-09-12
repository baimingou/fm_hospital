package com.hospital.hms.service.Impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONUtil;
import com.hospital.common.exception.GlobalException;
import com.hospital.common.utils.PageUtils;
import com.hospital.hms.dao.DoctorDao;
import com.hospital.hms.dao.MedicalDeptSubDao;
import com.hospital.hms.pojo.Doctor;
import com.hospital.hms.pojo.MedicalDeptSubDoctor;
import com.hospital.hms.service.DoctorDaoService;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Oauthor zms
 * Ocreate 2025- 0514-下午4:39
 */
@Service
public class DoctorDaoServiceImpl implements DoctorDaoService {

    @Value("${minio.endpoint}")
    private String endpoint;
    @Value("${minio.access-key}")
    private String accessKey;
    @Value("${minio.bucket-name}")
    private String bucketName;
    @Value("${minio.secret-key}")
    private String secretKey;
    private static final Logger log = LoggerFactory.getLogger(DoctorDaoServiceImpl.class);
    // 在类中定义常量
    private static final String DOCTOR_FILE_PREFIX = "doctor-";  // 文件名前缀
    private static final String FILE_EXTENSION = ".jpg";  // 文件扩展名
    private static final int MAX_FILE_SIZE = 5 * 1024 * 1024;  // 最大文件上传大小，5MB

    @Autowired
    DoctorDao doctorDao;

    @Autowired
    MedicalDeptSubDao medicalDeptSubDao;
    @Override
    public PageUtils SelectDoctor(Map map) {
        Long l = doctorDao.SelectDoctorCount(map);
        Integer page = MapUtil.getInt(map, "page",1);
        Integer length = MapUtil.getInt(map, "length",10);

        if (l==0){
            return new PageUtils(Collections.emptyList(),l,page,length);
        }
        ArrayList<Map> list = doctorDao.SelectDoctor(map);
        return new PageUtils(list,l,page,length);
    }

    @Override
    public Map SelectDoctorInformation(Integer id) {
        Map map = doctorDao.SelectDoctorInformation(id);

        /*将tag的数据变成JSON类型*/
        map.replace("tag", JSONUtil.parseArray(MapUtil.getStr(map,"tag")));

        // 处理图片URL
        if (map.containsKey("photo") && map.get("photo") != null) {
            String photoPath = MapUtil.getStr(map, "photo");
            // 为图片构建完整URL
            String photoUrl =   photoPath;
            map.replace("photo", photoUrl);
        }
        return map;

    }

    @Override
    @Transactional
    public void InsertDoctor(Map parm) {
        try {
            Doctor doctor = BeanUtil.toBean(parm, Doctor.class);
            doctorDao.InserDoctor(doctor);
            int doctorId=doctor.getId();
            int subId= (int) parm.get("subId");
            MedicalDeptSubDoctor medicalDeptSubDoctor=new MedicalDeptSubDoctor();
            medicalDeptSubDoctor.setDoctorId(doctorId);
            medicalDeptSubDoctor.setDeptSubId(subId);
            medicalDeptSubDao.InsertMedicalDeptSubDoctor(medicalDeptSubDoctor);
        } catch (Exception e) {
//            log.error("Error occurred while inserting doctor and medicalDeptSubDoctor: \", e);
            e.printStackTrace();
           throw e;
        }

    }


    @Override
    public Map SelectDoctorByid(Integer id) {
        Map map = doctorDao.SelectDoctorById(id);
        if (map!=null&&map.containsKey("tag")){
            String tag = (String) map.get("tag");
            if (tag!=null&&!tag.isEmpty()){
                try {
                    JSONArray tag1 = JSONUtil.parseArray(MapUtil.getStr(map, "tag"));
                    map.replace("tag",tag1);
                } catch (Exception e) {
                    log.error("Error parsing tag JSON: ", e);
                }
            }
        }
        return map;
    }

    @Override
    @Transactional
    public void updateDoctor(Map<String, Object> parm) {
        try {
//            先修改医生，在修改关联表
            doctorDao.updateDoctor(parm);
            doctorDao.updateMedicalDeptSubDoctor(parm);
        } catch (Exception e) {
//            捕获异常，记录日，并重新抛出异常
            log.error("Error updating doctor and department information: ", e);
            throw new RuntimeException("Failed to update doctor and department information", e);
        }

    }

    @Override
    public void DeleteDoctoe(Integer[] ids) {
        try {
            doctorDao.DelteMeicalDeptSubDoctor(ids);
            doctorDao.DeleteDouctor(ids);
        } catch (Exception e) {
            e.printStackTrace();;
        }
    }

    @Override
    @Transactional
    public void updatePicture(MultipartFile file, Integer doctorId) {
        try {
            String filename = DOCTOR_FILE_PREFIX + doctorId + FILE_EXTENSION;

            // 使用构建器模式初始化 MinioClient，连接到Minio服务器
            MinioClient minioClient = MinioClient.builder()
                    .endpoint(endpoint)  // Minio服务器地址
                    .credentials(accessKey, secretKey)  // Minio认证的accessKey和secretKey
                    .build();

            // 上传文件到Minio
            /*
             * -1：表示流的大小不确定或不需要提前指定。MinioClient 会通过流的结束来自动判断文件的大小。它在处理不确定大小的文件时非常有用，尤其是当你没有提前知道文件的大小时。
             * */
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucketName)  // 指定存储桶的名称
                            .object("doctor/" + filename)  // 设置存储路径和文件名
                            .stream(file.getInputStream(), -1, MAX_FILE_SIZE)  // 设置上传流、文件长度和最大文件大小，-1
                            .contentType("image/jpeg")  // 设置文件类型为JPEG图片
                            .build()
            );

            // 封装更新图片地址的参数，并更新数据库
            HashMap<String, Object> updateParams = new HashMap<>();
            updateParams.put("id", doctorId);  // 设置医生ID
            updateParams.put("photo", "/doctor/" + filename);  // 设置图片路径
            // 更新数据库中的图片路径信息
            doctorDao.UpdateDoctorPicture(updateParams);
        }catch (Exception e) {
            log.error("照片更新失败",e);
            throw new GlobalException("照片更新失败");
        }
    }

    @Override
    public ArrayList<HashMap> SelectDoctorBySubId(Integer id) {
        return doctorDao.SelectDoctorBySubId(id);
    }
}

package com.hospital.wx.Service.Impl;

import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.NumberUtil;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.hospital.common.utils.PageUtils;
import com.hospital.wx.Dao.*;
import com.hospital.wx.Service.MedicalDeptService;
import com.hospital.wx.Service.MedicalRegistrationService;
import com.hospital.wx.Service.PaymentService;
import com.hospital.wx.exception.WxErrorCode;
import com.hospital.wx.pojo.PatientRegistration;
import com.hospital.wx.utils.Constants;
import io.lettuce.core.dynamic.annotation.Param;
import lombok.extern.log4j.Log4j2;
import org.checkerframework.checker.units.qual.A;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.RedisOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.SessionCallback;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static com.hospital.wx.utils.Constants.REGISTRATION_PAYMENT;
import static com.hospital.wx.utils.Constants.WORK_PLAN_SCHEDULE_KEY;

/**
 * Oauthor zms
 * Ocreate 2025- 0524-下午3:20
 */
@Service
@Log4j2
public class MedicalRegistrationServiceImpl implements MedicalRegistrationService {

    @Autowired
    MedicalRegistrationDao patientRegistrationDao;

    @Autowired
    PatientFaceDao patientFaceDao;

    @Autowired
    PatientInfoDao patientInfoDao;

    @Autowired
    PatientUserDao patientUserDao;
    @Autowired
    RedisTemplate redisTemplate;
    @Autowired
    DoctorWorkPlan doctorWorkPlan;
    @Autowired
    PaymentService paymentService;
    @Override
    public String checkRegisterCondition(Map param) {

        // 获取当前系统时间
        param.put("today", DateUtil.today());

        // 条件1: 检查当天用户是否已经挂号3次以上
        if (isRegistrationLimitReached(param)) {
            return WxErrorCode.DAILY_REGISTRATION_LIMIT_REACHED.getMessage().toString();
        }

        // 条件2: 检查当天是否已经挂过该门诊的号
        if (hasRegisteredForRoom(param)) {
            return WxErrorCode.ROOM_ALREADY_REGISTERED.getMessage().toString();
        }

        // 条件3: 检查是否存在人脸面部数据
        if (!hasFaceModel(param)) {
            return WxErrorCode.FACE_MODEL_NOT_FOUND.getMessage().toString();
        }
        // 条件3: 检查是否存在人脸面部数据
        if (!hasFaceModel(param)) {
            return WxErrorCode.FACE_MODEL_NOT_FOUND.getMessage().toString();
        }

        // 条件4: 检查今日是否存在挂号用户的面部识别记录
        if (!checkFaceAuthRecordForToday(param)) {
            return WxErrorCode.NO_FACE_VERIFICATION_RECORD.getMessage().toString();
        }

        // 所有条件满足
        return WxErrorCode.REGISTRATION_ELIGIBLE.getMessage().toString();
    }


    @Override
    public PageUtils selectRegistrationByPage(Map param) {
        ArrayList list = null;
        long count = patientRegistrationDao.selectRegistrationCount(param);
        if (count > 0) {
            list = patientRegistrationDao.selectRegistrationByPage(param);
        } else {
            list = new ArrayList();
        }
        int page = MapUtil.getInt(param, "page");
        int length = MapUtil.getInt(param, "length");
        PageUtils pageUtils = new PageUtils(list, count, page, length);
        return pageUtils;
    }


    @Override
    @Transactional
    public HashMap registerMedicalAppointment(Map map) {
            //取出workPlanId
        Integer workPlanId = MapUtil.getInt(map, "workPlanId");
        //取出Schedule
        Integer scheduleId = MapUtil.getInt(map, "scheduleId");


//        System.out.println("------------------------------");
//        Set keys = redisTemplate.keys("*");
//        System.out.println(keys);
//        System.out.println("------------------------------");

        //检查挂号时间是否存在redis缓存中
        String key=WORK_PLAN_SCHEDULE_KEY+scheduleId;
        Boolean b = redisTemplate.hasKey(key);
        if (Boolean.FALSE.equals(redisTemplate.hasKey(key)))
//            if (!redisTemplate.hasKey(key))
            {
            return null;
        }
        //占用redis中的挂号名额，基于redis 乐观锁
        if(!checkAndReservScheduleSlot(key)){
            return null;
        }
        try {
            //取出UserId
            Integer userId = MapUtil.getInt(map, "userId");
            //根据UserId查用户信息
            HashMap userMap = patientUserDao.SelectOpenIDFrompatientUser(userId);
            //获取OpenId
            String openId = MapUtil.getStr(userMap, "openId");
            //获取患者就诊卡id
            Integer patientCardId = MapUtil.getInt(userMap, "patientCardId");
            //获取支付金额
            String amout = MapUtil.getStr(map, "amount");

            //将金额装换为x100
            int total= NumberUtil.mul(amout,"100").intValue();
            //生成挂号流水号
            String outTradeNo = IdUtil.simpleUUID().toUpperCase();
            /**
             * 创建支付订单
             * outTradeNo：挂号单流水号
             * openId：用户的 openId（微信支付标识）
             * total：金额
             * */
            ObjectNode objectNode = createPaymentOrder(outTradeNo, openId, total);

            /**
             *      在微信支付流程中，prepay_id（预支付交易会话标识）是微信支付服务器生成的一个唯一标识，用于后续支付请求。它的作用如下：
             *      标识一次预支付交易：
             *      这是在商户服务器向微信支付后台请求预支付订单（/v3/pay/transactions/app 或 /v3/pay/transactions/jsapi 等接口）后，微信支付返回的一个 prepay_id，表示该订单已经成功创建。
             *           用于支付请求：
             *           在客户端（App、小程序、H5等）发起支付时，需要带上 prepay_id，微信支付 SDK 才能拉起支付界面，让用户完成付款
             *
             * */
            String prepayId = objectNode.get("prepay_id").textValue();
            // 保存挂号记录
            saveRegistrationRecord(map, patientCardId, outTradeNo, prepayId);

            // 更新医生出诊计划与时段的实际挂号人数
            updateAppointmentCount(workPlanId, scheduleId);

            // 缓存付款信息
            cachePaymentInfo(outTradeNo, workPlanId, scheduleId);

            //返回信息
            return buildPaymentResponse(outTradeNo, objectNode);
        } catch (Exception e) {
            // 记录错误日志，包含异常信息和关键参数
            log.error("微信支付挂号异常， 错误信息: {}", e.getMessage(), e);
            // 回滚医生排班的预约名额
            rollbackScheduleSlot(key);
            throw e;
        }
    }

    @Override
    @Transactional
    public void updatePaymentStatus(Map param) {
        String outTradeNo = MapUtil.getStr(param, "outTradeNo");
        //挂号费支付成功，删除Redis中对应的挂号缓存
        redisTemplate.delete(Constants.REGISTRATION_PAYMENT + outTradeNo);
        //更新挂号单付款状态为已付款（payment_status = 2）
        patientRegistrationDao.updatePaymentStatus(param);
    }


    @Override
    public boolean searchPaymentResult(String outTradeNo) {
        return true;
//        String transactionId = paymentService.searchPaymentResult(outTradeNo);
//        if (transactionId != null) {
//            //更新挂号单为已付款，并且记录transactionId
//            updatePayment(new HashMap() {{
//                put("outTradeNo", outTradeNo);
//                put("transactionId", transactionId);
//                put("paymentStatus", 2);
//            }});
//            return true;
//        } else {
//            return false;
//        }
    }

    @Override
    public HashMap selectRegistrationInfo(Map param) {
        return patientRegistrationDao.selectRegistrationInfo(param);
    }
    /*
     * 构建返回值
     * */
    private HashMap<String, String> buildPaymentResponse(String outTradeNo, ObjectNode objectNode) {
        return new HashMap<>(Map.of(
                "outTradeNo", outTradeNo,
                "prepayId", objectNode.get("prepay_id").asText(),
                "timeStamp", objectNode.get("timeStamp").asText(),
                "nonceStr", objectNode.get("nonceStr").asText(),
                "package", objectNode.get("package").asText(),
                "signType", objectNode.get("signType").asText(),
                "paySign", objectNode.get("paySign").asText()
        ));
    }


    //占用redis中的挂号名额,基于Redis,乐观锁
    private boolean checkAndReservScheduleSlot(String key) {
        //使用Redis事务执行操作
        Object execute = redisTemplate.execute(new SessionCallback() {
            @Override
            public Object execute(RedisOperations operations)
                    throws DataAccessException {
                //监听指定的键
                operations.watch(key);
                //获取Redis哈希结构中的所有键值对
                Map entry = operations.opsForHash().entries(key);

                //获取最大预约数量 默认值为0
                Integer maximum = MapUtil.getInt(entry, "maximum", 0);

                              maximum   =3;
                //获取当前的预约数量(默认值为0)
                Integer num = MapUtil.getInt(entry, "num", 0);
                //如果已预约数量大于最大的预约数量就返回为null

                if (num >= maximum) {
                    //关闭监听
                    operations.unwatch();
                    return null;
                }
//              开启Redis事务
                operations.multi();
                //在哈希表中将num的值加1
                operations.opsForHash().increment(key, "num", 1l);

                //提交事务
                return operations.exec();
            }
        });
        return execute !=null;
    }
    /**
     * 创建支付订单
     *
     */
    private ObjectNode createPaymentOrder(String outTradeNo, String openId, int total) {
        //测试代码调用mockCreatePaymentOrder，实际开发调用createPaymentOrder
        return paymentService.mockCreatePaymentOrder(outTradeNo, openId, total, "挂号费", "notifyUrl", null);
//          return paymentService.createPaymentOrder(outTradeNo,openId,total,"挂号费","notifyUrl", null);
    }

    /**
     * 保存挂号记录
     */
    private void saveRegistrationRecord(Map<String, Object> param, int patientCardId, String outTradeNo, String prepayId) {
        PatientRegistration entity = new PatientRegistration();
        // 设置排班计划 ID（医院的工作计划 ID）
        entity.setWorkPlanId(MapUtil.getInt(param, "workPlanId"));
        // 设置医生的排班 ID（医生当天的排班记录）
        entity.setDoctorScheduleId(MapUtil.getInt(param, "scheduleId"));
        // 绑定患者就诊卡 ID（唯一标识患者）
        entity.setPatientCardId(patientCardId);
        // 设置医生 ID
        entity.setDoctorId(MapUtil.getInt(param, "doctorId"));
        // 设置诊室 ID
        entity.setDeptSubId(MapUtil.getInt(param, "deptSubId"));
        // 设置挂号日期（格式如 YYYY-MM-DD）
        entity.setDate(MapUtil.getStr(param, "date"));
        // 设置预约时间段（slot 表示时间段编号）
        entity.setSlot(MapUtil.getInt(param, "slot"));
        // 设置挂号费用（转换为 BigDecimal 类型）
        entity.setAmount(new BigDecimal(MapUtil.getStr(param, "amount")));
        //挂号单流水号（UUID）
        entity.setOutTradeNo(outTradeNo);
        //微信付款单预支付ID，prepay_id 用于后续支付确认
        entity.setPrepayId(prepayId);
        // 将挂号信息插入数据库
       patientRegistrationDao.Insert(entity);
    }


    /**
     * 更新出诊计划与时段的实际挂号人数
     */


    private void updateAppointmentCount(int workPlanId, int scheduleId) {
        doctorWorkPlan.UpdateDoctorNumById(Map.of("id", workPlanId, "n", 1));
        doctorWorkPlan.UpdateWorkScheduleByid(Map.of("id", scheduleId, "n", 1));
    }

    /**
     * 缓存付款信息
     */
    private void cachePaymentInfo(String outTradeNo, int workPlanId, int scheduleId) {
        String redisKey =REGISTRATION_PAYMENT+ outTradeNo;
        redisTemplate.opsForHash().putAll(redisKey, Map.of(
                "workPlanId", workPlanId,
                "scheduleId", scheduleId,
                "outTradeNo", outTradeNo
        ));
//        实际开发
        redisTemplate.expireAt(redisKey, new DateTime().offset(DateField.MINUTE, 6));
//        //测试代码
//        redisTemplate.expireAt(redisKey, new DateTime().offset(DateField.MINUTE, 1));

    }

    /**
     * 事务失败时回滚 Redis 挂号名额
     */
    private void rollbackScheduleSlot(String key) {
        if (Boolean.TRUE.equals(redisTemplate.hasKey(key))) {
            redisTemplate.opsForHash().increment(key, "num", -1);
        }
    }

    // 条件1: 检查当天用户是否已经挂号3次以上
    private boolean isRegistrationLimitReached(Map<String, Object> param) {
        long count = patientRegistrationDao.SelectMedicalRegistrationByIdAndDate(param);
        return count >= 3;
    }

    // 条件2: 检查当天是否已经挂过该门诊的号
    private boolean hasRegisteredForRoom(Map<String, Object> param) {
        Integer id = patientRegistrationDao.hasRisterdTody(param);
        return id != null;
    }

    // 条件3: 检查是否存在人脸面部数据
    private boolean hasFaceModel(Map<String, Object> param) {
        int userId = MapUtil.getInt(param, "userId");
        Boolean bool = patientInfoDao.existsFaceModel(userId);
        return bool != null && bool;
    }
    // 条件4: 检查今日是否存在挂号用户的面部识别记录
    private boolean checkFaceAuthRecordForToday(Map<String, Object> param) {
        Integer i = patientFaceDao.checkFaceAuthForToday(param);
        if (i==null){
            return false;
        }
        return true;
    }
}

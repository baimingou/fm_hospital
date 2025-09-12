package com.hospital.hms.service.Impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.map.MapUtil;
import com.hospital.hms.controller.form.DoctorScheduleSlotVO;
import com.hospital.hms.dao.DoctorWorkPlanDao;
import com.hospital.hms.dao.DoctorWorkPlanScheduleDao;
import com.hospital.hms.exception.GlobalException;
import com.hospital.hms.exception.HMSErrorCode;
import com.hospital.hms.pojo.DoctorWorkPlan;
import com.hospital.hms.pojo.DoctorWorkPlanSchedule;
import com.hospital.hms.service.DoctorWorkPlanScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

import static java.util.Collections.nCopies;

/**
 * Oauthor zms
 * Ocreate 2025- 0520-下午9:54
 */
@Service
public class DoctorWorkPlanScheduleServiceImpl implements DoctorWorkPlanScheduleService {
    private String WORK_PLAN_SCHEDULE_KEY = "work_plan_schedule_";


    /**
     * 定义一个不可变的时间段映射，表示医生出诊的时间段
     * 时段 1: 08:00
     * 时段 2: 08:30
     * ...
     */
    //Map.ofEntries() 确保了整个 Map 结构不可变（不能添加、删除元素）
    //使用AbstractMap.SimpleEntry保证数据不会被改变
    private static final Map<String, String> APPOINTMENT_SLOT = Map.ofEntries(
            new AbstractMap.SimpleEntry<>("1", "08:00"),
            new AbstractMap.SimpleEntry<>("2", "08:30"),
            new AbstractMap.SimpleEntry<>("3", "09:00"),
            new AbstractMap.SimpleEntry<>("4", "09:30"),
            new AbstractMap.SimpleEntry<>("5", "10:00"),
            new AbstractMap.SimpleEntry<>("6", "10:30"),
            new AbstractMap.SimpleEntry<>("7", "11:00"),
            new AbstractMap.SimpleEntry<>("8", "11:30"),
            new AbstractMap.SimpleEntry<>("9", "13:00"),
            new AbstractMap.SimpleEntry<>("10", "13:30"),
            new AbstractMap.SimpleEntry<>("11", "14:00"),
            new AbstractMap.SimpleEntry<>("12", "14:30"),
            new AbstractMap.SimpleEntry<>("13", "15:00"),
            new AbstractMap.SimpleEntry<>("14", "15:30"),
            new AbstractMap.SimpleEntry<>("15", "16:00")
    );



    @Autowired
    private DoctorWorkPlanScheduleDao doctorWorkPlanScheduleDao;
    @Autowired
    RedisTemplate redisTemplate;
    @Autowired
    private DoctorWorkPlanDao doctorWorkPlanDao;
    public void insertDoctorWOrkPlanSchedule(ArrayList<DoctorWorkPlanSchedule> list) {
        for (DoctorWorkPlanSchedule entity:list) {
            doctorWorkPlanScheduleDao.insert(entity);
        }
    }
    @Override
    public void insert(ArrayList<DoctorWorkPlanSchedule> list) {
       insertDoctorWOrkPlanSchedule(list);
        //避免患者端挂号出现超售的现象，将诊计划保存到redis中
        addScheduleCacheToRedis(list);
    }



    @Override
    public ArrayList<HashMap> selectScheduleByDateAndByDeptSubId(Map map) {
        ArrayList<HashMap> list = doctorWorkPlanScheduleDao.selectScheduleByDateAndByDeptSubId(map);
/*[
  {
    "doctorId": 88,
    "slot": 4,
    "maximum": 3,
    "num": 0,
    "date": "2025-02-18",
    "scheduleId": 584,
    ... // 其他医生和排班相关信息
  },
  {
    "doctorId": 99,
    "slot": 3,
    "maximum": 4,
    "num": 1,
    "date": "2025-02-18",
    "scheduleId": 590,
    ... // 其他医生和排班相关信息
  }
  // 更多记录...
]*/
        //以医生的id做为HashMap的key值来存储键值
        LinkedHashMap<Integer,HashMap> doctorMap = new LinkedHashMap<>();
        for (HashMap param:list){
           int  slot = MapUtil.getInt(param, "slot");
            int doctorId = MapUtil.getInt(param, "doctorId");


//            获取医生记录
            //如果doctOrMap中没有doctorId作为键就创建，执行重写方法，如果有就不执行重写方法
            //doctor就是获取以doctorId为键值的HashMap对象

            HashMap doctor = doctorMap.computeIfAbsent(doctorId, new Function<Integer, HashMap>() {
                @Override
                public HashMap apply(Integer k) {
                    HashMap newDoctor = new HashMap<>(param);  //将list中的键值对赋值给newDoctor

                    //创建一个15个都是falsh的列表并以slot为key放进newDoctor
                    newDoctor.put("slot", new ArrayList<Boolean>(Collections.nCopies(15, false)));
                    return newDoctor;
                }
            });

//            doctorMap = {
//                    医生ID1: {
//                doctorId: 医生ID1,
//                        其他医生信息...,
//                slot: [false, false, false, ..., false]  // 15个元素的布尔数组
//            },
//            医生ID2: {
//                doctorId: 医生ID2,
//                        其他医生信息...,
//                slot: [false, false, false, ..., false]  // 15个元素的布尔数组
//            },
//    ...
//}

            //修改slot的值  引用类型会直接修改doctorMap中的值
            ArrayList<Boolean> slotList= (ArrayList<Boolean>) doctor.get("slot");
            if (slot>=1&&slot<=15){
                slotList.set(slot-1,true);
            }
        }
//        返回HashMap的键值不需要key
            return new ArrayList<>(doctorMap.values());
}

    @Override
    public HashMap selectScheduleByWorkPlanId(int workPlanId) {
        ArrayList<HashMap> list = doctorWorkPlanScheduleDao.selectScheduleByWorkPlanId(workPlanId);
        /*
      list 结构如下：
    * [
        {"date":"2025-02-18","num":0,"slot":4,"doctorId":88,"maximum":3,"scheduleId":584},
        {"date":"2025-02-18","num":0,"slot":5,"doctorId":88,"maximum":3,"scheduleId":587},
        {"date":"2025-02-18","num":0,"slot":6,"doctorId":88,"maximum":3,"scheduleId":588}
      ]
     *
    * */
        //如果为空返回一个空的链表
        if (list==null) {
            return new HashMap();
        }
        ArrayList<HashMap> newlist=new ArrayList<>();

        HashMap<Object, Object> endmap = new HashMap<>();

        for (HashMap map:list){
            HashMap slots=new HashMap();
            //取出doctorId
            Integer doctorId = MapUtil.getInt(map, "doctorId");
            //取出maximum
            Integer maximum = MapUtil.getInt(map, "maximum");
            Integer scheduleId = MapUtil.getInt(map, "scheduleId");
            Integer num = MapUtil.getInt(map, "num");
            Integer slot = MapUtil.getInt(map, "slot");
            slots.put("num",num);
            slots.put("slot",slot);
            slots.put("scheduleId",scheduleId);
            newlist.add(slots);
            if (endmap.isEmpty())
            endmap.put("doctorId",doctorId);
            endmap.put("maximum",maximum);
        }
        if (!newlist.isEmpty()) {
            endmap.put("slots", newlist);
        }
            return endmap;
    }

    @Override
    public void update(Map<String, Object> map) {
//        ArrayList<DoctorWorkPlanSchedule> doctorWorkPlanSchedules = insertOrDeleteSchedule(map);
        ArrayList<DoctorWorkPlanSchedule> addlist = insertOrDeleteSchedule(map);

        //将添加的时段存入Redis
        addScheduleCacheToRedis(addlist);

    }

    @Override
    @Transactional
    public void deleteWorkPlan(int workPlanId) {
        //查询该出诊计划实际挂号人数
        Integer num = Math.toIntExact(doctorWorkPlanDao.selectByDoctorWorkPlanNum(workPlanId));
        if (num == null || num > 0) {
            throw new GlobalException(HMSErrorCode.REGISTRATION_EXISTS.getMessage().toString());
        }
        //1.删除出诊计划对应的时段
            doctorWorkPlanScheduleDao.deleteDoctorWorkPlanScheduleByworkPlanId(workPlanId);
        //2.删除出诊计划数据
        doctorWorkPlanDao.DeleteDoctorWorkPlanById(workPlanId);
    }

@Override
public void deleteByWorkPlanId(int workPlanId) {
    ArrayList<HashMap> list = doctorWorkPlanScheduleDao.selectScheduleByWorkPlanId(workPlanId);
    List<String> keys = new ArrayList<>();

    // 提取所有缓存 key
    list.forEach(one -> {
        int scheduleId = MapUtil.getInt(one, "scheduleId");
        String key = WORK_PLAN_SCHEDULE_KEY + scheduleId;
        keys.add(key);
    });
    // 删除时段记录信息
    doctorWorkPlanScheduleDao.deleteDoctorWorkPlanScheduleByworkPlanId(workPlanId);
    // 批量删除 redis 缓存中的数据
    if (!keys.isEmpty()) {
        redisTemplate.delete(keys);
    }
}

    @Transactional
        public ArrayList<DoctorWorkPlanSchedule> insertOrDeleteSchedule(Map map){

        //获取workPlanId
            Integer workPlandId= MapUtil.getInt(map, "workPlanId");
            //更新门诊人数
            doctorWorkPlanDao.UpateMaxmimum(map);
            //将待处理的事件列表放入集合
            ArrayList<DoctorScheduleSlotVO> list = (ArrayList<DoctorScheduleSlotVO>) map.get("slots");

            //存放添加时间段
            ArrayList<DoctorWorkPlanSchedule> addlist=new ArrayList<>();
            //存放删除的时间段
            ArrayList<Integer> deletelist = new ArrayList<>();
            for (DoctorScheduleSlotVO l:list){
               if (l.getOperate().equals("delete")){
                   deletelist.add(l.getScheduleId());
               }
               else {
                   DoctorWorkPlanSchedule add = BeanUtil.toBean(l, DoctorWorkPlanSchedule.class);
                   add.setWorkPlanId(workPlandId);
                   addlist.add(add);
               }
            }
            //判断删除时段是否有元素
         if (!deletelist.isEmpty()){
//
             long sum = doctorWorkPlanScheduleDao.selectScheduleByNum(deletelist);
             if (sum==0) {
                 doctorWorkPlanScheduleDao.DeleteScheduleSolt(deletelist);

                 // 删除 Redis 上的时间段缓存
                deletelist.forEach(scheduleId -> redisTemplate.delete(WORK_PLAN_SCHEDULE_KEY + scheduleId));
             }
             else {
                 throw new GlobalException("该时间段已经有门诊的用户");
             }
         }

         //添加时段
            insertDoctorWOrkPlanSchedule(addlist);
         return addlist;
        }


private void addScheduleCacheToRedis(ArrayList<DoctorWorkPlanSchedule> list) {
        // 如果list为空，直接返回
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        //获取WorkPlanId
        int workPlanId = list.get(0).getWorkPlanId();
        // 查询数据库记录，避免在循环中多次查询数据库
        ArrayList<HashMap> scheduleList = doctorWorkPlanScheduleDao.selectScheduleByWorkPlanId(workPlanId);
        if (CollectionUtils.isEmpty(scheduleList)) {
            return; // 如果查询结果为空，直接返回
        }
        // 遍历查询结果并缓存到 Redis
        for (HashMap schedule : scheduleList) {
            cacheScheduleToRedis(schedule);
        }
    }
    private void cacheScheduleToRedis(HashMap schedule) {
        // 从map中获取必要的数据
        int id = MapUtil.getInt(schedule, "scheduleId");
        int slot = MapUtil.getInt(schedule, "slot");
        String date = MapUtil.getStr(schedule, "date");
        // 定义缓存记录的Key
        String key = WORK_PLAN_SCHEDULE_KEY + id;
        // 将出诊时间段缓存到Redis
        redisTemplate.opsForHash().putAll(key, schedule);       //使用redis中Hash数据类型将schedule对象全部存入redis中

        // 获取时间段对应的起始时间
        String time = APPOINTMENT_SLOT.get(String.valueOf(slot));

        //当系统时间达到挂号时间就自动过期
        setCacheExpiration(key, date, time);
    }

    private void setCacheExpiration(String key, String date, String time) {
        // 解析出诊时间，设置缓存过期时间
        Date expirationTime = DateUtil.parse(date + " " + time);
        redisTemplate.expireAt(key, expirationTime);

    }
}
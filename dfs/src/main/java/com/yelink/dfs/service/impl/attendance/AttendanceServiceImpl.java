package com.yelink.dfs.service.impl.attendance;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.common.UserAuthenService;
import com.yelink.dfs.constant.attendance.AttendanceRecordEnum;
import com.yelink.dfs.constant.attendance.SupplementaryEnum;
import com.yelink.dfs.entity.attendance.AttendanceEntity;
import com.yelink.dfs.entity.attendance.AttendanceRecordEntity;
import com.yelink.dfs.entity.attendance.dto.AttendanceCheckDTO;
import com.yelink.dfs.entity.attendance.dto.AttendanceCheckExitTodayDTO;
import com.yelink.dfs.entity.attendance.dto.AttendanceDownDTO;
import com.yelink.dfs.entity.attendance.dto.AttendanceQrCodeInfoDTO;
import com.yelink.dfs.entity.attendance.dto.AttendanceScanUserDTO;
import com.yelink.dfs.entity.attendance.dto.AttendanceSupplementaryAdminDTO;
import com.yelink.dfs.entity.attendance.vo.AttendanceCheckDetailVO;
import com.yelink.dfs.entity.attendance.vo.AttendanceCheckVO;
import com.yelink.dfs.entity.attendance.vo.AttendanceRecordVO;
import com.yelink.dfs.entity.attendance.vo.AttendanceScanWorkOrderVO;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.dto.WorkOrderBasicUnitQueryDTO;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.mapper.attendance.AttendanceMapper;
import com.yelink.dfs.service.attendance.AttendanceRecordService;
import com.yelink.dfs.service.attendance.AttendanceService;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.model.WorkCenterService;
import com.yelink.dfs.service.order.WorkOrderBasicUnitRelationService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.model.WorkCenterTypeEnum;
import com.yelink.dfscommon.entity.dfs.WorkCenterEntity;
import com.yelink.dfscommon.utils.DateUtil;
import jodd.util.StringUtil;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;


/**
 * @author idea
 */
@Service
public class AttendanceServiceImpl extends ServiceImpl<AttendanceMapper, AttendanceEntity> implements AttendanceService  {

    @Resource
    private SysUserService sysUserService;
    @Resource
    private AttendanceRecordService attendanceRecordService;
    @Resource
    private DictService dictService;
    @Resource
    private WorkOrderService workOrderService;
    @Resource
    private WorkCenterService workCenterService;
    @Resource
    private MaterialService materialService;
    @Resource
    protected UserAuthenService userAuthenService;
    @Resource
    protected WorkOrderBasicUnitRelationService workOrderBasicUnitRelationService;

    @Resource
    private RedissonClient redissonClient;

    private static final String SUBMIT_UP_LOCK = "SUBMIT_UP_LOCK_%s_%s";
    private static final String SUBMIT_DOWN_LOCK = "SUBMIT_DOWN_LOCK_%s";

    private Integer getUserId() {
        SysUserEntity user = sysUserService.lambdaQuery().eq(SysUserEntity::getUsername, userAuthenService.getUsername()).one();
        if(user == null) {
            throw new ResponseException("未检测到用户信息");
        }
        return user.getId();
    }
    private String getUsername(Integer userId) {
        SysUserEntity user = sysUserService.selectById(userId);
        if(user == null) {
            throw new ResponseException("不存在id=" + userId + "的用户");
        }
        return user.getUsername();
    }
    @Override
    public List<AttendanceScanWorkOrderVO> scanQrCode(AttendanceQrCodeInfoDTO dto) {

        List<WorkOrderEntity> workOrders = getInvestmentWorkOrders(dto.getWorkCenterType(), dto.getRelateId());
        if(CollectionUtil.isEmpty(workOrders)) {
            throw new ResponseException("未找到正在投产的工单，请联系管理员");
        }

        // 查物料名称
        List<MaterialEntity> materials = materialService.getMaterialsByCodes(workOrders.stream().map(WorkOrderEntity::getMaterialCode).collect(Collectors.toList()));
        Map<String, MaterialEntity> materialCodeMap = materials.stream().collect(Collectors.toMap(MaterialEntity::getCode, Function.identity()));
        // 返回上机界面
        return workOrders.stream().map(workOrderEntity -> {
            AttendanceScanWorkOrderVO r = BeanUtil.copyProperties(workOrderEntity, AttendanceScanWorkOrderVO.class);
            r.setMaterialName(Optional.ofNullable(materialCodeMap.get(workOrderEntity.getMaterialCode())).map(MaterialEntity::getName).orElse(null));
            return r;
        }).collect(Collectors.toList());
    }

    @Override
    public AttendanceCheckVO check() {
        List<AttendanceRecordVO> noDownRecord = attendanceRecordService.getNoDownRecord(getUserId());
        // 没有未打卡记录，直接上机
        if(CollectionUtil.isEmpty(noDownRecord)) {
            return AttendanceCheckVO.builder().attendanceRecordEnum(AttendanceRecordEnum.UP).build();
        }
        // 查日期
        List<AttendanceRecordVO> todayRecords = noDownRecord.stream()
                .filter(attendance -> Objects.equals(getRecordDate(new Date()), attendance.getRecordDate()))
                .collect(Collectors.toList());
        if(CollectionUtil.isNotEmpty(todayRecords)) {
            // 先下今天的
            return buildAttendanceCheckVO(todayRecords, AttendanceRecordEnum.DOWN);
        }else {
            // 其余的全是补卡
            return buildAttendanceCheckVO(noDownRecord, AttendanceRecordEnum.SUPPLEMENTARY);
        }
    }

    private AttendanceCheckVO buildAttendanceCheckVO(List<AttendanceRecordVO> records,AttendanceRecordEnum attendanceRecordEnum) {
        AttendanceRecordVO record = records.get(0);
        WorkOrderEntity workOrder = workOrderService.getSimpleWorkOrderByNumber(record.getWorkOrderNumber());
        AttendanceCheckDetailVO attendanceCheckDetail = BeanUtil.copyProperties(workOrder, AttendanceCheckDetailVO.class);
        attendanceCheckDetail.setAttendanceRecordId(record.getId());
        attendanceCheckDetail.setStartTime(record.getStartRecordTime());

        return AttendanceCheckVO.builder()
                .attendanceRecordEnum(attendanceRecordEnum)
                .supplementaryNum(records.size())
                .checkDetail(attendanceCheckDetail)
                .build();
    }

    /**
     * 获取正在投产的工单列表
     * @param workCenterType 工作中心类型
     * @param relateId 生生产资源id
     * @return 工单列表
     */
    private List<WorkOrderEntity> getInvestmentWorkOrders(String workCenterType, Integer relateId) {
        WorkCenterTypeEnum workCenterEnum = WorkCenterTypeEnum.getByCode(workCenterType);
        if(workCenterEnum == null) {
            throw new ResponseException("二维码的工作中心类型有误，请联系管理员");
        }
        List<WorkOrderEntity> workOrders;
        // 获取正在投产的工单
        switch (workCenterEnum) {
            case LINE:
                workOrders = workOrderService.getRunningWorkOrderByLineIds(relateId.toString());
                break;

            case TEAM:
                workOrders = workOrderService.simpleList(
                        workOrderBasicUnitRelationService.queryWorkOrderNumbers(
                                WorkOrderBasicUnitQueryDTO.buildTeam(Collections.singletonList(relateId), true)
                        )
                );
                break;

            case DEVICE:
                workOrders = workOrderService.simpleList(
                        workOrderBasicUnitRelationService.queryWorkOrderNumbers(
                                WorkOrderBasicUnitQueryDTO.buildDevice(Collections.singletonList(relateId), true)
                        )
                );
                break;

            default:
                workOrders = Collections.emptyList();
        }
        return workOrders;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AttendanceRecordVO submitUp(AttendanceCheckDTO dto, boolean scanUser) {
        // 扫码枪 扫用户时, userId 从入参中获取; 否则从token中获取
        if(!scanUser) {
            dto.setUserId(getUserId());
        }
        if(dto.getUserId() == null) {
            throw new ResponseException("没有用户信息");
        }
        RLock lock = redissonClient.getLock(String.format(SUBMIT_UP_LOCK, dto.getUserId(), dto.getWorkOrderNumber()));
        try {
            int waitTime = 1;
            int leaseTime = 120;
            if (lock.tryLock(waitTime, leaseTime, TimeUnit.SECONDS)) {
                return innerSubmitUp(dto);
            }else {
                throw new ResponseException("操作频繁，请稍后再试");
            }
        } catch (Exception e) {
            throw new ResponseException(e.getMessage());
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    private AttendanceRecordVO innerSubmitUp(AttendanceCheckDTO dto) {
        String submitter = getUsername(dto.getUserId());
        Date recordTime = new Date();
        // 获取工单
        WorkOrderEntity workOrder = workOrderService.getSimpleWorkOrderByNumber(dto.getWorkOrderNumber());
        // 查工作中心
        WorkCenterEntity workCenter = workCenterService.getById(workOrder.getWorkCenterId());
        if(workCenter == null) {
            throw new ResponseException("数据错误，未找到id = " + workOrder.getWorkCenterId() + "的工作中心实例");
        }
        // 关联的id
        Integer relateId = getRelateId(workOrder, workCenter);
        // 获取当日考勤信息
        Date recordDate = getRecordDate(recordTime);
        AttendanceEntity attendance = getAttendance(dto.getUserId(), dto.getWorkOrderNumber(), recordDate);

        // 没有则插入一条新的当日考勤
        if(attendance == null) {
            attendance = AttendanceEntity.builder()
                    .userId(dto.getUserId())
                    .workOrderNumber(dto.getWorkOrderNumber())
                    .workCenterType(workCenter.getType())
                    .relateId(relateId)
                    .recordDate(recordDate)
                    .createTime(recordTime)
                    .createBy(submitter)
                    .createBy(submitter)
                    .updateTime(recordTime)
                    .build();
            save(attendance);

        }else {
            // 先校验是否有未下机的记录
            long count = attendanceRecordService.count((Wrappers.lambdaQuery(AttendanceRecordEntity.class)
                    .eq(AttendanceRecordEntity::getAttendanceId, attendance.getId())
                    .isNull(AttendanceRecordEntity::getEndRecordTime)
            ));
            if(count > 0) {
                throw new ResponseException("该工单当日存在未下机打卡记录, 请先下机");
            }
        }
        // 当日 & 非同一张工单 & 未下机记录 => 自动下机
        List<AttendanceEntity> otherAttendances = list(Wrappers.lambdaQuery(AttendanceEntity.class)
                .eq(AttendanceEntity::getRecordDate, recordDate)
                .eq(AttendanceEntity::getUserId, dto.getUserId())
                .ne(AttendanceEntity::getId, attendance.getId())
        );
        if(CollectionUtil.isNotEmpty(otherAttendances)) {
            List<AttendanceRecordEntity> otherRecords = attendanceRecordService.list((Wrappers.lambdaQuery(AttendanceRecordEntity.class)
                    .in(AttendanceRecordEntity::getAttendanceId, otherAttendances.stream().map(AttendanceEntity::getId).collect(Collectors.toList())))
                    .isNull(AttendanceRecordEntity::getEndRecordTime)
            );
            otherRecords.forEach(e -> recordDown(e, recordTime, userAuthenService.getUsername()));
        }
        // 插入考勤记录
        AttendanceRecordEntity attendanceRecord = AttendanceRecordEntity.builder()
                .attendanceId(attendance.getId())
                .startRecordTime(recordTime)
                .createTime(recordTime)
                .createBy(submitter)
                .updateBy(submitter)
                .updateTime(recordTime)
                .fid(dto.getFid())
                .build();
        attendanceRecordService.save(attendanceRecord);
        return coverRecord(attendanceRecord);
    }

    private Integer getRelateId(WorkOrderEntity workOrder, WorkCenterEntity workCenter) {
        Integer relateId = null;
        WorkCenterTypeEnum workCenterEnum = WorkCenterTypeEnum.getByCode(workCenter.getType());
        if (workCenterEnum == WorkCenterTypeEnum.LINE) {
            relateId = workOrder.getLineId();
        }
        return relateId;
    }


    private AttendanceEntity getAttendance(Integer userId, String workOrderNumber, Date recordDate) {
        if(userId == null || workOrderNumber == null || recordDate == null) {
            return null;
        }
        return getOne(Wrappers.lambdaQuery(AttendanceEntity.class)
                .eq(AttendanceEntity::getUserId, userId)
                .eq(AttendanceEntity::getWorkOrderNumber, workOrderNumber)
                // 这里需要根据首班的时间获取记录时间， 避免有跨天的误差
                .eq(AttendanceEntity::getRecordDate, recordDate)
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AttendanceRecordVO submitDown(AttendanceDownDTO dto) {
        RLock lock = redissonClient.getLock(String.format(SUBMIT_DOWN_LOCK, dto.getAttendanceRecordId()));
        try {
            int waitTime = 1;
            int leaseTime = 120;
            if (lock.tryLock(waitTime, leaseTime, TimeUnit.SECONDS)) {
                return innerSubmitDown(dto);
            }else {
                throw new ResponseException("操作频繁，请稍后再试");
            }
        } catch (Exception e) {
            throw new ResponseException(e.getMessage());
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }

    }

    private AttendanceRecordVO innerSubmitDown(AttendanceDownDTO dto) {
        Date recordTime = new Date();
        // 获取当日考勤信息
        AttendanceRecordEntity record = attendanceRecordService.getById(dto.getAttendanceRecordId());
        if(record == null) {
            throw new ResponseException("打卡记录不存在");
        }
        if(!Objects.equals(getRecordDate(record.getStartRecordTime()), getRecordDate(recordTime))) {
            throw new ResponseException("错误，上班时间与下班时间不在同一天");
        }
        return recordDown(record, recordTime, userAuthenService.getUsername());
    }


    @Override
    public AttendanceRecordVO supplementaryDown(AttendanceDownDTO dto) {
        AttendanceRecordEntity record = attendanceRecordService.getById(dto.getAttendanceRecordId());
        if(record == null) {
            throw new ResponseException("打卡记录不存在");
        }
        if(!Objects.equals(getRecordDate(record.getStartRecordTime()), getRecordDate(dto.getEndRecordTime()))) {
            throw new ResponseException("补卡点与填写的日期需在同一天");
        }
        record.setSupplementaryEnum(SupplementaryEnum.DOWN.name());
        record.setSupplementaryBy(userAuthenService.getUsername());
        return recordDown(record, dto.getEndRecordTime(), userAuthenService.getUsername());
    }

    @Override
    public AttendanceRecordVO scanDown(AttendanceScanUserDTO dto) {
        // 当日最新的一条，下班
        List<AttendanceRecordVO> noDownRecord = attendanceRecordService.getNoDownRecord(dto.getUserId());
        List<AttendanceRecordVO> todayRecords = noDownRecord.stream()
                .filter(attendance -> Objects.equals(getRecordDate(new Date()), attendance.getRecordDate()))
                .collect(Collectors.toList());
        if(CollectionUtil.isEmpty(todayRecords)) {
            throw new ResponseException("当日没有需要下机的记录");
        }
        AttendanceRecordEntity lastRecord = attendanceRecordService.getById(todayRecords.get(0).getId());

        return recordDown(lastRecord, new Date(), getUsername(dto.getUserId()));
    }

    private AttendanceRecordVO recordDown(AttendanceRecordEntity attendanceRecord, Date recordTime, String submitter) {

        long timeDelta = recordTime.getTime() - attendanceRecord.getStartRecordTime().getTime();
        if(timeDelta < 0) {
            throw new ResponseException("上机时间需要在下机时间之前");
        }
        // 记录时长
        attendanceRecord.setDuration(timeDelta);
        // 记录结束时间
        attendanceRecord.setEndRecordTime(recordTime);
        attendanceRecord.setUpdateBy(submitter);
        attendanceRecord.setUpdateTime(new Date());
        attendanceRecordService.updateById(attendanceRecord);
        return coverRecord(attendanceRecord);
    }
    private AttendanceRecordVO coverRecord(AttendanceRecordEntity attendanceRecord) {
        AttendanceRecordVO r = BeanUtil.copyProperties(attendanceRecord, AttendanceRecordVO.class);
        AttendanceEntity attendance = getById(r.getAttendanceId());
        SysUserEntity user = sysUserService.selectById(attendance.getUserId());
        r.setUserId(user.getId());
        r.setUserName(user.getUsername());
        r.setNickName(user.getNickname());
        return r;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitSupplementary(AttendanceSupplementaryAdminDTO dto) {

        if(dto.getUserId() == null && StringUtil.isEmpty(dto.getTempUserName())) {
            throw new ResponseException("请填写用户id或临时工姓名");
        }
        if(dto.getUserId() != null) {
            dto.setTempUserName(null);
        }
        if(dto.getStartRecordTime().after(dto.getEndRecordTime())) {
            throw new ResponseException("上机时间需要在下机时间之前");
        }
        // 获取日考勤信息
        Date recordDate = getRecordDate(dto.getStartRecordTime());
        AttendanceEntity attendance = getAttendance(dto.getUserId(), dto.getWorkOrderNumber(), recordDate);
        // 临时工因为名字可能重复，直接加一条新的即可
        if(attendance == null) {
            // 获取工单
            WorkOrderEntity workOrder = workOrderService.getSimpleWorkOrderByNumber(dto.getWorkOrderNumber());
            if(workOrder == null) {
                throw new ResponseException("未找到[生效/投产/挂起/完成]状态的此工单");
            }
            // 查工作中心
            WorkCenterEntity workCenter = workCenterService.getById(workOrder.getWorkCenterId());
            if(workCenter == null) {
                throw new ResponseException("该工单对应的工作中心不存在");
            }
            // 关联的id
            Integer relateId = getRelateId(workOrder, workCenter);
            attendance = AttendanceEntity.builder()
                    .userId(dto.getUserId())
                    .workOrderNumber(dto.getWorkOrderNumber())
                    .workCenterType(workCenter.getType())
                    .relateId(relateId)
                    .recordDate(recordDate)
                    .tempUserName(dto.getTempUserName())
                    .createTime(new Date())
                    .createBy(userAuthenService.getUsername())
                    .updateTime(new Date())
                    .updateBy(userAuthenService.getUsername())
                    .build();
            save(attendance);
        }else {
            // 当日的考勤记录
            List<AttendanceRecordEntity> attendanceRecords = attendanceRecordService.list((Wrappers.lambdaQuery(AttendanceRecordEntity.class)
                    .eq(AttendanceRecordEntity::getAttendanceId, attendance.getId())
                    .isNotNull(AttendanceRecordEntity::getEndRecordTime)
            ));
            // 判断是否有交集
            attendanceRecords.forEach(record -> {
                if(DateUtil.isInterSection(
                        record.getStartRecordTime(), record.getEndRecordTime(),
                        dto.getStartRecordTime(), dto.getEndRecordTime()
                )) {
                    throw new ResponseException("存在时间交集: 该用户在"
                            + DateUtil.format(record.getStartRecordTime(), DateUtil.DATETIME_FORMAT_MIN_WITHOUT_SECOND)
                            + "~"
                            + DateUtil.format(record.getEndRecordTime(), DateUtil.DATETIME_FORMAT_MIN_WITHOUT_SECOND)
                            + "已有打卡记录"
                    );
                }
            });
        }
        // 插入考勤记录
        attendanceRecordService.save(AttendanceRecordEntity.builder()
                .attendanceId(attendance.getId())
                .startRecordTime(dto.getStartRecordTime())
                .endRecordTime(dto.getEndRecordTime())
                .duration(dto.getEndRecordTime().getTime() - dto.getStartRecordTime().getTime())
                .supplementaryEnum(SupplementaryEnum.ALL.name())
                .supplementaryBy(userAuthenService.getUsername())
                .createTime(new Date())
                .createBy(userAuthenService.getUsername())
                .updateTime(new Date())
                .updateBy(userAuthenService.getUsername())
                .build()
        );
    }

    /**
     * 获取记录日期： (首班时间 - 1h)的那天
     * eg: 首班时间为8:00,
     *  2023-03-29, 打卡时间为7:30 -> 此时打卡的记录日期还是为 2023-03-29, 而不是2023-03-28
     * @param time 打卡时间
     * @return 记录日期
     */
    private Date getRecordDate(Date time) {
        return dictService.getRecordDate(DateUtil.addHour(time, 1));
    }

    @Override
    public long getAttendanceNum(List<AttendanceEntity> list, Date recordDate) {
        if(CollectionUtil.isEmpty(list)) {
            return 0;
        }
        List<AttendanceEntity> recordAttendances = list.stream().filter(e -> Objects.equals(recordDate, e.getRecordDate())).collect(Collectors.toList());
        // 员工打卡人数（去重）
        long userCount = recordAttendances.stream().map(AttendanceEntity::getUserId).filter(Objects::nonNull).distinct().count();
        // 临时工打卡人数（去重）
        long tempUserCount = recordAttendances.stream().map(AttendanceEntity::getTempUserName).filter(Objects::nonNull).distinct().count();
        return userCount + tempUserCount;
    }

    @Override
    public Integer checkExitToday(AttendanceCheckExitTodayDTO dto) {
        AttendanceEntity attendance = lambdaQuery()
                .eq(AttendanceEntity::getUserId, getUserId())
                .eq(AttendanceEntity::getWorkOrderNumber, dto.getWorkOrderNumber())
                .eq(AttendanceEntity::getRecordDate, getRecordDate(new Date()))
                .last("limit 1")
                .one();
        if(attendance == null) {
            return null;
        }
        AttendanceRecordEntity record = attendanceRecordService.lambdaQuery()
                .eq(AttendanceRecordEntity::getAttendanceId, attendance.getId())
                .isNull(AttendanceRecordEntity::getEndRecordTime)
                .last("limit 1")
                .one();
        return Optional.ofNullable(record).map(AttendanceRecordEntity::getId).orElse(null);
    }
}

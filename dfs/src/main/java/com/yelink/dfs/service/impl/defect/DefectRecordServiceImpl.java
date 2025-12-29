package com.yelink.dfs.service.impl.defect;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.notice.NoticeStateEnum;
import com.yelink.dfs.entity.defect.DefectRecordEntity;
import com.yelink.dfs.entity.defect.DefectRecordPicEntity;
import com.yelink.dfs.entity.defect.DefectSchemeFacilitiesEntity;
import com.yelink.dfs.entity.defect.dto.DefectAppointNoticeDTO;
import com.yelink.dfs.entity.defect.dto.DefectStatementDTO;
import com.yelink.dfs.entity.defect.dto.FacDTO;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.notice.InfoNoticeConfigEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.WorkOrderProcedureRelationEntity;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.mapper.defect.DefectRecordMapper;
import com.yelink.dfs.mapper.order.WorkOrderProcedureRelationMapper;
import com.yelink.dfs.service.defect.BaseTypeService;
import com.yelink.dfs.service.defect.DefectRecordPicService;
import com.yelink.dfs.service.defect.DefectRecordService;
import com.yelink.dfs.service.defect.DefectSchemeFacilitiesService;
import com.yelink.dfs.service.model.FacilitiesService;
import com.yelink.dfs.service.notice.InfoNoticeConfigService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.notice.NoticeTypeEnum;
import com.yelink.dfscommon.dto.dfs.DefectDefineDTO;
import com.yelink.dfscommon.dto.dfs.DefectRecordDTO;
import com.yelink.dfscommon.dto.dfs.NoticeConfigBuilder;
import com.yelink.dfscommon.utils.DateUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import jakarta.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-10-19 10:34
 */
@Service
public class DefectRecordServiceImpl extends ServiceImpl<DefectRecordMapper, DefectRecordEntity> implements DefectRecordService {

    @Resource
    private SysUserService userService;
    @Resource
    private BaseTypeService baseTypeService;
    @Resource
    @Lazy
    private WorkOrderService workOrderService;
    @Resource
    private FacilitiesService facilitiesService;
    @Resource
    private DefectRecordPicService picService;
    @Resource
    private DefectSchemeFacilitiesService schemeFacilitiesService;
    @Resource
    private InfoNoticeConfigService infoNoticeConfigService;
    @Resource
    private WorkOrderProcedureRelationMapper workOrderProcedureRelationMapper;

    private ThreadPoolExecutor threadPool = (ThreadPoolExecutor) Executors.newFixedThreadPool(1);

    @Override
    public void defectAppointNotice(DefectAppointNoticeDTO params) {
        threadPool.execute(() -> {
            try
            {
                defectLocalAppointNotice(params);
            }catch (Exception ex) {
                log.error("具体不良推送失败",ex);
            }
        });

    }

    private void defectLocalAppointNotice(DefectAppointNoticeDTO params) {
        if (params.getDefectNum() <= 0.0) {
            return;
        }
        List<String> noticeTypeList = new ArrayList<>();
        noticeTypeList.add(NoticeTypeEnum.MANUAL_CONCRETE_DEFECT_NOTICE.getCode());
        List<InfoNoticeConfigEntity> noticeConfigList = infoNoticeConfigService.getListByNoticeType(noticeTypeList);
        if (noticeConfigList.isEmpty()) {
            return;
        }

        WorkOrderEntity workOrderEntity = workOrderService.getSimpleWorkOrderByNumber(params.getWorkOrderNumber());
        if (ObjectUtils.isEmpty(workOrderEntity)) {
            return;
        }
        // 工单工序
        LambdaQueryWrapper<WorkOrderProcedureRelationEntity> procedureRelationWrapper  = new LambdaQueryWrapper<>();
        procedureRelationWrapper.eq(WorkOrderProcedureRelationEntity::getWorkOrderNumber, workOrderEntity.getWorkOrderNumber());
        List<WorkOrderProcedureRelationEntity> procedureRelationEntityList = workOrderProcedureRelationMapper.selectList(procedureRelationWrapper);
        String procedureNames = "";
        if (!procedureRelationEntityList.isEmpty()) {
            procedureNames = procedureRelationEntityList.stream().map(WorkOrderProcedureRelationEntity::getCraftProcedureName).collect(Collectors.joining(com.yelink.dfscommon.constant.Constant.SEP));
        }

        // 若配置无启用，则不进行数据推送
        for(InfoNoticeConfigEntity noticeConfig : noticeConfigList) {
            if (NoticeStateEnum.DISABLE.getCode().equals(noticeConfig.getState())) {
                continue;
            }
            NoticeConfigBuilder noticeConfigBuilder = new NoticeConfigBuilder();
            noticeConfigBuilder.setNoticeType(NoticeTypeEnum.MANUAL_CONCRETE_DEFECT_NOTICE.getCode());
            noticeConfigBuilder.setWorkOrderNumber(workOrderEntity.getWorkOrderNumber());
            noticeConfigBuilder.setDefectName(params.getDefectName());
            noticeConfigBuilder.setDefectNum(params.getDefectNum());
            noticeConfigBuilder.setProcedureName(procedureNames);

            infoNoticeConfigService.sendInfoNoticeAppointUsernam(noticeConfigBuilder, Arrays.asList(params.getUserName()));
        }

    }

    @Override
    public Page<DefectRecordEntity> getList(String workOrder, Integer fid, String defectType, String start, String end, Integer current, Integer size) {


        LambdaQueryWrapper<DefectRecordEntity> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(workOrder)) {
            wrapper.eq(DefectRecordEntity::getWorkOrder, workOrder);
        }
        if (fid != null) {
            wrapper.eq(DefectRecordEntity::getFid, fid);
        }
        if (StringUtils.isNotBlank(defectType)) {
            wrapper.eq(DefectRecordEntity::getDefectType, defectType);
        }
        if (StringUtils.isNotBlank(start) && StringUtils.isNotBlank(end)) {
            wrapper.between(DefectRecordEntity::getCreateTime, start, end);
        }
        Page<DefectRecordEntity> page = new Page<>();
        if (current == null || size == null) {
            List<DefectRecordEntity> list = this.list(wrapper);
            page.setRecords(list).setTotal(list.size()).setCurrent(1).setSize(list.size());
        } else {
            page = this.page(new Page<>(current, size), wrapper);
        }
        List<DefectRecordEntity> records = page.getRecords();
        setNameByList(records);
        return page;
    }


    private void setNameByEntity(DefectRecordEntity entity) {
        entity.setDefectTypeName(baseTypeService.getDefectTypeNameByCode(entity.getDefectType()));
        String createBy = entity.getCreateBy();
        String nickname = userService.getNicknameByUsername(createBy);
        entity.setCreateByName(nickname);
    }

    private void setNameByList(List<DefectRecordEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        String[] userList = list.stream().map(DefectRecordEntity::getCreateBy).filter(StringUtils::isNotBlank).distinct().toArray(String[]::new);
        List<SysUserEntity> userEntities = userService.selectByUsernames(userList);
        Map<String, String> map = userEntities.stream()
                .collect(Collectors.toMap(o -> o.getUsername().toLowerCase(), SysUserEntity::getNickname));
        list.forEach(o -> {
            o.setDefectTypeName(baseTypeService.getDefectTypeNameByCode(o.getDefectType()));
            o.setCreateByName(map.get(o.getCreateBy()));
        });
    }

    @Override
    public ArrayList<FacDTO> getFacilities() {
        List<DefectSchemeFacilitiesEntity> list = schemeFacilitiesService.list();
        ArrayList<FacDTO> dtos = new ArrayList<>();
        if (CollectionUtils.isEmpty(list)) {
            return dtos;
        }
        List<Integer> collect = list.stream().map(DefectSchemeFacilitiesEntity::getFid).distinct().collect(Collectors.toList());
        List<FacilitiesEntity> facilitiesEntities = facilitiesService.listByIds(collect);
        for (FacilitiesEntity facilitiesEntity : facilitiesEntities) {
            dtos.add(FacDTO.builder().fid(facilitiesEntity.getFid()).fname(facilitiesEntity.getFname()).build());
        }
        return dtos;
    }

    @Override
    public void saveRecord(DefectRecordDTO dto, String username) {
        List<DefectDefineDTO> defines = dto.getDefines();
        if (CollectionUtils.isEmpty(defines)) {
            return;
        }
        String barCode = dto.getBarCode();
        Integer quantity = dto.getQuantity();
        if (StringUtils.isNotBlank(barCode)) {
            if (quantity > 1) {
                throw new ResponseException("多个记录不可共用条码。");
            }
        }
        Integer fid = dto.getFid();
        String workOrder = dto.getWorkOrder();
        FacilitiesEntity entity = facilitiesService.getById(fid);
        String fname = entity.getFname();
        Date date = new Date();

        long millis = System.currentTimeMillis();
        ArrayList<DefectRecordEntity> list = new ArrayList<>();
        for (int i = 0; i < quantity; i++) {
            String serialNumber = "D" + millis++;
            for (DefectDefineDTO define : defines) {
                list.add(DefectRecordEntity.builder()
                        .serialNumber(serialNumber)
                        .barCode(barCode)
                        .workOrder(workOrder)
                        .fid(fid)
                        .fname(fname)
                        .remark(define.getRemark())
                        .schemeId(define.getSchemeId())
                        .defectId(define.getDefectId())
                        .defectName(define.getDefectName())
                        .defectType(define.getDefectType())
                        .createBy(username)
                        .createTime(date)
                        .build());
                if (!CollectionUtils.isEmpty(define.getPicUrls())) {
                    ArrayList<DefectRecordPicEntity> picEntities = new ArrayList<>(define.getPicUrls().size());
                    for (String picUrl : define.getPicUrls()) {
                        picEntities.add(DefectRecordPicEntity.builder().serialNumber(serialNumber).barCode(barCode).url(picUrl)
                                .defectType(define.getDefectType()).defectName(define.getDefectName()).build());
                    }
                    picService.saveBatch(picEntities);
                }
            }
        }
        WorkOrderEntity orderEntity = workOrderService.getSimpleWorkOrderByNumber(workOrder);
        if (orderEntity != null) {
            Double unqualified = orderEntity.getUnqualified();
            if (StringUtils.isNotBlank(barCode)) {
                //查询条码是否已存在，没存在则不良数+1
                LambdaQueryWrapper<DefectRecordEntity> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(DefectRecordEntity::getBarCode, barCode)
                        .eq(DefectRecordEntity::getWorkOrder, workOrder);
                if (count(wrapper) == 0) {
                    unqualified = unqualified + 1;
                }
            } else {
                //没有条码则按上报数累计不良数
                unqualified = unqualified == null ? quantity : unqualified + quantity;
            }
            LambdaUpdateWrapper<WorkOrderEntity> wrapper = new LambdaUpdateWrapper<>();
            wrapper.eq(WorkOrderEntity::getWorkOrderId, orderEntity.getWorkOrderId())
                    .set(WorkOrderEntity::getUnqualified, unqualified);
            workOrderService.update(wrapper);
        }
        this.saveBatch(list);
    }


    @Override
    public List<String> getWorkOrders() {
        LambdaQueryWrapper<DefectRecordEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(DefectRecordEntity::getWorkOrder);
        List<DefectRecordEntity> list = this.list(wrapper);
        return list.stream().map(DefectRecordEntity::getWorkOrder).distinct().collect(Collectors.toList());
    }

    @Override
    public Page<DefectStatementDTO> getStatement(String workOrder, String materialCode, Integer lineId, String start, String end, Integer current, Integer size) {
        LambdaQueryWrapper<WorkOrderEntity> orderWrapper = new LambdaQueryWrapper<>();
        orderWrapper.select(WorkOrderEntity::getWorkOrderNumber);
        if (StringUtils.isNotBlank(materialCode)) {
            orderWrapper.eq(WorkOrderEntity::getMaterialCode, materialCode);
        }
        if (lineId != null) {
            orderWrapper.eq(WorkOrderEntity::getLineId, lineId);
        }
        List<WorkOrderEntity> orderList = workOrderService.list(orderWrapper);
        List<String> orders = new ArrayList<>();
        if (!CollectionUtils.isEmpty(orderList)) {
            orders = orderList.stream().map(WorkOrderEntity::getWorkOrderNumber).collect(Collectors.toList());
        }
        if (StringUtils.isNotBlank(workOrder)) {
            orders.add(workOrder);
        }
        LambdaQueryWrapper<DefectRecordEntity> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(start) && StringUtils.isNotBlank(end)) {
            wrapper.between(DefectRecordEntity::getCreateTime, start, end);
        }
        if (!CollectionUtils.isEmpty(orders)) {
            wrapper.in(DefectRecordEntity::getWorkOrder, orders);
        }
        Page<DefectStatementDTO> page = new Page<>();
        List<DefectRecordEntity> list = this.list(wrapper);
        if (CollectionUtils.isEmpty(list)) {
            return page;
        }
        Set<String> collect = list.stream().map(DefectRecordEntity::getWorkOrder).collect(Collectors.toSet());
        LambdaQueryWrapper<WorkOrderEntity> workOrderWrapper = new LambdaQueryWrapper<>();
        workOrderWrapper.in(WorkOrderEntity::getWorkOrderNumber, collect);
        List<WorkOrderEntity> orderEntities = workOrderService.list(workOrderWrapper);
        Map<String, WorkOrderEntity> orderMap = orderEntities.stream().collect(Collectors.toMap(WorkOrderEntity::getWorkOrderNumber, o -> o));
        //按上报日期、工单、上报工位汇总
        SimpleDateFormat format = new SimpleDateFormat(DateUtil.DATE_FORMAT);
        LinkedHashMap<String, Map<String, Map<Integer, List<DefectRecordEntity>>>> map = list.stream()
                .sorted(Comparator.comparing(DefectRecordEntity::getCreateTime))
                .collect(Collectors.groupingBy(o -> format.format(o.getCreateTime()), LinkedHashMap::new,
                        Collectors.groupingBy(DefectRecordEntity::getWorkOrder,
                                Collectors.groupingBy(DefectRecordEntity::getFid))));
        ArrayList<DefectStatementDTO> dtos = new ArrayList<>();
        for (Map.Entry<String, Map<String, Map<Integer, List<DefectRecordEntity>>>> entry : map.entrySet()) {
            String dateStr = entry.getKey();
            Map<String, Map<Integer, List<DefectRecordEntity>>> workOrderMap = entry.getValue();
            for (Map.Entry<String, Map<Integer, List<DefectRecordEntity>>> mapEntry : workOrderMap.entrySet()) {
                String orderNum = mapEntry.getKey();
                WorkOrderEntity orderEntity = null;
                if (orderMap.containsKey(orderNum)) {
                    orderEntity = orderMap.get(orderNum);
                }
                Map<Integer, List<DefectRecordEntity>> fmap = mapEntry.getValue();
                for (Map.Entry<Integer, List<DefectRecordEntity>> listEntry : fmap.entrySet()) {
                    List<DefectRecordEntity> value = listEntry.getValue();
                    long nullCount = value.stream().filter(o -> o.getBarCode() == null).count();
                    long count = value.stream().filter(o -> o.getBarCode() != null).map(DefectRecordEntity::getBarCode).distinct().count();
                    //没有条码的全都统计为一个
                    count = nullCount == 0 ? count : count + 1;
                    DefectStatementDTO build = DefectStatementDTO.builder()
                            .date(dateStr)
                            .workOrder(orderNum)
                            .fid(value.get(0).getFid())
                            .fname(value.get(0).getFname())
                            .reportCount((int) count)
                            .build();
                    if (orderEntity != null) {
                        build.setLineId(orderEntity.getLineId());
                        build.setLineName(orderEntity.getLineName());
                        build.setMaterialCode(orderEntity.getMaterialCode());
                        build.setFinishCount(orderEntity.getFinishCount());
                    }
                    dtos.add(build);
                }
            }
        }
        if (current == null || size == null) {
            page.setRecords(dtos).setTotal(dtos.size()).setCurrent(1).setSize(dtos.size());
        } else {
            int fromIndex = (current - 1) * size;
            List<DefectStatementDTO> pageList = dtos.stream().skip(fromIndex).limit(size).collect(Collectors.toList());
            page.setRecords(pageList).setTotal(dtos.size()).setCurrent(current).setSize(size);

        }
        return page;
    }


}

package com.yelink.dfs.service.impl.order;

import com.alibaba.excel.EasyExcelFactory;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.DictTypeEnum;
import com.yelink.dfs.constant.ReportFormConstant;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderCountEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderDayCountEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderUnqualifiedEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.dto.AbnormalTypeDTO;
import com.yelink.dfs.entity.order.dto.RecordWorkOrderCountDTO;
import com.yelink.dfs.entity.order.dto.WorkOrderCountPageDTO;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.screen.dto.PassStandardDTO;
import com.yelink.dfs.mapper.manufacture.ProductionLineMapper;
import com.yelink.dfs.mapper.model.FacilitiesMapper;
import com.yelink.dfs.mapper.order.RecordWorkOrderCountMapper;
import com.yelink.dfs.mapper.order.RecordWorkOrderUnqualifiedMapper;
import com.yelink.dfs.provider.FastDfsClientService;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.common.config.BusinessConfigValueService;
import com.yelink.dfs.service.order.RecordWorkOrderCountService;
import com.yelink.dfs.service.order.RecordWorkOrderDayCountService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.config.ConfigConstant;
import com.yelink.dfscommon.dto.MyPage;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.ExcelTemplateImportUtil;
import com.yelink.dfscommon.utils.ExcelUtil;
import com.yelink.dfscommon.utils.MathUtil;
import com.yelink.dfscommon.utils.PathUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2021-06-08 16:20
 */
@Service
public class RecordWorkOrderCountServiceImpl extends ServiceImpl<RecordWorkOrderCountMapper, RecordWorkOrderCountEntity> implements RecordWorkOrderCountService {

    @jakarta.annotation.Resource
    private DictService dictService;
    @jakarta.annotation.Resource
    private FacilitiesMapper facilitiesMapper;
    @jakarta.annotation.Resource
    private ProductionLineMapper productionLineMapper;
    @jakarta.annotation.Resource
    @Lazy
    private RecordWorkOrderDayCountService recordWorkOrderDayCountService;
    @jakarta.annotation.Resource
    private RecordWorkOrderUnqualifiedMapper recordWorkOrderUnqualifiedMapper;
    @jakarta.annotation.Resource
    @Lazy
    private WorkOrderService workOrderService;
    @jakarta.annotation.Resource
    private MaterialService materialService;
    @jakarta.annotation.Resource
    private FastDfsClientService fastDfsClientService;
    @jakarta.annotation.Resource
    private BusinessConfigValueService businessConfigValueService;

    @Override
    public RecordWorkOrderCountEntity getByWorkOrderNumber(String workOrderNumber, Integer fid, Date recordDate) {

        RecordWorkOrderCountEntity countEntity = getOneRecordWorkOrderCount(workOrderNumber, fid, recordDate);
        WorkOrderEntity workOrderEntity = workOrderService.getSimpleWorkOrderByNumber(workOrderNumber);
        countEntity = existCountEntityAndSave(fid, recordDate, countEntity, workOrderEntity);
        return this.getEntityById(countEntity.getId(), workOrderEntity);
    }

    private RecordWorkOrderCountEntity existCountEntityAndSave(Integer fid, Date recordDate, RecordWorkOrderCountEntity countEntity, WorkOrderEntity workOrderEntity) {
        if (countEntity == null) {
            if (workOrderEntity == null) {
                throw new ResponseException(RespCodeEnum.WORK_ORDER_NOT_FOUND);
            }
            //添加工单计数记录表数据记录
            Double actualQuantity = getQuantity(workOrderEntity);

            countEntity = RecordWorkOrderCountEntity.builder()
                    .workOrderNumber(workOrderEntity.getWorkOrderNumber())
                    .workOrderName(workOrderEntity.getWorkOrderName())
                    .fid(fid)
                    .actualQuantity(actualQuantity.intValue())
                    .defectiveQuantity(0)
                    .maintainQuantity(0)
                    .recordDate(recordDate)
                    .lineId(workOrderEntity.getLineId())
                    .materialCode(workOrderEntity.getMaterialCode())
                    .createBy(workOrderEntity.getCreateBy())
                    .createDate(workOrderEntity.getCreateDate())
                    .updateBy(workOrderEntity.getUpdateBy())
                    .updateDate(workOrderEntity.getUpdateDate())
                    .build();
            this.save(countEntity);
        }
        return countEntity;
    }


    /**
     * 获取工单计数记录表的对象的详情(完成数量、不良数)
     *
     * @param id
     * @param workOrderEntity
     * @return
     */
    private RecordWorkOrderCountEntity getEntityById(Integer id, WorkOrderEntity workOrderEntity) {
        RecordWorkOrderCountEntity countEntity = this.getById(id);
        //拿到物料名称和物料规格
        LambdaQueryWrapper<MaterialEntity> materialEntityWrapper = new LambdaQueryWrapper<>();
        materialEntityWrapper.eq(MaterialEntity::getCode, workOrderEntity.getMaterialCode());
        MaterialEntity materialEntity = materialService.getOne(materialEntityWrapper);
        countEntity.setMaterialFields(materialEntity);
        //完成数量---当前工单的完成数量
        countEntity.setFinishQuantity(workOrderEntity.getFinishCount().intValue());
        //不良数量---当前工单和工位对应的不良数量之和
        LambdaQueryWrapper<RecordWorkOrderCountEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RecordWorkOrderCountEntity::getWorkOrderNumber, workOrderEntity.getWorkOrderNumber())
                .eq(countEntity.getFid() != null, RecordWorkOrderCountEntity::getFid, countEntity.getFid())
                .isNull(countEntity.getFid() == null, RecordWorkOrderCountEntity::getFid);
        List<RecordWorkOrderCountEntity> countEntityList = this.list(queryWrapper);
        if (CollectionUtils.isEmpty(countEntityList)) {
            countEntity.setDefectiveQuantitySum(0);
        } else {
            Integer defectiveQuantitySum = countEntityList.stream().filter(s -> s.getDefectiveQuantity() != null).mapToInt(RecordWorkOrderCountEntity::getDefectiveQuantity).sum();
            //不良数量
            countEntity.setDefectiveQuantitySum(defectiveQuantitySum);
            Integer maintainQuantitySum = countEntityList.stream().filter(s -> s.getMaintainQuantity() != null).mapToInt(RecordWorkOrderCountEntity::getMaintainQuantity).sum();
            //维修数量
            countEntity.setMaintainQuantitySum(maintainQuantitySum);
        }
        countEntity.setWorkOrderId(workOrderEntity.getWorkOrderId());
        countEntity.setWorkOrderState(workOrderEntity.getState());
        return countEntity;
    }

    private Double getQuantity(WorkOrderEntity workOrderEntity) {
        Double packageQuantity = workOrderEntity.getPackageQuantity();
        Double planQuantity = workOrderEntity.getPlanQuantity();
        return packageQuantity != null ? packageQuantity : planQuantity;
    }

    @Override
    public void submitInspection(RecordWorkOrderUnqualifiedEntity recordWorkOrderUnqualifiedEntity) {
        String abnormalNames = recordWorkOrderUnqualifiedEntity.getAbnormalName();
        if (StringUtils.isBlank(abnormalNames)) {
            throw new ResponseException(RespCodeEnum.ABNORMAL_NAME_NOT_NULL);
        }
        //一个产品可能会有多个缺陷，如何判定用户提交缺陷产品的数量
        Date now = new Date();
        Date recordDate = dictService.getRecordDate(now);
        Integer fid = recordWorkOrderUnqualifiedEntity.getFid();
        String workOrderNumber = recordWorkOrderUnqualifiedEntity.getWorkOrderNumber();
        //不合格数
        Integer unqualifiedNum = recordWorkOrderUnqualifiedEntity.getNum();
        WorkOrderEntity workOrderEntity = workOrderService.getSimpleWorkOrderByNumber(workOrderNumber);

        for (int i = 0; i < unqualifiedNum; i++) {
            //获取相同序列号的数量(即获取缺陷产品的总数),用于生成序列号
            int count = recordWorkOrderUnqualifiedMapper.getCount(workOrderNumber);
            String sequenceId = workOrderNumber + String.format("%05d", count + 1);
            for (String abnormalName : abnormalNames.split(Constant.SEP)) {
                RecordWorkOrderUnqualifiedEntity entity = RecordWorkOrderUnqualifiedEntity.builder()
                        .fid(fid)
                        .workOrderNumber(workOrderNumber)
                        .workOrderName(recordWorkOrderUnqualifiedEntity.getWorkOrderName())
                        .abnormalName(abnormalName)
                        .sequenceId(sequenceId)
                        .materialCode(workOrderEntity.getMaterialCode())
                        .createBy(recordWorkOrderUnqualifiedEntity.getCreateBy())
                        .recordDate(recordDate)
                        .createDate(now)
                        .build();
                //插入记录
                recordWorkOrderUnqualifiedMapper.insert(entity);
            }
        }
        //查询RecordWorkOrderCountEntity
        RecordWorkOrderCountEntity countEntity = getByWorkOrderNumber(workOrderNumber, fid, recordDate);
        Integer defectiveQuantity = recordWorkOrderUnqualifiedMapper.getUnqualifiedByDate(workOrderNumber, fid, recordDate);
        countEntity.setDefectiveQuantity(defectiveQuantity);
        Integer checkedQuantity = countEntity.getCheckedQuantity();
        if (checkedQuantity != null && checkedQuantity != 0 && checkedQuantity >= defectiveQuantity) {
            Integer qualifiedNumber = checkedQuantity - defectiveQuantity;
            countEntity.setQualifiedNumber(qualifiedNumber);
            countEntity.setFinalQualifiedNumber(qualifiedNumber + countEntity.getRepairQualifiedNumber());
            //如果已检查数为0，则不计算直通率
            double passRate = MathUtil.divideDouble(qualifiedNumber, checkedQuantity, 4) * 100;
            countEntity.setPassRate(passRate);
            countEntity.setFinalQualifiedRate(countEntity.getFinalQualifiedNumber() / checkedQuantity.doubleValue());
        }

        this.updateById(countEntity);
        Integer totalUnqualifiedNum = recordWorkOrderUnqualifiedMapper.getUnqualified(workOrderNumber, null);

        //刷新工单表的已检查数
        refreshWorkOrder(workOrderEntity, totalUnqualifiedNum);
    }

    /**
     * 刷新工单表的已检查数
     *
     * @param workOrderEntity
     * @author huangxiaocheng
     */
    @Override
    public void refreshWorkOrder(WorkOrderEntity workOrderEntity, Integer unqualifiedNum) {
        workOrderEntity.setUnqualified(unqualifiedNum.doubleValue());
        workOrderService.updateById(workOrderEntity);
        //刷新工单每日不合格数
        recordWorkOrderDayCountService.updateWorkOrderDayCount(workOrderEntity);
    }

    /**
     * 条件查询列表
     *
     * @param fid
     * @param start
     * @param end
     * @param workOrders
     * @return
     */
    private List<RecordWorkOrderCountEntity> getList(Integer fid, String start, String end, String workOrders) {
        //默认7天时间
        SimpleDateFormat format = new SimpleDateFormat(DateUtil.DATE_FORMAT);
        if (StringUtils.isBlank(start) && StringUtils.isBlank(end)) {
            Date endDate = new Date();
            Date startDate = DateUtil.addDate(endDate, -6);
            start = format.format(startDate);
            end = format.format(endDate);
        }
        LambdaQueryWrapper<RecordWorkOrderCountEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecordWorkOrderCountEntity::getFid, fid);
        wrapper.between(RecordWorkOrderCountEntity::getRecordDate, start, end);
        if (StringUtils.isNotBlank(workOrders)) {
            List<String> collect = Arrays.stream(workOrders.split(Constant.SEP)).collect(Collectors.toList());
            wrapper.in(RecordWorkOrderCountEntity::getWorkOrderNumber, collect);
        }
        wrapper.orderByAsc(RecordWorkOrderCountEntity::getRecordDate);
        return this.list(wrapper);
    }

    /**
     * 通过工单获取物料编号
     *
     * @param orderSet
     * @return
     */
    private List<WorkOrderEntity> getWorkOrders(Set<String> orderSet) {
        if (CollectionUtils.isEmpty(orderSet)) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<WorkOrderEntity> orderWrapper = new LambdaQueryWrapper<>();
        orderWrapper.in(WorkOrderEntity::getWorkOrderNumber, orderSet);
        return workOrderService.list(orderWrapper);
    }

    /**
     * 检测工位的直通率图表
     *
     * @param fid
     * @param start
     * @param end
     * @param workOrders
     * @return
     * @author yejiarun
     */
    @Override
    public JSONObject getPassLine(Integer fid, String start, String end, String workOrders) {
        List<DictEntity> types = dictService.listByTypeDes(DictTypeEnum.ABNORMAL_NAME.getType(), fid.toString());
        if (CollectionUtils.isEmpty(types)) {
            return new JSONObject();
        }
        List<RecordWorkOrderCountEntity> list = getList(fid, start, end, workOrders);
        if (CollectionUtils.isEmpty(list)) {
            return new JSONObject();
        }
        //按天分组
        SimpleDateFormat format = new SimpleDateFormat(DateUtil.DATE_FORMAT);
        LinkedHashMap<String, List<RecordWorkOrderCountEntity>> collect = list.stream()
                .collect(Collectors.groupingBy(o -> format.format(o.getRecordDate()), LinkedHashMap::new, Collectors.toList()));
        Map<String, Double> dateMap = convertMap(collect, new LinkedHashMap<>());

        //按型号分组
        //1、通过工单获取物料编码
        Map<String, List<RecordWorkOrderCountEntity>> orderMap = list.stream().collect(Collectors.groupingBy(RecordWorkOrderCountEntity::getWorkOrderNumber));
        Set<String> orders = orderMap.keySet();
        List<WorkOrderEntity> orderEntities = getWorkOrders(orders);
        Map<String, String> orderMaterialCodeMap = orderEntities.stream().collect(Collectors.toMap(WorkOrderEntity::getWorkOrderNumber, WorkOrderEntity::getMaterialCode));
        //3、遍历orderMaterialCodeMap,如果codeMap已有存在key，则与其中的value合并，无则添加
        Map<String, List<RecordWorkOrderCountEntity>> codeMap = new HashMap<>();
        for (Map.Entry<String, String> entry : orderMaterialCodeMap.entrySet()) {
            String order = entry.getKey();
            String materialCode = entry.getValue();
            if (orderMap.containsKey(order)) {
                List<RecordWorkOrderCountEntity> entities = orderMap.get(order);
                if (codeMap.containsKey(materialCode)) {
                    codeMap.get(materialCode).addAll(entities);
                } else {
                    codeMap.put(materialCode, entities);
                }
            }
        }
        Map<String, Double> materialCodeMap = convertMap(codeMap, new HashMap<>());

        //不良分布
        if (StringUtils.isBlank(start) && StringUtils.isBlank(end)) {
            Date endDate = new Date();
            Date startDate = DateUtil.addDate(endDate, -6);
            start = format.format(startDate);
            end = format.format(endDate);
        }
        LambdaQueryWrapper<RecordWorkOrderUnqualifiedEntity> unqualifiedWrapper = new LambdaQueryWrapper<>();
        unqualifiedWrapper.eq(RecordWorkOrderUnqualifiedEntity::getFid, fid)
                .between(RecordWorkOrderUnqualifiedEntity::getCreateDate, start, end)
                .in(RecordWorkOrderUnqualifiedEntity::getWorkOrderNumber, orders);
        List<RecordWorkOrderUnqualifiedEntity> unqualifiedList = recordWorkOrderUnqualifiedMapper.selectList(unqualifiedWrapper);
        Map<String, Long> unqualifiedMap = unqualifiedList.stream().collect(Collectors.groupingBy(RecordWorkOrderUnqualifiedEntity::getAbnormalName, Collectors.counting()));
        for (DictEntity type : types) {
            String name = type.getName();
            if (!unqualifiedMap.containsKey(name)) {
                unqualifiedMap.put(name, 0L);
            }
        }
        PassStandardDTO passStandard = dictService.getPassStandard(fid);
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("dateLine", dateMap);
        jsonObject.put("codeLine", materialCodeMap);
        jsonObject.put("unqualifiedMap", unqualifiedMap);
        jsonObject.put("dateStandard", passStandard.getDateStandard());
        jsonObject.put("materialStandard", passStandard.getMaterialStandard());

        return jsonObject;

    }

    /**
     * 计算通过率
     *
     * @param inputMap
     * @param outputMap
     * @return
     */
    private Map<String, Double> convertMap(Map<String, List<RecordWorkOrderCountEntity>> inputMap, Map<String, Double> outputMap) {
        for (Map.Entry<String, List<RecordWorkOrderCountEntity>> entry : inputMap.entrySet()) {
            List<RecordWorkOrderCountEntity> entities = entry.getValue();
            int checked = entities.stream().mapToInt(RecordWorkOrderCountEntity::getCheckedQuantity).sum();
            int defect = entities.stream().mapToInt(RecordWorkOrderCountEntity::getDefectiveQuantity).sum();
            double passRate = 0.0;
            if (checked != 0) {
                passRate = MathUtil.divideDouble(checked - defect, checked, 3) * 100;
            }
            outputMap.put(entry.getKey(), passRate);
        }
        return outputMap;
    }

    /**
     * 获取物料编号
     *
     * @param fid
     * @param start
     * @param end
     * @return 返回Map，key为物料编号，value为工单号，多个工单号以“,”拼接
     */
    @Override
    public Map<String, String> getMaterialCodes(Integer fid, String start, String end) {
        List<RecordWorkOrderCountEntity> list = getList(fid, start, end, "");
        if (CollectionUtils.isEmpty(list)) {
            return new HashMap<>();
        }
        Set<String> orderSet = list.stream().map(RecordWorkOrderCountEntity::getWorkOrderNumber).collect(Collectors.toSet());
        List<WorkOrderEntity> workOrders = getWorkOrders(orderSet);
        return workOrders.stream().collect(Collectors.groupingBy(WorkOrderEntity::getMaterialCode,
                Collectors.mapping(WorkOrderEntity::getWorkOrderNumber, Collectors.joining(","))));
    }

    /**
     * 质量管理列表
     *
     * @param workOrderNumber
     * @param materialCode
     * @param lineId
     * @param startTime
     * @param endTime
     * @param current
     * @param size
     * @return
     */
    @Override
    public Page<RecordWorkOrderCountEntity> getQualityAnalysis(String workOrderNumber, String materialCode, String factoryModel,
                                                               Integer lineId, String startTime, String endTime, Integer current, Integer size) {
        Page<RecordWorkOrderCountEntity> page = new Page<>();
        // 工厂型号
        List<String> materialCodes = new ArrayList<>();
        if (StringUtils.isNotBlank(factoryModel)) {
            List<MaterialEntity> materialEntities = materialService.lambdaQuery().select(MaterialEntity::getCode)
                    .like(MaterialEntity::getFactoryModel, factoryModel).list();
            if (CollectionUtils.isEmpty(materialEntities)) {
                return page;
            }
            materialCodes = materialEntities.stream().map(MaterialEntity::getCode).collect(Collectors.toList());
        }
        QueryWrapper<RecordWorkOrderCountEntity> queryWrapper = new QueryWrapper<>();
        LambdaQueryWrapper<RecordWorkOrderCountEntity> wrapper = queryWrapper.lambda();
        wrapper.like(StringUtils.isNotBlank(workOrderNumber), RecordWorkOrderCountEntity::getWorkOrderNumber, workOrderNumber);
        wrapper.like(StringUtils.isNotBlank(materialCode), RecordWorkOrderCountEntity::getMaterialCode, materialCode);
        wrapper.in(!CollectionUtils.isEmpty(materialCodes), RecordWorkOrderCountEntity::getMaterialCode, materialCodes);
        wrapper.eq(lineId != null, RecordWorkOrderCountEntity::getLineId, lineId);
        wrapper.between(StringUtils.isNoneBlank(startTime, endTime), RecordWorkOrderCountEntity::getRecordDate, startTime, endTime);
        wrapper.orderByDesc(RecordWorkOrderCountEntity::getRecordDate)
                .orderByDesc(RecordWorkOrderCountEntity::getId);
        if (current == null || size == null) {
            List<RecordWorkOrderCountEntity> list = this.list(wrapper);
            page.setRecords(list).setTotal(list.size()).setCurrent(1).setSize(list.size());
        } else {
            page = this.page(new Page<>(current, size), wrapper);
        }
        dealQualityRecords(page.getRecords());
        MyPage<RecordWorkOrderCountEntity> myPage = new MyPage<>(page.getCurrent(), page.getSize());
        myPage.setRecords(page.getRecords()).setTotal(page.getTotal());
        //统计汇总
        WorkOrderCountPageDTO dto = getSumForList(queryWrapper);
        myPage.setDto(dto);
        return myPage;
    }

    /**
     * 统计汇总
     *
     * @param queryWrapper
     * @return
     */
    private WorkOrderCountPageDTO getSumForList(QueryWrapper<RecordWorkOrderCountEntity> queryWrapper) {
        queryWrapper.select("IFNULL(sum(checked_quantity),0) AS checked_quantity",
                "IFNULL(sum(defective_quantity),0) AS defective_quantity",
                "IFNULL(sum(qualified_number),0) AS qualified_number",
                "IFNULL(sum(repair_qualified_number),0) AS repair_qualified_number",
                "IFNULL(sum(final_qualified_number),0) AS final_qualified_number");
        RecordWorkOrderCountEntity entity = this.getOne(queryWrapper);
        WorkOrderCountPageDTO build = WorkOrderCountPageDTO.builder().build();
        if (entity == null) {
            return build;
        }
        //已检查数量
        build.setCheckedQuantity(entity.getCheckedQuantity());
        //不良品数量
        build.setDefectiveQuantity(entity.getDefectiveQuantity());
        //良品数
        build.setQualifiedNumber(entity.getQualifiedNumber());
        //返修良品数
        build.setRepairQualifiedNumber(entity.getRepairQualifiedNumber());
        //最终良品数
        build.setFinalQualifiedNumber(entity.getFinalQualifiedNumber());
        return build;
    }

    /**
     * 处理好各类数据传给前端
     *
     * @param list
     * @return
     */
    private void dealQualityRecords(List<RecordWorkOrderCountEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        List<Integer> lineIds = list.stream().map(RecordWorkOrderCountEntity::getLineId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        List<Integer> fids = list.stream().map(RecordWorkOrderCountEntity::getFid).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        List<String> materialCodes = list.stream().map(RecordWorkOrderCountEntity::getMaterialCode).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Integer, String> lineMap = new HashMap<>();
        Map<Integer, String> facMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(lineIds)) {
            List<ProductionLineEntity> lineEntities = productionLineMapper.selectBatchIds(lineIds);
            lineMap = lineEntities.stream().collect(Collectors.toMap(ProductionLineEntity::getProductionLineId, ProductionLineEntity::getName));
        }
        if (!CollectionUtils.isEmpty(fids)) {
            List<FacilitiesEntity> facilitiesEntities = facilitiesMapper.selectBatchIds(fids);
            facMap = facilitiesEntities.stream().collect(Collectors.toMap(FacilitiesEntity::getFid, FacilitiesEntity::getFname));
        }
        List<MaterialEntity> materials = materialService.getMaterialsByCodes(materialCodes);
        Map<String, MaterialEntity> materialMap = materials.stream().collect(Collectors.toMap(MaterialEntity::getCode, s -> s));
        for (RecordWorkOrderCountEntity entity : list) {
            //关联生产订单、关联销售订单、工单名称、物料编码、物料名称、物料规格、工厂型号
            WorkOrderEntity workOrderEntity = workOrderService.getSimpleWorkOrderByNumber(entity.getWorkOrderNumber());
            if (workOrderEntity != null) {
                entity.setProductOrderNumber(workOrderEntity.getProductOrderNumber());
                entity.setSaleOrderNumber(workOrderEntity.getSaleOrderNumber());
            }
            entity.setLineName(lineMap.get(entity.getLineId()));
            entity.setFname(facMap.get(entity.getFid()));
            entity.setMaterialFields(materialMap.get(entity.getMaterialCode()));
        }
    }

    /**
     * 修改最终良品数
     */
    @Override
    public RecordWorkOrderCountEntity editRepairRecords(RecordWorkOrderCountEntity entity) {
        if (entity.getCheckedQuantity() == null || entity.getRepairQualifiedNumber() == null) {
            return entity;
        }
        Integer repairQualifiedNumber = entity.getRepairQualifiedNumber();
        int inputTotal = entity.getCheckedQuantity() == null ? 0 : entity.getCheckedQuantity();
        //最终良品数
        double finalQualifiedNumber = repairQualifiedNumber + entity.getQualifiedNumber();
        //最终良品率
        double finalQualifiedRate = inputTotal == 0 ? 0.0 : MathUtil.divideDouble(finalQualifiedNumber, inputTotal, 3);
        //修改最终返修各类参数（返修良品数、最终良率、最终不良率）
        LambdaUpdateWrapper<RecordWorkOrderCountEntity> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(RecordWorkOrderCountEntity::getId, entity.getId())
                .set(RecordWorkOrderCountEntity::getCheckedQuantity, entity.getCheckedQuantity())
                .set(RecordWorkOrderCountEntity::getRepairQualifiedNumber, repairQualifiedNumber)
                .set(RecordWorkOrderCountEntity::getFinalQualifiedNumber, finalQualifiedNumber)
                .set(RecordWorkOrderCountEntity::getFinalQualifiedRate, finalQualifiedRate);
        this.update(updateWrapper);

        //更新dayCount表
        String orderNumber = entity.getWorkOrderNumber();
        Date recordDate = entity.getRecordDate();
        LambdaQueryWrapper<RecordWorkOrderCountEntity> countWrapper = new LambdaQueryWrapper<>();
        countWrapper.select(RecordWorkOrderCountEntity::getRepairQualifiedNumber)
                .eq(RecordWorkOrderCountEntity::getWorkOrderNumber, orderNumber)
                .eq(RecordWorkOrderCountEntity::getRecordDate, recordDate);
        List<RecordWorkOrderCountEntity> countEntities = this.list(countWrapper);
        int dayRepairQualified = countEntities.stream().mapToInt(RecordWorkOrderCountEntity::getRepairQualifiedNumber).sum();
        LambdaQueryWrapper<RecordWorkOrderDayCountEntity> dayCountWrapper = new LambdaQueryWrapper<>();
        dayCountWrapper.eq(RecordWorkOrderDayCountEntity::getWorkOrderNumber, orderNumber)
                .eq(RecordWorkOrderDayCountEntity::getTime, recordDate);
        RecordWorkOrderDayCountEntity dayCountEntity = recordWorkOrderDayCountService.getOne(dayCountWrapper);
        WorkOrderEntity workOrderEntity = workOrderService.getSimpleWorkOrderByNumber(orderNumber);

        Double unqualified;
        if (dayCountEntity == null) {
            unqualified = inputTotal - finalQualifiedNumber;
        } else {
            unqualified = dayCountEntity.getUnqualified() - dayRepairQualified;
        }
        recordWorkOrderDayCountService.saveOrUpdateWorkOrderDayCount(workOrderEntity, null, unqualified, recordDate);
        return entity;
    }

    @Override
    public List<AbnormalTypeDTO> getDetail(Integer id) {
        RecordWorkOrderCountEntity entity = this.getById(id);
        List<AbnormalTypeDTO> dtos = new ArrayList<>();
        //处理时间
        SimpleDateFormat sdf = new SimpleDateFormat(DateUtil.DATE_FORMAT);
        SimpleDateFormat dateFormat = new SimpleDateFormat(DateUtil.DATETIME_FORMAT);
        //获取传入时间的当天的开始时间
        Date startDate = DateUtil.getDayBegin(entity.getRecordDate());
        //获取传入时间的当天的结束时间
        Date endDate = DateUtil.getEndTimeOfCurrentDay(entity.getRecordDate());
        String startTime = dateFormat.format(startDate);
        String endTime = dateFormat.format(endDate);
        QueryWrapper<RecordWorkOrderUnqualifiedEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(RecordWorkOrderUnqualifiedEntity::getFid, entity.getFid())
                .eq(RecordWorkOrderUnqualifiedEntity::getWorkOrderNumber, entity.getWorkOrderNumber())
                .eq(RecordWorkOrderUnqualifiedEntity::getMaterialCode, entity.getMaterialCode())
                .between(RecordWorkOrderUnqualifiedEntity::getCreateDate, startTime, endTime);
        wrapper.lambda().orderByDesc(RecordWorkOrderUnqualifiedEntity::getCreateDate);
        List<RecordWorkOrderUnqualifiedEntity> list = recordWorkOrderUnqualifiedMapper.selectList(wrapper);
        //不良品类型名称的集合
        List<String> nameTotal = list.stream().map(RecordWorkOrderUnqualifiedEntity::getAbnormalName).distinct().collect(Collectors.toList());
        //当天的不良品类型的数量
        Map<String, List<RecordWorkOrderUnqualifiedEntity>> collect = list.stream().collect(Collectors.groupingBy(o -> sdf.format(o.getCreateDate())));
        for (Map.Entry<String, List<RecordWorkOrderUnqualifiedEntity>> entry : collect.entrySet()) {
            List<RecordWorkOrderUnqualifiedEntity> recordList = entry.getValue();
            List<String> abnormalNameList = recordList.stream().map(RecordWorkOrderUnqualifiedEntity::getAbnormalName).collect(Collectors.toList());
            //统计不良类型的名称出现的次数 k:不良类型名称 v:次数
            Map<String, Integer> recodes = abnormalNameList.parallelStream().collect(Collectors.toConcurrentMap(w -> w, w -> 1, Integer::sum));
            AbnormalTypeDTO build = AbnormalTypeDTO.builder().abnormalName(nameTotal).time(entry.getKey()).abnormalType(recodes).build();
            dtos.add(build);
        }
        dtos.sort(Comparator.comparing(AbnormalTypeDTO::getTime));
        return dtos;
    }

    @Override
    public void export(String workOrderNumber, String materialCode, String factoryModel, Integer lineId, String startTime, String endTime, HttpServletResponse response) throws IOException {
        //获取文件
        File templateFile = getTemplateFile();
        String destFileName = "statementTemp_" + UUID.randomUUID() + Constant.XLSX;
        File destFile = new File(templateFile.getParent() + File.separator + destFileName);
        try {
            if (!destFile.exists()) {
                boolean newFile = destFile.createNewFile();
            }
            ExcelWriter excelWriter = EasyExcelFactory.write(destFile).withTemplate(templateFile).excelType(ExcelTypeEnum.XLSX).autoCloseStream(true).build();
            Workbook workbook = excelWriter.writeContext().writeWorkbookHolder().getWorkbook();
            String defaultSheetName = "工位质检-检测报表";
            Sheet sheet = workbook.getSheet(defaultSheetName);
            if (sheet != null) {
                //删除原sheet
                int sheetIndex = workbook.getSheetIndex(sheet);
                workbook.removeSheetAt(sheetIndex);
                //处理数据
                Page<RecordWorkOrderCountEntity> page = getQualityAnalysis(workOrderNumber, materialCode, factoryModel, lineId, startTime, endTime, null, null);
                List<RecordWorkOrderCountEntity> list = page.getRecords();
                String jsonString = JSON.toJSONString(list);
                List<RecordWorkOrderCountDTO> dtos = JSONArray.parseArray(jsonString, RecordWorkOrderCountDTO.class);
                for (RecordWorkOrderCountDTO dto : dtos) {
                    MaterialEntity materialEntity = dto.getMaterialFields();
                    if (materialEntity != null) {
                        dto.setMaterialName(materialEntity.getName());
                        dto.setMaterialStandard(materialEntity.getStandard());
                        dto.setFactoryModel(materialEntity.getFactoryModel());
                    }
                }
                //写入新的sheet
                WriteSheet writeSheet = EasyExcelFactory.writerSheet(defaultSheetName).head(RecordWorkOrderCountDTO.class).useDefaultStyle(false).build();
                excelWriter.write(dtos, writeSheet);
            }
            //设置强制计算公式
            workbook.setForceFormulaRecalculation(true);
            excelWriter.finish();
        } catch (IOException e) {
            log.error("excel导出异常", e);
        }
        ExcelTemplateImportUtil.responseToClient(response, new FileInputStream(destFile), destFileName);
    }

    /**
     * 获取文件
     */
    private File getTemplateFile() {
        //从fastdfs获取用户上传的模板
        String fileUrl = fastDfsClientService.getUrlByFileCode(ReportFormConstant.DEFECT_STATEMENT_TEMPLATE);
        if (StringUtils.isBlank(fileUrl)) {
            log.error("用户未上传工位质检报表模板");
            throw new ResponseException("用户未上传工位质检报表模板");
        }
        // 临时转储到服务器用于操作
        byte[] fileBuffer = fastDfsClientService.getFileStream(fileUrl);
        String dirPath = PathUtils.getAbsolutePath(this.getClass()) + File.separator + "temp" + File.separator + "defect";
        File dirFile = new File(dirPath);
        try {
            if (dirFile.exists()) {
                //删除旧文件
                FileUtils.deleteQuietly(dirFile);
            }
            boolean isMkdir = dirFile.mkdirs();
            String temFilePath = dirPath + File.separator + "statement_" + UUID.randomUUID() + Constant.XLSX;
            Files.write(Paths.get(temFilePath), fileBuffer);
            File newFile = new File(temFilePath);
            if (!newFile.exists()) {
                boolean isFileMkdir = newFile.createNewFile();
            }
            return newFile;
        } catch (IOException e) {
            log.error("临时转储模板到服务器失败", e);
            throw new ResponseException("临时转储模板到服务器失败");
        }
    }

    /**
     * 获取sheet
     *
     * @param workbook
     * @return
     */
    private List<Sheet> getAllSheet(Workbook workbook) {
        Iterator<Sheet> iterator = workbook.sheetIterator();
        List<Sheet> sheets = new ArrayList<>();
        while (iterator.hasNext()) {
            sheets.add(iterator.next());
        }
        return sheets;
    }

    @Override
    public List<WorkOrderEntity> getLineNotNullWorkOrderList() {
        LambdaQueryWrapper<WorkOrderEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.isNotNull(WorkOrderEntity::getLineId);
        return workOrderService.list(wrapper);
    }

    @Override
    public void updateWorkOrderCheckedQuantity(String workOrder, Integer fid, Date date, Integer checkedQuantity, String username) {
        if (checkedQuantity == null) {
            return;
        }
        Date now = new Date();
        if (date == null) {
            date = dictService.getRecordDate(now);
        }
        //此处的fid应当校验是否为质检工单,但目前这个接口只有在质检app的上报质检记录页面用到,此页面已经校验过fid.
        RecordWorkOrderCountEntity countEntity = getByWorkOrderNumber(workOrder, fid, date);
        countEntity.setCheckedQuantity(checkedQuantity);
        countEntity.setUpdateBy(username);
        countEntity.setUpdateDate(now);
        editRepairRecords(countEntity);
    }

    @Override
    public RecordWorkOrderCountEntity getCountDetail(Integer id) {
        RecordWorkOrderCountEntity entity = this.getById(id);
        if (entity != null) {
            List<RecordWorkOrderCountEntity> list = new ArrayList<>();
            list.add(entity);
            dealQualityRecords(list);
        }
        return entity;
    }

    @Override
    public RecordWorkOrderCountEntity getMaintainByWorkOrderNumber(String workOrderNumber, Integer fid, Date recordDate, boolean bool) {
        RecordWorkOrderCountEntity countEntity = getOneRecordWorkOrderCount(workOrderNumber, fid, recordDate);
        WorkOrderEntity workOrderEntity = workOrderService.getSimpleWorkOrderByNumber(workOrderNumber);
        countEntity = existCountEntityAndSave(fid, recordDate, countEntity, workOrderEntity);
        //拿到物料名称和物料规格
        MaterialEntity materialEntity = materialService.getMaterialEntityByCode(workOrderEntity.getMaterialCode());
        countEntity.setMaterialFields(materialEntity);
        //完成数量---当前工单的完成数量
        countEntity.setFinishQuantity(workOrderEntity.getFinishCount().intValue());
        LambdaQueryWrapper<RecordWorkOrderCountEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RecordWorkOrderCountEntity::getWorkOrderNumber, workOrderEntity.getWorkOrderNumber())
                .eq(countEntity.getFid() != null, RecordWorkOrderCountEntity::getFid, countEntity.getFid())
                .isNull(countEntity.getFid() == null, RecordWorkOrderCountEntity::getFid);
        List<RecordWorkOrderCountEntity> countEntityList = this.list(queryWrapper);
        if (CollectionUtils.isEmpty(countEntityList)) {
            countEntity.setMaintainQuantitySum(0);
        } else {
            Integer maintainQuantitySum = countEntityList.stream().filter(s -> s.getMaintainQuantity() != null).mapToInt(RecordWorkOrderCountEntity::getMaintainQuantity).sum();
            //维修数量
            countEntity.setMaintainQuantitySum(maintainQuantitySum);
        }
        //不良数量---当前工单和工位对应的不良数量之和
        //加一个字段用于区分质检返工（单品）调用和其他业务调用
        LambdaQueryWrapper<RecordWorkOrderCountEntity> wrapper1 = new LambdaQueryWrapper<>();
        if (bool) {
            //质检返工（工单)不良数取值逻辑配置
            String value = businessConfigValueService.getValue(ConfigConstant.QUALITY_WORKSTATION_SINGLE_PRODUCT_INSPECTION_ENABLE);
            if (Constant.TRUES.equals(value)) {
                wrapper1.eq(RecordWorkOrderCountEntity::getWorkOrderNumber, workOrderEntity.getWorkOrderNumber());
            } else {
                String procedureIds = businessConfigValueService.getValue(ConfigConstant.QUALITY_WORKSTATION_SINGLE_PRODUCT_INSPECTION_PROCEDURE_NAME);
                //通过工单号及工序查询出工单对应生产订单下所有含有一下工序的工单
                List<String> workOrderNumbers = workOrderService.getWorkerNumbersByProcedureName(workOrderNumber, procedureIds);
                wrapper1.in(RecordWorkOrderCountEntity::getWorkOrderNumber, workOrderNumbers);
            }
        } else {
            wrapper1.eq(RecordWorkOrderCountEntity::getWorkOrderNumber, workOrderEntity.getWorkOrderNumber());
        }
        List<RecordWorkOrderCountEntity> recordWorkOrderCountEntityList = this.list(wrapper1);
        if (CollectionUtils.isEmpty(recordWorkOrderCountEntityList)) {
            countEntity.setDefectiveQuantitySum(0);
        } else {
            Integer defectiveQuantitySum = recordWorkOrderCountEntityList.stream().filter(s -> s.getDefectiveQuantity() != null).mapToInt(RecordWorkOrderCountEntity::getDefectiveQuantity).sum();
            //不良数量
            countEntity.setDefectiveQuantitySum(defectiveQuantitySum);
        }
        return countEntity;
    }

    private RecordWorkOrderCountEntity getOneRecordWorkOrderCount(String workOrderNumber, Integer fid, Date recordDate) {
        LambdaQueryWrapper<RecordWorkOrderCountEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecordWorkOrderCountEntity::getWorkOrderNumber, workOrderNumber)
                .eq(fid != null, RecordWorkOrderCountEntity::getFid, fid)
                .isNull(fid == null, RecordWorkOrderCountEntity::getFid)
                .eq(RecordWorkOrderCountEntity::getRecordDate, recordDate)
                .last("limit 1");
        return this.getOne(wrapper);
    }


    @Override
    public void exportStatementTemplate(HttpServletResponse response) throws IOException {
        ResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        Resource resource = resolver.getResource("classpath:template/defaultDefectStatementTemplate.xlsx");
        ExcelTemplateImportUtil.responseToClient(response, resource.getInputStream(), "质检报表默认模板" + Constant.XLSX);
    }

    /**
     * 用户上传报表模板
     *
     * @param file
     * @param username
     */
    @Override
    public void uploadStatementTemplate(MultipartFile file, String username) {
        if (file == null || file.isEmpty()) {
            throw new ResponseException(RespCodeEnum.IMPORT_FILE_IS_NULL);
        }
        //文件后缀判断
        String originalFilename = file.getOriginalFilename();
        if (!ExcelUtil.isExcelFile(originalFilename)) {
            throw new ResponseException(RespCodeEnum.PARSING_DATA_IS_EMPTY);
        }
        // 保存文件到fast-dfs
        String fileName = ReportFormConstant.DEFECT_STATEMENT_TEMPLATE;
        fastDfsClientService.uploadFile(file, username, fileName);
    }


}

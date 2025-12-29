package com.yelink.dfs.inner;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yelink.dfs.constant.DictTypeEnum;
import com.yelink.dfs.constant.station.PassStandardEnum;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderLineDayCountEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderUnqualifiedEntity;
import com.yelink.dfs.entity.screen.dto.PassRateDTO;
import com.yelink.dfs.entity.screen.dto.PassStandardDTO;
import com.yelink.dfs.mapper.common.DictMapper;
import com.yelink.dfs.mapper.manufacture.ProductionLineMapper;
import com.yelink.dfs.mapper.model.FacilitiesMapper;
import com.yelink.dfs.mapper.model.ModelMapper;
import com.yelink.dfs.mapper.order.RecordWorkOrderDayCountMapper;
import com.yelink.dfs.mapper.order.RecordWorkOrderUnqualifiedMapper;
import com.yelink.dfs.service.order.RecordWorkOrderLineDayCountService;
import com.yelink.dfscommon.api.dfs.QualityControlInterface;
import com.yelink.dfscommon.constant.ModelEnum;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.dfscommon.utils.MathUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.RestController;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author yejiarun
 * @description 质检分析
 * @Date 2021/07/28
 */
@Slf4j
@RestController
@AllArgsConstructor
public class QualityControlController implements QualityControlInterface {

    private ModelMapper modelMapper;
    private FacilitiesMapper facilitiesMapper;
    private ProductionLineMapper lineMapper;
    private RecordWorkOrderDayCountMapper dayCountMapper;
    private RecordWorkOrderUnqualifiedMapper unqualifiedMapper;
    private DictMapper dictMapper;
    private RecordWorkOrderLineDayCountService recordWorkOrderLineDayCountService;

    @Override
    public ResponseData getQCLine(String lineType, String start, String end, String lines, String materialCodes) {
        //先处理曲线
        LambdaQueryWrapper<RecordWorkOrderLineDayCountEntity> countWrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(start) && StringUtils.isNotBlank(end)) {
            countWrapper.between(RecordWorkOrderLineDayCountEntity::getTime, start, end);
        }
        if (StringUtils.isNotBlank(lines)) {
            List<String> lineIds = Arrays.stream(lines.split(",")).collect(Collectors.toList());
            countWrapper.in(RecordWorkOrderLineDayCountEntity::getLineId, lineIds);
        }
        if (StringUtils.isNotBlank(materialCodes)) {
            List<String> codes = Arrays.stream(materialCodes.split(",")).collect(Collectors.toList());
            countWrapper.in(RecordWorkOrderLineDayCountEntity::getMaterialCode, codes);
        }
        List<RecordWorkOrderLineDayCountEntity> entities = recordWorkOrderLineDayCountService.list(countWrapper);
        if (CollectionUtils.isEmpty(entities)) {
            return ResponseData.success();
        }
        //按天分组
        SimpleDateFormat format = new SimpleDateFormat(DateUtil.DATE_FORMAT);
        LinkedHashMap<String, List<RecordWorkOrderLineDayCountEntity>> dayCountMap = entities.stream()
                .collect(Collectors.groupingBy(o -> format.format(o.getTime()), LinkedHashMap::new, Collectors.toList()));
        Map<String, PassRateDTO> dayPassRate = calculatePassRate(dayCountMap, new LinkedHashMap<>());

        //按型号分组
        Map<String, List<RecordWorkOrderLineDayCountEntity>> materialCodeMap = entities.stream()
                .filter(o -> o.getMaterialCode() != null)
                .collect(Collectors.groupingBy(RecordWorkOrderLineDayCountEntity::getMaterialCode));
        Map<String, PassRateDTO> materialCodePassRate = calculatePassRate(materialCodeMap, new HashMap<>());

        //处理不良分布
        //通过产线Id,检测工位条件获取fids
        Set<Integer> lineIdSet = entities.stream().map(RecordWorkOrderLineDayCountEntity::getLineId).collect(Collectors.toSet());
        if (CollectionUtils.isEmpty(lineIdSet)) {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("dateLine", dayPassRate);
            jsonObject.put("codeLine", materialCodePassRate);
            jsonObject.put("passRateName", "直通率");
            jsonObject.put("finalPassRateName", "最终良率");
            return ResponseData.success(jsonObject);
        }
        LambdaQueryWrapper<FacilitiesEntity> facilitiesWrapper = new LambdaQueryWrapper<>();
        facilitiesWrapper.select(FacilitiesEntity::getFid, FacilitiesEntity::getModelId)
                .eq(FacilitiesEntity::getIsDefective, true)
                .in(FacilitiesEntity::getProductionLineId, lineIdSet);
        List<FacilitiesEntity> facilitiesEntities = facilitiesMapper.selectList(facilitiesWrapper);
        Set<Integer> fidSet = facilitiesEntities.stream().map(FacilitiesEntity::getFid).collect(Collectors.toSet());

        LambdaQueryWrapper<RecordWorkOrderUnqualifiedEntity> unqualifiedWrapper = new LambdaQueryWrapper<>();
        //工位
        if (!CollectionUtils.isEmpty(fidSet)) {
            unqualifiedWrapper.in(RecordWorkOrderUnqualifiedEntity::getFid, fidSet);
        }
        //物料编号
        if (StringUtils.isNotBlank(materialCodes)) {
            List<String> codes = Arrays.stream(materialCodes.split(",")).collect(Collectors.toList());
            unqualifiedWrapper.in(RecordWorkOrderUnqualifiedEntity::getMaterialCode, codes);
        }
        //时间
        if (StringUtils.isNotBlank(start) && StringUtils.isNotBlank(end)) {
            LocalDate startDate = LocalDate.parse(start);
            LocalDateTime startTime = LocalDateTime.of(startDate, LocalTime.MIN);
            String startStr = startTime.format(DateTimeFormatter.ofPattern(DateUtil.DATETIME_FORMAT));
            LocalDate endDate = LocalDate.parse(end);
            LocalDateTime endTime = LocalDateTime.of(endDate, LocalTime.MAX);
            String endStr = endTime.format(DateTimeFormatter.ofPattern(DateUtil.DATETIME_FORMAT));
            unqualifiedWrapper.between(RecordWorkOrderUnqualifiedEntity::getCreateDate, startStr, endStr);
        }
        List<RecordWorkOrderUnqualifiedEntity> unqualifiedEntities = unqualifiedMapper.selectList(unqualifiedWrapper);
        Map<String, Long> unqualifiedMap = unqualifiedEntities.stream().collect(Collectors.groupingBy(RecordWorkOrderUnqualifiedEntity::getAbnormalName, Collectors.counting()));
        //查询不良原因种类，并按modelId分组
        Set<Integer> modelIdSet = facilitiesEntities.stream().map(FacilitiesEntity::getModelId).collect(Collectors.toSet());
        List<String> modelIdStr = modelIdSet.stream().map(x -> x + "").collect(Collectors.toList());
        LambdaQueryWrapper<DictEntity> dictWrapper = new LambdaQueryWrapper<>();
        dictWrapper.eq(DictEntity::getType, DictTypeEnum.ABNORMAL_NAME.getType()).in(DictEntity::getDes, modelIdStr);
        List<DictEntity> dictEntities = dictMapper.selectList(dictWrapper);
        if (CollectionUtils.isEmpty(dictEntities)) {
            return ResponseData.success();
        }
        Map<Integer, List<DictEntity>> typeMap = dictEntities.stream().collect(Collectors.groupingBy(o -> Integer.valueOf(o.getDes())));
        //查找检测工位model的名称，并转为名称-modelId的map
        LambdaQueryWrapper<ModelEntity> modelWrapper = new LambdaQueryWrapper<>();
        modelWrapper.eq(ModelEntity::getType, ModelEnum.FACILITY.getType()).in(ModelEntity::getId, modelIdSet);
        List<ModelEntity> modelEntities = modelMapper.selectList(modelWrapper);
        if (CollectionUtils.isEmpty(modelEntities)) {
            return ResponseData.success();
        }
        Map<String, Integer> facModelNameMap = modelEntities.stream().collect(Collectors.toMap(ModelEntity::getName, ModelEntity::getId));
        Map<String, Long> electronMap = new HashMap<>();
        Map<String, Long> outwardMap = new HashMap<>();
        //匹配检测工位modelId的名称
        for (Map.Entry<String, Integer> entry : facModelNameMap.entrySet()) {
            String name = entry.getKey();
            Integer modelId = entry.getValue();
            if (name.contains("电测")) {
                if (typeMap.containsKey(modelId)) {
                    electronMap = typeMap.get(modelId).stream().collect(Collectors.toMap(DictEntity::getName, o -> 0L));
                }
            }
            if (name.contains("外观")) {
                outwardMap = typeMap.get(modelId).stream().collect(Collectors.toMap(DictEntity::getName, o -> 0L));
            }
        }
        if (!CollectionUtils.isEmpty(electronMap)) {
            for (String type : electronMap.keySet()) {
                if (unqualifiedMap.containsKey(type)) {
                    electronMap.put(type, unqualifiedMap.get(type));
                }
            }
        }
        if (!CollectionUtils.isEmpty(outwardMap)) {
            for (String type : outwardMap.keySet()) {
                if (unqualifiedMap.containsKey(type)) {
                    outwardMap.put(type, unqualifiedMap.get(type));
                }
            }
        }
        //获取直通率标准
        PassStandardDTO passStandard = getPassStandradByType(lineType);

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("dateLine", dayPassRate);
        jsonObject.put("codeLine", materialCodePassRate);
        jsonObject.put("passRateName", "直通率");
        jsonObject.put("finalPassRateName", "最终良率");
        jsonObject.put("electronMap", electronMap);
        if (!"fog".equals(lineType)) {
            jsonObject.put("outwardMap", outwardMap);
        }
        jsonObject.put("dateStandard", passStandard.getDateStandard());
        jsonObject.put("materialStandard", passStandard.getMaterialStandard());

        return ResponseData.success(jsonObject);
    }

    private PassStandardDTO getPassStandradByType(String lineType) {

        LambdaQueryWrapper<DictEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DictEntity::getType, PassStandardEnum.PASS_STANDARD.getCode());
        wrapper.eq(DictEntity::getUnit, lineType);
        List<DictEntity> list = dictMapper.selectList(wrapper);
        PassStandardDTO build = PassStandardDTO.builder()
                .dateStandardName(PassStandardEnum.DATE_STANDARD.getName())
                .materialStandardName(PassStandardEnum.MATERIAL_STANDARD.getName())
                .lineType(lineType)
                .build();
        if (CollectionUtils.isEmpty(list)) {
            return build;
        }
        Map<String, String> collect = list.stream().collect(Collectors.toMap(DictEntity::getCode, DictEntity::getUrl));
        if (collect.containsKey(PassStandardEnum.DATE_STANDARD.getCode())) {
            String s = collect.get(PassStandardEnum.DATE_STANDARD.getCode());
            build.setDateStandard(Double.valueOf(s));
        }
        if (collect.containsKey(PassStandardEnum.MATERIAL_STANDARD.getCode())) {
            String s = collect.get(PassStandardEnum.MATERIAL_STANDARD.getCode());
            build.setMaterialStandard(Double.valueOf(s));
        }
        return build;
    }

    private Map<String, PassRateDTO> calculatePassRate(Map<String, List<RecordWorkOrderLineDayCountEntity>> inputMap, Map<String, PassRateDTO> outputMap) {
        for (Map.Entry<String, List<RecordWorkOrderLineDayCountEntity>> entry : inputMap.entrySet()) {
            List<RecordWorkOrderLineDayCountEntity> countEntities = entry.getValue();
            double count = countEntities.stream().filter(o -> o.getCount() != null).mapToDouble(RecordWorkOrderLineDayCountEntity::getCount).sum();
            double unqualified = countEntities.stream().filter(o -> o.getUnqualified() != null).mapToDouble(RecordWorkOrderLineDayCountEntity::getUnqualified).sum();
            //double RepairQualified = countEntities.stream().filter(o -> o.getRepairQualifiedNumber() != null).mapToDouble(RecordWorkOrderDayCountEntity::getRepairQualifiedNumber).sum();
            double passRate = 0.0;
            double finalPassRate = 0.0;
            if (count != 0) {
                passRate = MathUtil.divideDouble(count, count + unqualified, 4);
                passRate = MathUtil.round(passRate * 100, 4);
                //finalPassRate = MathUtil.divideDouble(count - unqualified + RepairQualified, count, 4);
                finalPassRate = MathUtil.divideDouble(count - unqualified, count, 4);
                finalPassRate = MathUtil.round(finalPassRate * 100, 4);
            }
            PassRateDTO dto = PassRateDTO.builder().passRate(passRate).finalPassRate(finalPassRate).build();
            outputMap.put(entry.getKey(), dto);
        }
        return outputMap;
    }

    @Override
    public ResponseData getLinesAndCodesByType(String lineType) {
        //查找记录表中的产线Id
        LambdaQueryWrapper<RecordWorkOrderLineDayCountEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(RecordWorkOrderLineDayCountEntity::getLineId, RecordWorkOrderLineDayCountEntity::getMaterialCode)
                .isNotNull(RecordWorkOrderLineDayCountEntity::getLineId);
        List<RecordWorkOrderLineDayCountEntity> countEntities = recordWorkOrderLineDayCountService.list(wrapper);
        Set<Integer> lineIds = countEntities.stream().map(RecordWorkOrderLineDayCountEntity::getLineId).collect(Collectors.toSet());
        //查询model表中名字含有lineType的产线model
        LambdaQueryWrapper<ModelEntity> modelWrapper = new LambdaQueryWrapper<>();
        modelWrapper.select(ModelEntity::getId).eq(ModelEntity::getType, ModelEnum.LINE.getType())
                .like(ModelEntity::getName, lineType);
        List<ModelEntity> modelEntities = modelMapper.selectList(modelWrapper);
        if (CollectionUtils.isEmpty(modelEntities)) {
            return ResponseData.success();
        }
        List<Integer> modelIds = modelEntities.stream().map(ModelEntity::getId).collect(Collectors.toList());
        //符合的modelId的产线
        LambdaQueryWrapper<ProductionLineEntity> lineWrapper = new LambdaQueryWrapper<>();
        lineWrapper.in(ProductionLineEntity::getProductionLineId, lineIds)
                .in(ProductionLineEntity::getModelId, modelIds);
        List<ProductionLineEntity> lineEntities = lineMapper.selectList(lineWrapper);
        if (CollectionUtils.isEmpty(lineEntities)) {
            return ResponseData.success();
        }

        //将名称-产线id的Map传给前台
        Map<String, Integer> collect = lineEntities.stream().collect(Collectors.toMap(ProductionLineEntity::getName, ProductionLineEntity::getProductionLineId));
        Set<String> materialCodeSet = countEntities.stream()
                .filter(o -> collect.values().contains(o.getLineId())).filter(o -> o.getMaterialCode() != null)
                .map(RecordWorkOrderLineDayCountEntity::getMaterialCode).collect(Collectors.toSet());
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("lines", collect);
        jsonObject.put("materialCodes", materialCodeSet);
        return ResponseData.success(jsonObject);
    }

    @Override
    public void setStandard(Object param) {
        PassStandardDTO dto = JacksonUtil.convertObject(param, PassStandardDTO.class);
        String lineType = dto.getLineType();
        Double dateStandard = dto.getDateStandard() == null ? 0.0 : dto.getDateStandard();
        Double materialStandard = dto.getMaterialStandard() == null ? 0.0 : dto.getMaterialStandard();
        boolean a = (dateStandard < materialStandard) ? (dateStandard < 0) : (materialStandard < 0);
        boolean b = (dateStandard > materialStandard) ? (dateStandard > 100) : (materialStandard > 100);
        if (a || b) {
            throw new ResponseException(RespCodeEnum.STANDARD_OUT_OF_RANGE);
        }
        String dateStandardStr = String.valueOf(dateStandard);
        String materialStandardStr = String.valueOf(materialStandard);
        String passStandardCode = PassStandardEnum.PASS_STANDARD.getCode();
        String dateStandardCode = PassStandardEnum.DATE_STANDARD.getCode();
        String materialStandardCode = PassStandardEnum.MATERIAL_STANDARD.getCode();

        LambdaQueryWrapper<DictEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DictEntity::getType, passStandardCode);
        wrapper.eq(DictEntity::getUnit, lineType);
        List<DictEntity> list = dictMapper.selectList(wrapper);
        if (CollectionUtils.isEmpty(list)) {
            DictEntity date = DictEntity.builder()
                    .type(passStandardCode)
                    .code(dateStandardCode)
                    .name(PassStandardEnum.DATE_STANDARD.getName())
                    .url(dateStandardStr)
                    .unit(lineType)
                    .build();
            dictMapper.insert(date);
            DictEntity material = DictEntity.builder()
                    .type(passStandardCode)
                    .code(materialStandardCode)
                    .name(PassStandardEnum.MATERIAL_STANDARD.getName())
                    .url(materialStandardStr)
                    .unit(lineType)
                    .build();
            dictMapper.insert(material);
            return;
        }
        Map<String, DictEntity> collect = list.stream().collect(Collectors.toMap(DictEntity::getCode, o -> o));
        if (collect.containsKey(dateStandardCode)) {
            DictEntity entity = collect.get(dateStandardCode);
            entity.setUrl(dateStandardStr);
            dictMapper.updateById(entity);
        }
        if (collect.containsKey(materialStandardCode)) {
            DictEntity entity = collect.get(materialStandardCode);
            entity.setUrl(materialStandardStr);
            dictMapper.updateById(entity);
        }
    }

    @Override
    public ResponseData getPassStandard(String lineType) {

        LambdaQueryWrapper<DictEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DictEntity::getType, PassStandardEnum.PASS_STANDARD.getCode());
        wrapper.eq(DictEntity::getUnit, lineType);
        List<DictEntity> list = dictMapper.selectList(wrapper);
        PassStandardDTO build = PassStandardDTO.builder()
                .dateStandardName(PassStandardEnum.DATE_STANDARD.getName())
                .materialStandardName(PassStandardEnum.MATERIAL_STANDARD.getName())
                .lineType(lineType)
                .dateStandard(null)
                .materialStandard(null)
                .build();
        if (CollectionUtils.isEmpty(list)) {
            return ResponseData.success(build);
        }
        Map<String, String> collect = list.stream().collect(Collectors.toMap(DictEntity::getCode, DictEntity::getUrl));
        if (collect.containsKey(PassStandardEnum.DATE_STANDARD.getCode())) {
            String s = collect.get(PassStandardEnum.DATE_STANDARD.getCode());
            build.setDateStandard(Double.valueOf(s));
        }
        if (collect.containsKey(PassStandardEnum.MATERIAL_STANDARD.getCode())) {
            String s = collect.get(PassStandardEnum.MATERIAL_STANDARD.getCode());
            build.setMaterialStandard(Double.valueOf(s));
        }
        return ResponseData.success(build);
    }
}

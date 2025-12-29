package com.yelink.dfs.service.impl.defect;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.constant.defect.DateRangeConstant;
import com.yelink.dfs.constant.defect.DefectStatementShowTypeEnum;
import com.yelink.dfs.constant.defect.DefectTypeDictEnum;
import com.yelink.dfs.entity.defect.dto.TypeEnumDTO;
import com.yelink.dfs.entity.defect.statement.DefectStatementSelectDTO;
import com.yelink.dfs.entity.defect.vo.DefectDistributionVO;
import com.yelink.dfs.entity.product.dto.MaterialEntitySelectDTO;
import com.yelink.dfs.entity.target.metrics.MetricsQualityLineMaterialDefectDailyEntity;
import com.yelink.dfs.manager.cube.CubeDTO;
import com.yelink.dfs.manager.cube.CubeQueryDTO;
import com.yelink.dfs.manager.cube.YelinkCubeJsInterface;
import com.yelink.dfs.mapper.target.metrics.MetricsLineMaterialDefectDailyMapper;
import com.yelink.dfs.service.defect.BaseTypeService;
import com.yelink.dfs.service.defect.DefectStatementService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.target.metrics.MetricsLineMaterialDefectDailyService;
import com.yelink.dfscommon.utils.ColumnUtil;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author zengzhengfu
 * @Date 2021-02-22 17:23
 */
@Service
@AllArgsConstructor
public class DefectStatementServiceImpl implements DefectStatementService {

    private YelinkCubeJsInterface cubeJsInterface;
    private BaseTypeService baseTypeService;
    private MetricsLineMaterialDefectDailyService metricsLineMaterialDefectDailyService;
    private MaterialService materialService;


    @Override
    public Page<MetricsQualityLineMaterialDefectDailyEntity> listByType(DefectStatementSelectDTO selectDTO) {
        convertDateStartAndEnd(selectDTO);
        //不良类型
        List<String> defectTypes = null;
        if (StringUtils.isNotBlank(selectDTO.getDefectTypeName())) {
            defectTypes = baseTypeService.getDefectTypesByLikeName(selectDTO.getDefectTypeName());
            if (CollectionUtils.isEmpty(defectTypes)) {
                return new Page<>();
            }
        }
        //筛选条件
        List<CubeQueryDTO.Filter> filters = CubeQueryDTO.Filter.queryBuilder()
                .contains(StringUtils.isNotBlank(selectDTO.getMaterialCode()), MetricsQualityLineMaterialDefectDailyEntity::getMaterialCode, selectDTO.getMaterialCode())
                .contains(StringUtils.isNotBlank(selectDTO.getMaterialName()), MetricsQualityLineMaterialDefectDailyEntity::getMaterialName, selectDTO.getMaterialName())
                .contains(StringUtils.isNotBlank(selectDTO.getLineName()), MetricsQualityLineMaterialDefectDailyEntity::getLineName, selectDTO.getLineName())
                .contains(StringUtils.isNotBlank(selectDTO.getDefectName()), MetricsQualityLineMaterialDefectDailyEntity::getDefectName, selectDTO.getDefectName())
                .inDateRange(StringUtils.isNoneBlank(selectDTO.getRecordDateStart(), selectDTO.getRecordDateEnd()), MetricsQualityLineMaterialDefectDailyEntity::getRecordDate, selectDTO.getRecordDateStart(), selectDTO.getRecordDateEnd())
                .equals(!CollectionUtils.isEmpty(defectTypes), MetricsQualityLineMaterialDefectDailyEntity::getDefectTypeCode, Objects.isNull(defectTypes) ? null : defectTypes.toArray())
                // 需要过滤质检为合格的数据
                .notEquals(true, MetricsQualityLineMaterialDefectDailyEntity::getDefectName, "合格")
                .queryBuild();
        //查询维度
        List<String> dimensions = DefectStatementShowTypeEnum.getFunctionsByShowType(selectDTO.getShowType()).stream().map(ColumnUtil::getTableNameJoinFieldName).collect(Collectors.toList());
        //排序
        List<String> orders = getOrders(MetricsQualityLineMaterialDefectDailyEntity::getRecordDate, "desc");
        //衡量字段
        List<String> measures = getMeasures(MetricsQualityLineMaterialDefectDailyEntity::getUnqualifiedQuantity);
        //处理分页
        Integer current = selectDTO.getCurrent();
        Integer size = selectDTO.getSize();
        Page<MetricsQualityLineMaterialDefectDailyEntity> page;
        if (current != null && size != null) {
            page = new Page<>(current, size);
        } else {
            page = new Page<>();
        }
        CubeQueryDTO queryDTO = new CubeQueryDTO(measures, dimensions, filters, Collections.singletonList(orders), current, size);
        CubeDTO data = cubeJsInterface.getData(queryDTO);
        List<CubeDTO.CuberResultDTO> results = data.getResults();
        List<MetricsQualityLineMaterialDefectDailyEntity> entities = new ArrayList<>();
        for (CubeDTO.CuberResultDTO resultDTO : results) {
            List<JSONObject> result = resultDTO.getData();
            if (!CollectionUtils.isEmpty(result)) {
                entities = result.stream().map(o -> CubeDTO.convertToEntity(o, MetricsQualityLineMaterialDefectDailyEntity.class)).collect(Collectors.toList());
            }
            if (resultDTO.getTotal()!=null){
                page.setTotal(resultDTO.getTotal());
            }
        }
        // 查询所有不良类型
        Map<String, String> defectTypeNameMap = baseTypeService.getTypeList(DefectTypeDictEnum.DEFECT_TYPE.getCode(), null)
                .stream().collect(Collectors.toMap(TypeEnumDTO::getCode, TypeEnumDTO::getName));
        for (MetricsQualityLineMaterialDefectDailyEntity entity : entities) {
            entity.setDefectTypeName(defectTypeNameMap.get(entity.getDefectTypeCode()));
        }
        page.setRecords(entities);
        return page;
    }

    private void convertDateStartAndEnd(DefectStatementSelectDTO selectDTO) {
        String dateRange = selectDTO.getDateRange();
        if (StringUtils.isNotBlank(dateRange)) {
            String start = null, end = null;
            if (DateRangeConstant.TODAY.equals(dateRange)) {
                start = LocalDateTime.of(LocalDate.now(), LocalTime.MIN).format(DateTimeFormatter.ofPattern(DateUtil.DATETIME_FORMAT));
                end = LocalDateTime.of(LocalDate.now(), LocalTime.MAX).format(DateTimeFormatter.ofPattern(DateUtil.DATETIME_FORMAT));
            }
            if (DateRangeConstant.YESTERDAY.equals(dateRange)) {
                start = LocalDateTime.of(LocalDate.now().minusDays(1), LocalTime.MIN).format(DateTimeFormatter.ofPattern(DateUtil.DATETIME_FORMAT));
                end = LocalDateTime.of(LocalDate.now().minusDays(1), LocalTime.MAX).format(DateTimeFormatter.ofPattern(DateUtil.DATETIME_FORMAT));
            }
            if (DateRangeConstant.LAST_SEVEN_DAYS.equals(dateRange)) {
                start = LocalDateTime.of(LocalDate.now().minusDays(7), LocalTime.MIN).format(DateTimeFormatter.ofPattern(DateUtil.DATETIME_FORMAT));
                end = LocalDateTime.of(LocalDate.now().minusDays(1), LocalTime.MAX).format(DateTimeFormatter.ofPattern(DateUtil.DATETIME_FORMAT));
            }
            if (DateRangeConstant.LAST_THIRTY_DAYS.equals(dateRange)) {
                start = LocalDateTime.of(LocalDate.now().minusDays(30), LocalTime.MIN).format(DateTimeFormatter.ofPattern(DateUtil.DATETIME_FORMAT));
                end = LocalDateTime.of(LocalDate.now().minusDays(1), LocalTime.MAX).format(DateTimeFormatter.ofPattern(DateUtil.DATETIME_FORMAT));
            }
            selectDTO.setRecordDateStart(start);
            selectDTO.setRecordDateEnd(end);
        }
    }

    private List<String> getMeasures(SFunction<MetricsQualityLineMaterialDefectDailyEntity, ?> function) {
        List<String> orders = new ArrayList<>();
        orders.add(ColumnUtil.getTableNameJoinFieldName(function));
        return orders;
    }

    private List<String> getOrders(SFunction<MetricsQualityLineMaterialDefectDailyEntity, ?> function, String sort) {
        List<String> orders = new ArrayList<>();
        orders.add(ColumnUtil.getTableNameJoinFieldName(function));
        orders.add(sort);
        return orders;
    }


    @Override
    public Page<DefectDistributionVO> listDefectDistribution(DefectStatementSelectDTO selectDTO) {
        if (StringUtils.isNotBlank(selectDTO.getMaterialCode()) || StringUtils.isNotBlank(selectDTO.getMaterialName())) {
            MaterialEntitySelectDTO materialEntitySelect = new MaterialEntitySelectDTO();
            materialEntitySelect.setCode(selectDTO.getMaterialCode());
            materialEntitySelect.setName(selectDTO.getMaterialName());
            List<String> materialCodes = materialService.materialCodesByMaterialFields(materialEntitySelect);
            if (CollectionUtils.isEmpty(materialCodes)) {
                return new Page<>();
            }
            selectDTO.setMaterialCodes(materialCodes);
        }
        //不良类型
        if (StringUtils.isNotBlank(selectDTO.getDefectTypeName())) {
            List<String> defectTypes = baseTypeService.getDefectTypesByLikeName(selectDTO.getDefectTypeName());
            if (CollectionUtils.isEmpty(defectTypes)) {
                return new Page<>();
            }
            selectDTO.setDefectTypes(defectTypes);
        }

        MetricsLineMaterialDefectDailyMapper mapper = (MetricsLineMaterialDefectDailyMapper) metricsLineMaterialDefectDailyService.getBaseMapper();
        Page<DefectDistributionVO> pageData = mapper.listDefectDistribution(selectDTO, new Page<>(selectDTO.getCurrent(), selectDTO.getSize()));

        return pageData;
    }
}



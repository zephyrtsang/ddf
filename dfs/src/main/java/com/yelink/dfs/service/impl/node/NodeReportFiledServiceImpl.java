package com.yelink.dfs.service.impl.node;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.node.NodeFieldInputTypeEnum;
import com.yelink.dfs.entity.node.NodeReportFiledEntity;
import com.yelink.dfs.entity.node.dto.FieldValueDTO;
import com.yelink.dfs.mapper.node.NodeReportFiledMapper;
import com.yelink.dfs.service.node.NodeReportFiledService;
import com.yelink.dfscommon.constant.CommonEnum;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author xiong
 * @Date 2022-04-25 15:49
 */
@Service
@AllArgsConstructor
public class NodeReportFiledServiceImpl extends ServiceImpl<NodeReportFiledMapper, NodeReportFiledEntity> implements NodeReportFiledService {

    /**
     * 获取上报子类型列表
     *
     * @return
     */
    @Override
    public List<CommonEnum> getSubReportTypeList() {
        List<NodeReportFiledEntity> list = this.list();
        Map<String, String> map = list.stream().filter(o -> o.getType() != null && o.getTypeName() != null)
                .collect(Collectors.toMap(NodeReportFiledEntity::getType, NodeReportFiledEntity::getTypeName, (o1, o2) -> o2));
        Set<Map.Entry<String, String>> entries = map.entrySet();
        List<CommonEnum> enums = new ArrayList<>();
        entries.forEach(o -> enums.add(CommonEnum.builder().type(o.getKey()).name(o.getValue()).build()));
        return enums;
    }

    /**
     * 通过上报子类型获取字段列表
     *
     * @param reportSubType
     * @return
     */
    @Override
    public List<FieldValueDTO> getListByType(String reportSubType) {
        if (StringUtils.isBlank(reportSubType)) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<NodeReportFiledEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NodeReportFiledEntity::getType, reportSubType);
        List<NodeReportFiledEntity> list = this.list(wrapper);
        return list.stream().map(entity -> FieldValueDTO.builder()
                .name(entity.getFiledName())
                .dataSource(entity.getDataSource())
                .type(entity.getInputType())
                .build()).collect(Collectors.toList());
    }

    /**
     * 通过类型获取名称
     *
     * @param reportSubType
     * @return
     */
    @Override
    public String getTypeNameByType(String reportSubType) {
        if (StringUtils.isBlank(reportSubType)) {
            return null;
        }
        LambdaQueryWrapper<NodeReportFiledEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NodeReportFiledEntity::getType, reportSubType)
                .last("limit 1");
        NodeReportFiledEntity entity = this.getOne(wrapper);
        String name = null;
        if (entity != null) {
            name = entity.getTypeName();
        }
        return name;
    }

    /**
     * 合成日期字段
     *
     * @param list
     * @return
     */
    @Override
    public List<FieldValueDTO> makeUpDateField(List<FieldValueDTO> list) {
        if (CollectionUtils.isEmpty(list)) {
            return list;
        }
        Map<String, FieldValueDTO> map = new HashMap<>();
        list.forEach(o -> map.put(o.getName(), o));
        FieldValueDTO planStart = map.get("计划开始时间");
        FieldValueDTO planEnd = map.get("计划完成时间");
        String plan = getDateString(planStart) + "至" + getDateString(planEnd);
        FieldValueDTO planDto = FieldValueDTO.builder()
                .name("计划时间")
                .value(plan)
                .type(NodeFieldInputTypeEnum.TEXT.getCode())
                .build();
        FieldValueDTO actualStart = map.get("实际开始时间");
        FieldValueDTO actualEnd = map.get("实际完成时间");
        String actual = getDateString(actualStart) + "至" + getDateString(actualEnd);
        FieldValueDTO actualDto = FieldValueDTO.builder()
                .name("实际时间")
                .value(actual)
                .type(NodeFieldInputTypeEnum.TEXT.getCode())
                .build();
        int planIndex = !list.contains(planStart) ? 0 : list.indexOf(planStart);
        list.remove(planStart);
        list.remove(planEnd);
        list.remove(actualStart);
        list.remove(actualEnd);
        list.add(planIndex, planDto);
        list.add(planIndex + 1, actualDto);
        return list;
    }

    /**
     * 处理工时字段
     *
     * @param list
     * @return
     */
    @Override
    public List<FieldValueDTO> makeUpHourField(List<FieldValueDTO> list) {
        if (CollectionUtils.isEmpty(list)) {
            return list;
        }
        Map<String, FieldValueDTO> map = new HashMap<>();
        list.forEach(o -> map.put(o.getName(), o));
        String planHour = "计划工时";
        if (map.containsKey(planHour)) {
            FieldValueDTO dto = map.get(planHour);
            dto.setName("工时");
        }
        String actualHour = "实际工时";
        if (map.containsKey(actualHour)) {
            FieldValueDTO dto = map.get(actualHour);
            dto.setName("工时");
        }
        return list;
    }

    /**
     * 去掉年份
     *
     * @param dto
     * @return
     */
    private String getDateString(FieldValueDTO dto) {
        String dateStr = dto == null || StringUtils.isBlank(dto.getValue()) ? "--" : dto.getValue();
        dateStr = dateStr.length() == DateUtil.DATE_FORMAT.length() ? dateStr.substring(5) : dateStr;
        return dateStr;
    }

}

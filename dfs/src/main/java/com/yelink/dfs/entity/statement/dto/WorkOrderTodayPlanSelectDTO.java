package com.yelink.dfs.entity.statement.dto;

import com.yelink.dfs.entity.model.dto.ProductBasicUnitDTO;
import com.yelink.dfscommon.constant.model.WorkCenterTypeEnum;
import com.yelink.dfscommon.dto.CommSelectPageDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author 孙武
 * @date 2023/07/31 12:00
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderTodayPlanSelectDTO extends CommSelectPageDTO {

    private ProductionDailyDTO.TimeRange timeRange;

    /**
     * 生产基本单元查询对象
     */
    private List<ProductBasicUnitDTO> productBasicUnitDTOS;

    private List<Integer> lineIds;
    private List<Integer> deviceIds;
    private List<Integer> teamIds;

    private List<Integer> workCenterIds;

    public void format() {
        this.lineIds = Optional.ofNullable(productBasicUnitDTOS).orElse(Collections.emptyList())
                .stream()
                .filter(e -> WorkCenterTypeEnum.LINE.getCode().equals(e.getWorkCenterType()))
                .map(ProductBasicUnitDTO::getId)
                .collect(Collectors.toList());
        this.deviceIds = Optional.ofNullable(productBasicUnitDTOS).orElse(Collections.emptyList())
                .stream()
                .filter(e -> WorkCenterTypeEnum.DEVICE.getCode().equals(e.getWorkCenterType()))
                .map(ProductBasicUnitDTO::getId)
                .collect(Collectors.toList());
        this.teamIds = Optional.ofNullable(productBasicUnitDTOS).orElse(Collections.emptyList())
                .stream()
                .filter(e -> WorkCenterTypeEnum.TEAM.getCode().equals(e.getWorkCenterType()))
                .map(ProductBasicUnitDTO::getId)
                .collect(Collectors.toList());
    }
}

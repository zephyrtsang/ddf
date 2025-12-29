package com.yelink.dfs.entity.order.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderBasicUnitQueryDTO {

    private UnitInfo lineUnit;

    private UnitInfo teamUnit;

    private UnitInfo deviceUnit;

    @Data
    @Builder
    @ToString
    @AllArgsConstructor
    @NoArgsConstructor
    public static class UnitInfo {
        private List<Integer> ids;
        private Boolean isInput;
    }
    public static WorkOrderBasicUnitQueryDTO buildLine(List<Integer> ids, Boolean isInput) {
        return WorkOrderBasicUnitQueryDTO.builder()
            .lineUnit(
                UnitInfo.builder()
                    .ids(ids)
                    .isInput(isInput)
                    .build())
            .build();
    }
    public static WorkOrderBasicUnitQueryDTO buildDevice(List<Integer> ids, Boolean isInput) {
        return WorkOrderBasicUnitQueryDTO.builder()
                .deviceUnit(
                        UnitInfo.builder()
                                .ids(ids)
                                .isInput(isInput)
                                .build())
                .build();
    }
    public static WorkOrderBasicUnitQueryDTO buildTeam(List<Integer> ids, Boolean isInput) {
        return WorkOrderBasicUnitQueryDTO.builder()
                .teamUnit(
                        UnitInfo.builder()
                                .ids(ids)
                                .isInput(isInput)
                                .build())
                .build();
    }
} 
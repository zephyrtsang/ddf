package com.yelink.dfs.open.v1.capacity.dto;

import com.yelink.dfs.entity.capacity.CapacityEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.utils.SpringUtil;
import com.yelink.dfscommon.constant.model.WorkCenterTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.Objects;

/**
 * @author liangyurong
 * @date 2022-09-19
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CapacityInsertDTO {

    /**
     * 主键id
     */
    @Schema(description = "主键id，更新时必填")
    private Integer capacityId;

    /**
     * 厂区编码
     */
    @Schema(description = "厂区编码")
    private String areaCode;

    /**
     * 工作中心id
     */
    @Schema(description = "工作中心id")
    private Integer workCenterId;

    /**
     * 工作中心类型
     */
    @Schema(description = "工作中心类型（设备device,制造单元line,班组team）")
    private String workCenterType;

    /**
     * 生产基本单元id
     */
    @Schema(description = "production_basic_unit_id")
    private Integer productionBasicUnitId;

    /**
     * 生产基本单元编号
     */
    @Schema(description = "production_basic_unit_code")
    private String productionBasicUnitCode;

    /**
     * 生产基本单元名称
     */
    @Schema(description = "production_basic_unit_name")
    private String productionBasicUnitName;

    /**
     * 产能
     */
    @Schema(description = "产能",requiredMode = Schema.RequiredMode.REQUIRED)
    private Double capacity;

    /**
     * 物料id
     */
    @Schema(description = "物料id")
    private Integer materialId;

    /**
     * 物料类型
     */
    @Schema(description = "物料类型")
    private Integer materialType;

    /**
     * 产能单位
     */
    @Schema(description = "产能单位（每小时perHour，每班次perTeam）")
    private String capacityUnit = "每小时perHour";

    /**
     * 人均产能
     */
    @Schema(description = "人均产能")
    private Double capacityPerPerson;


    public static CapacityEntity convertToEntity(CapacityInsertDTO dto) {
        MaterialService materialService = SpringUtil.getBean(MaterialService.class);
        MaterialEntity materialEntity = Objects.nonNull(dto.getMaterialId()) ? materialService.getById(dto.getMaterialId()) : null;

        return  CapacityEntity.builder()
                .capacityId(dto.getCapacityId())
                .areaCode(dto.getAreaCode())
                .workCenterId(dto.getWorkCenterId())
                .workCenterType(dto.getWorkCenterType())
                .workCenterTypeName(WorkCenterTypeEnum.getNameByCode(dto.getWorkCenterType()))
                .productionBasicUnitId(dto.getProductionBasicUnitId())
                .productionBasicUnitCode(dto.getProductionBasicUnitCode())
                .productionBasicUnitName(dto.getProductionBasicUnitName())
                .materialId(dto.getMaterialId())
                .materialCode(Objects.nonNull(materialEntity) ? materialEntity.getCode() : null)
                .materialType(Objects.nonNull(materialEntity) ? materialEntity.getType() : dto.getMaterialType())
                .capacity(dto.getCapacity())
                .capacityUnit(dto.getCapacityUnit())
                .capacityPerPerson(dto.getCapacityPerPerson())
                .unitType(1)
                .createTime(new Date())
                .updateTime(new Date())
                .materialFields(materialEntity)
                .build();
    }

}

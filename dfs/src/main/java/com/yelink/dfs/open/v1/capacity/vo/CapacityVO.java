package com.yelink.dfs.open.v1.capacity.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.capacity.CapacityEntity;
import com.yelink.dfscommon.constant.model.WorkCenterTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * 产能列表
 * @author liangyurong
 * @date 2022-09-19 11:55
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CapacityVO {
    /**
     * 主键id
     */
    private Integer capacityId;

//    /**
//     * 产线id
//     */
//    private Integer lineId;
//
//    /**
//     * 产线编号
//     */
//    private String lineCode;
//
//    /**
//     * 产线名称
//     */
//    private String lineName;

    /**
     * 工作中心类型
     */
    @TableField(value = "work_center_type")
    private String workCenterType;

    /**
     * 工作中心类型
     */
    @TableField(exist = false)
    private String workCenterTypeName;

    /**
     * 生产基本单元id
     */
    @TableField(value = "production_basic_unit_id")
    private Integer productionBasicUnitId;

    /**
     * 生产基本单元编号
     */
    @TableField(value = "production_basic_unit_code")
    private String productionBasicUnitCode;

    /**
     * 生产基本单元名称
     */
    @TableField(value = "production_basic_unit_name")
    private String productionBasicUnitName;

    /**
     * 资源类型名称
     */
    @TableField(exist = false)
    private String resourceTypeName;

    /**
     * 物料id
     */
    private Integer materialId;

    /**
     * 物料编号
     */
    private String materialCode;


    /**
     * 产能
     */
    private Double capacity;

    /**
     * 单位类型(第一单位，第二单位)
     */
    private Integer unitType;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 修改人
     */
    private String updateBy;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 修改时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 产品名称
     */
    private String name;

    public static CapacityVO convertToVo(CapacityEntity entity) {
        return  CapacityVO.builder()
                .capacityId(entity.getCapacityId())
                .workCenterType(entity.getWorkCenterType())
                .workCenterTypeName(WorkCenterTypeEnum.getNameByCode(entity.getWorkCenterType()))
                .productionBasicUnitId(entity.getProductionBasicUnitId())
                .productionBasicUnitCode(entity.getProductionBasicUnitCode())
                .productionBasicUnitName(entity.getProductionBasicUnitName())
                .materialId(entity.getMaterialId())
                .materialCode(entity.getMaterialCode())
                .capacity(entity.getCapacity())
                .unitType(entity.getUnitType())
                .createBy(entity.getCreateBy())
                .updateBy(entity.getUpdateBy())
                .createTime(entity.getCreateTime())
                .updateTime(entity.getUpdateTime())
                .name(entity.getMaterialFields() == null ? null : entity.getMaterialFields().getName())
                .build();
    }


}

package com.yelink.dfs.entity.capacity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.yelink.dfs.entity.product.MaterialEntity;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.dfscommon.constant.CapacityUnitEnum;
import com.yelink.dfscommon.constant.model.WorkCenterTypeEnum;
import com.yelink.oplog.annotation.OpLogField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * @author xiong
 * @Date 2021-08-18 16:12
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_capacity")
// @LogTag(bean = "capacityServiceImpl", method = "getDetail", param = "capacityId")
public class CapacityEntity extends Model<CapacityEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId(value = "capacity_id", type = IdType.AUTO)
    @OpLogField(name = "id", isKey = true)
    private Integer capacityId;

    /**
     * 厂区编码
     */
    @TableField(value = "area_code")
    @OpLogField(name = "厂区编码")
    private String areaCode;

    /**
     * 厂区名称
     */
    @TableField(exist = false)
    private String areaName;

    /**
     * 工作中心id
     */
    @TableField(value = "work_center_id")
    @OpLogField(name = "工作中心id")
    private Integer workCenterId;

    /**
     * 工作中心名称
     */
    @TableField(exist = false)
    private String workCenterName;

    /**
     * 工作中心类型
     */
    @TableField(value = "work_center_type")
    @OpLogField(name = "工作中心类型", enumClass = WorkCenterTypeEnum.class)
    private String workCenterType;

    /**
     * 工作中心类型
     */
    @TableField(exist = false)
    private String workCenterTypeName;

    /**
     * 生产基本单元类型编码
     */
    @TableField(value = "production_basic_unit_type")
    @OpLogField(name = "生产基本单元类型编码")
    private Integer productionBasicUnitType;

    /**
     * 生产基本单元类型名称
     */
    @TableField(value = "production_basic_unit_type_name")
    @OpLogField(name = "生产基本单元类型名称")
    private String productionBasicUnitTypeName;

    /**
     * 生产基本单元id
     */
    @TableField(value = "production_basic_unit_id")
    @OpLogField(name = "生产基本单元id")
    private Integer productionBasicUnitId;

    /**
     * 生产基本单元编号
     */
    @TableField(value = "production_basic_unit_code")
    @OpLogField(name = "生产基本单元编号")
    private String productionBasicUnitCode;

    /**
     * 生产基本单元名称
     */
    @TableField(value = "production_basic_unit_name")
    @OpLogField(name = "生产基本单元名称")
    private String productionBasicUnitName;

    /**
     * 物料类型
     */
    @TableField(value = "material_type")
    @OpLogField(name = "物料类型")
    private Integer materialType;

    /**
     * 物料类型名称
     */
    @TableField(exist = false)
    private String materialTypeName;

    /**
     * 物料id
     */
    @TableField(value = "material_id")
    private Integer materialId;

    /**
     * 物料编号
     */
    @TableField(value = "material_code")
    // @LogTag(name = "物料编号")
    @OpLogField(name = "物料编号")
    private String materialCode;

    /**
     * 物料名称
     */
    @TableField(exist = false)
    private String materialName;

    /**
     * 产能
     */
    @TableField(value = "capacity")
    // @LogTag(name = "产能")
    @OpLogField(name = "产能")
    private Double capacity;

    /**
     * 单位类型
     */
    @TableField(value = "unit_type")
    // @LogTag(name = "物料单位(第一单位，第二单位)")
    @OpLogField(name = "物料单位类型")
    private Integer unitType;

    /**
     * 产能单位
     */
    @TableField(value = "capacity_unit")
    // @LogTag(name = "产能单位")
    @OpLogField(name = "产能单位", enumClass = CapacityUnitEnum.class)
    private String capacityUnit;

    /**
     * 产能单位名称
     */
    @TableField(exist = false)
    // @LogTag(name = "产能单位名称")
    private String capacityUnitName;

    /**
     * 理论人员数
     */
    @TableField(value = "theory_staff_num")
    // @LogTag(name = "理论人员数")
    @OpLogField(name = "理论人员数")
    private Integer theoryStaffNum;
    /**
     * 创建人
     */
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 修改人
     */
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 修改时间
     */
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 物料字段
     */
    @TableField(exist = false)
    private MaterialEntity materialFields;

    /**
     * 人均产能
     */
    @TableField(value = "capacity_per_person")
    @OpLogField(name = "人均产能")
    private Double capacityPerPerson;


    @Override
    public Serializable pkVal() {
        return this.capacityId;
    }

    public class Insert {
    }

    public class Update {
    }
}

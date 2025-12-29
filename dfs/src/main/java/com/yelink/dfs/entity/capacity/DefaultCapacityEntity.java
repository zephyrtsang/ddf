package com.yelink.dfs.entity.capacity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.yelink.dfs.entity.product.MaterialEntity;
// import com.yelink.dfscommon.annotation.LogTag;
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
@TableName("dfs_default_capacity")
// @LogTag(bean = "defaultCapacityServiceImpl", method = "getById", param = "id")
public class DefaultCapacityEntity extends Model<DefaultCapacityEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 工作中心类型
     */
    @TableField(value = "work_center_type")
    private String workCenterType;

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
     * 产能
     */
    @TableField(value = "capacity")
    // @LogTag(name = "产能")
    @OpLogField(name = "产能")
    private Integer capacity;

    /**
     * 理论人员数
     */
    @TableField(value = "theory_staff_num")
    // @LogTag(name = "理论人员数")
    @OpLogField(name = "理论人员数")
    private Integer theoryStaffNum;

    /**
     * 人均产能
     */
    @TableField(value = "capacity_per_person")
    private Double capacityPerPerson;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

    public class Insert {
    }

    public class Update {
    }
}

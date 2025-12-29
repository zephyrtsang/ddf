package com.yelink.dfs.entity.user;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @description: 角色-生产基本单元中间表
 * @author: Chensn
 * @time: 2022/6/7
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("sys_role_production_basic_unit")
public class SysRoleProductionBasicUnitEntity extends Model<SysRoleProductionBasicUnitEntity> {
    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 角色id
     */
    @TableField(value = "role_id")
    private Integer roleId;

    /**
     * 工作中心ID
     */
    @TableField(value = "work_center_id")
    private Integer workCenterId;

    /**
     * 生产基本单元id
     */
    @TableField(value = "production_basic_unit_id")
    private Integer productionBasicUnitId;

    /**
     * 生产基本单元类型
     */
    @TableField(value = "production_basic_unit_type")
    private String productionBasicUnitType;

}

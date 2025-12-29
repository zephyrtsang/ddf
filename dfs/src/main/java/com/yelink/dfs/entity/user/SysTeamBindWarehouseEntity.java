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
 * @description: 班组仓库绑定关系
 * @author: Chensn
 * @time: 2022/6/7
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("sys_team_warehouse")
public class SysTeamBindWarehouseEntity extends Model<SysTeamBindWarehouseEntity> {
    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 班组id
     */
    @TableField(value = "team_id")
    private Integer teamId;

    /**
     * 仓库id
     */
    @TableField(value = "warehouse_id")
    private Integer warehouseId;
}

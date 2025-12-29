package com.yelink.dfs.entity.defect;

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
 * @Description:
 * @Author: SQ
 * @Date: 2022/4/19 17:25
 * @Version:1.0
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_maintain_scheme_fault")
public class MaintainSchemeFaultEntity extends Model<MaintainSchemeFaultEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 质检方案Id
     */
    @TableField(value = "maintain_scheme_id")
    private Integer maintainSchemeId;

    /**
     * 故障类型定义Id
     */
    @TableField(value = "maintain_fault_type_id")
    private Integer maintainFaultTypeId;
}

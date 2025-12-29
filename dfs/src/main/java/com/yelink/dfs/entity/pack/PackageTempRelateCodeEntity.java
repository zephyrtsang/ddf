package com.yelink.dfs.entity.pack;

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

import java.util.Date;

/**
 * @author sunwu
 * @Date 2024/3/29 11:10
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("dfs_package_temp_relate_code")
public class PackageTempRelateCodeEntity extends Model<PackageTempRelateCodeEntity> {

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    /**
     * 工单号
     */
    @TableField("work_order_number")
    private String workOrderNumber;
    /**
     * 工艺工序表id
     */
    @TableField("craft_procedure_id")
    private Integer craftProcedureId;
    /**
     * 能够被包装的码
     */
    @TableField("flow_code")
    private String flowCode;
    /**
     * 创建时间
     */
    @TableField("create_time")
    private Date createTime;
    /**
     * 创建人
     */
    @TableField("create_by")
    private String createBy;

}

package com.yelink.dfs.entity.product;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.yelink.oplog.annotation.OpLogField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * @author huangxiaocheng
 * @Date 2021-06-17 14:32
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_procedure_device_target_reference")
public class ProcedureDeviceTargetReferenceEntity extends Model<ProcedureDeviceTargetReferenceEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 工艺id
     */
    @TableField(value = "craft_id")
    private Integer craftId;

    /**
     * 工艺工序ID
     */
    @TableField(value = "procedure_id")
    @OpLogField(name = "工艺工序ID", isKey = true)
    private Integer procedureId;

    /**
     * 设备类型id
     */
    @TableField(value = "device_model_id")
    private Integer deviceModelId;

    /**
     * 指标中文名
     */
    @TableField(value = "target_cnname")
    @OpLogField(name = "指标中文名")
    private String targetCnname;

    /**
     * 指标名
     */
    @TableField(value = "target_name")
    @OpLogField(name = "指标名")
    private String targetName;

    /**
     * 参考值
     */
    @TableField(value = "reference_val")
    @OpLogField(name = "参考值")
    private String referenceVal;

    /**
     * 参考值上限
     */
    @TableField(value = "reference_upper")
    @OpLogField(name = "参考值上限")
    private String referenceUpper;

    /**
     * 参考值下限
     */
    @TableField(value = "reference_lower")
    @OpLogField(name = "参考值下限")
    private String referenceLower;

    /**
     * 是否有上下限
     */
    @TableField(value = "type")
    @OpLogField(name = "是否有上下限")
    private String type;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 创建人
     */
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 更新人
     */
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 用量
     */
    @TableField(value = "number")
    @OpLogField(name = "用量")
    private Integer number;

    /**
     * 配方号
     */
    @TableField(value = "formula_num")
    @OpLogField(name = "配方号")
    private String formulaNum;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}

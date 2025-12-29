package com.yelink.dfs.entity.target;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.oplog.annotation.OpLogField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;


/**
 * @Description: 组合指标
 * @Author: zengzhengfu
 * @Date: 2022/4/27
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_combine_target")
public class CombineTargetEntity extends Model<CombineTargetEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 设备模型id
     */
    @TableField(value = "model_id")
    private Integer modelId;

    /**
     * 组合指标名
     */
    @TableField(value = "combine_target")
    @OpLogField(name = "组合指标名")
    private String combineTarget;

    /**
     * 组合指标中文名
     */
    @TableField(value = "combine_target_name")
    @OpLogField(name = "组合指标中文名")
    private String combineTargetName;

    /**
     * 主指标名
     */
    @TableField(value = "key_target")
    @OpLogField(name = "主指标名")
    private String keyTarget;

    /**
     * 主指标中文名
     */
    @TableField(value = "key_target_name")
    @OpLogField(name = "主指标中文名")
    private String keyTargetName;

    /**
     * 关联指标
     */
    @TableField(value = "related_target")
    @OpLogField(name = "关联指标")
    private String relatedTarget;

    /**
     * 关联指标中文名
     */
    @TableField(value = "related_target_name")
    @OpLogField(name = "关联指标中文名")
    private String relatedTargetName;

    /**
     * 主key先后顺序
     */
    @TableField(value = "first")
    @OpLogField(name = "主key先后顺序")
    private Boolean first;

    /**
     * 开始时间（主指标上报为锚点）
     */
    @TableField(value = "start")
    @OpLogField(name = "开始时间（主指标上报为锚点）")
    private Integer start;

    /**
     * 结束时间（主指标上报为锚点）
     */
    @TableField(value = "end")
    @OpLogField(name = "结束时间（主指标上报为锚点）")
    private Integer end;

    /**
     * 时间单位
     */
    @TableField(value = "unit")
    @OpLogField(name = "时间单位")
    private String unit;

    /**
     * 策略(取值规则)
     */
    @TableField(value = "strategy")
    @OpLogField(name = "策略(取值规则)")
    private String strategy;

    /**
     * 策略名称(取值规则)
     */
    @TableField(exist = false)
    @OpLogField(name = "策略名称(取值规则)")
    private String strategyName;

    /**
     * 重复数据处理方式（覆盖 or 新增一条数据）
     */
    @TableField(value = "repeat_data_deal_method")
    @OpLogField(name = "重复数据处理方式（覆盖 or 新增一条数据）")
    private String repeatDataDealMethod;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 创建人
     */
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 更新时间
     */
    @TableField(value = "update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 更新人
     */
    @TableField(value = "update_by")
    private String updateBy;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}











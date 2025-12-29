package com.yelink.dfs.entity.target;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @author zengzhengfu
 * @Date 2021-03-17 16:02
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_target_dict")
public class TargetDictEntity extends Model<TargetDictEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 指标名
     */
    @TableField(value = "target_name")
    private String targetName;

    /**
     * 指标中文名
     */
    @TableField(value = "target_cnname")
    private String targetCnname;

    /**
     * 模型类型
     */
    @TableField(value = "model_type")
    private String modelType;

    /**
     * 模型编码
     */
    @TableField(value = "model_code")
    private String modelCode;

    /**
     * 告警配置
     */
    @TableField(value = "alarm_config")
    private String alarmConfig;
    /**
     * 单位
     */
    @TableField(value = "unit")
    private String unit;
    /**
     * 指标方法
     */
    @TableField(exist = false)
    private String targetMethod;


    /**
     * 更新时间
     */
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 创建时间
     */
    @TableField(value = "update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;
    /**
     * 指标类型 1-生产数据指标 2-设备管理指标
     */
    @TableField(value = "target_type")
    private String targetType;

    /**
     * 指标值类型 1-数字 2-字符
     */
    @TableField(value = "data_type")
    private String dataType;

    /**
     * 是否需要阈值设置
     */
    @TableField(value = "is_threshold_setting")
    private String isThresholdSetting;

    /**
     * 是否内置指标
     */
    @TableField(value = "is_inner_target")
    private Boolean isInnerTarget;

    /**
     * 默认采集频率
     */
    @TableField(value = "default_frequency")
    private Integer defaultFrequency;

    /**
     * 默认采集频率单位
     */
    @TableField(value = "default_frequency_unit")
    private String defaultFrequencyUnit;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}

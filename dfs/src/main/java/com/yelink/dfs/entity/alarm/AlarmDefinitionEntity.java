package com.yelink.dfs.entity.alarm;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.alarm.AlarmDataEnum;
import com.yelink.dfs.entity.alarm.dto.AlarmDetailTempDTO;
import com.yelink.dfscommon.entity.AppendixEntity;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author yangyang
 * @Date 2021-11-02 19:22
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_alarm_definition")
public class AlarmDefinitionEntity extends Model<AlarmDefinitionEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "主键id")
    private Integer id;

    /**
     * 告警定义编号
     */
    @TableField(value = "alarm_definition_code")
    @Schema(description = "告警定义编号")
    @OpLogField(name = "告警定义编号", isKey = true)
    private String alarmDefinitionCode;

    /**
     * 告警定义名称
     */
    @TableField(value = "alarm_definition_name")
    @Schema(description = "告警定义名称")
    @OpLogField(name = "告警定义名称")
    private String alarmDefinitionName;

    /**
     * 告警分类id
     */
    @TableField(value = "alarm_classify_id")
    @Schema(description = "告警分类id")
    private Integer alarmClassifyId;

    /**
     * 告警分类名称
     */
    @TableField(value = "alarm_classify_name")
    @Schema(description = "告警分类名称")
    @OpLogField(name = "告警分类名称")
    private String alarmClassifyName;

    /**
     * 告警级别
     */
    @TableField(value = "alarm_level")
    @Schema(description = "告警级别")
    private String alarmLevel;

    /**
     * 告警级别名称
     */
    @TableField(value = "alarm_level_name")
    @Schema(description = "告警级别名称")
    @OpLogField(name = "告警级别名称")
    private String alarmLevelName;

    /**
     * 数据来源
     */
    @TableField(value = "data_sources")
    @Schema(description = "数据来源")
    @OpLogField(name = "数据来源", enumClass = AlarmDataEnum.class)
    private String dataSources;

    /**
     * 数据来源名称
     */
    @TableField(exist = false)
    @Schema(description = "数据来源名称")
    private String dataSourcesName;

    /**
     * 告警分类字段详情
     */
    @TableField(exist = false)
    @Schema(description = "告警分类字段详情")
    @OpLogField(name = "告警分类字段详情")
    private List<AlarmDetailTempDTO> detailTemps;

    /**
     * 更新人
     */
    @TableField(value = "update_by")
    @Schema(description = "更新人")
    private String updateBy;

    @TableField(exist = false)
    private String updateByName;

    /**
     * 创建人
     */
    @TableField(value = "create_by")
    @Schema(description = "创建人")
    private String createBy;

    @TableField(exist = false)
    private String createByName;

    /**
     * 更新时间
     */
    @TableField(value = "update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Schema(description = "更新时间")
    private Date updateTime;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Schema(description = "创建时间")
    private Date createTime;

    /**
     * 告警方案
     */
    @Schema(description = "告警方案")
    @TableField(value = "alarm_scheme")
    @OpLogField(name = "告警方案")
    private String alarmScheme;

    /**
     * 告警方案链接
     */
    @Schema(description = "告警方案链接")
    @TableField(value = "alarm_scheme_url")
    @OpLogField(name = "告警方案链接")
    private String alarmSchemeUrl;

    /**
     * 图片URL
     */
    @TableField(exist = false)
    private String photoUrl;

    /**
     * 告警上报人
     */
    @TableField(exist = false)
    @Schema(description = "告警上报人")
    @OpLogField(name = "告警上报人")
    private String reportPerson;

    /**
     * iot上报的异常消息
     */
    @TableField(exist = false)
    private String abnormalInformation;

    /**
     * 备注
     */
    @TableField(value = "remark")
    @Schema(description = "备注")
    @OpLogField(name = "备注")
    private String remark;

    /**
     * 改善措施(模板)
     */
    @TableField(value = "improvement_measure")
    @Schema(description = "改善措施(模板)")
    @OpLogField(name = "改善措施(模板)")
    private String improvementMeasure;

    /**
     * 默认处理人
     */
    @TableField(value = "default_deal_name")
    @Schema(description = "默认处理人")
    @OpLogField(name = "默认处理人")
    private String defaultDealName;

    @TableField(exist = false)
    @OpLogField(name = "默认处理人昵称")
    private String defaultDealNickname;

    /**
     * 上传附件
     */
    @TableField(exist = false)
    private List<AppendixEntity> appendixList;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}

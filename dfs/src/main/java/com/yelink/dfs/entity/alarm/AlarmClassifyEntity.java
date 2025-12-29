package com.yelink.dfs.entity.alarm;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.alarm.dto.AlarmClassifyDescDTO;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author yangyang
 * @Date 2021-11-02 19:23
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_alarm_classify")
public class AlarmClassifyEntity extends Model<AlarmClassifyEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 告警分类id(序号)
     */
    @TableId(value = "alarm_classify_id", type = IdType.AUTO)
    @Schema(description = "告警分类id")
    private Integer alarmClassifyId;

    /**
     * 告警分类编号
     */
    @TableField(value = "alarm_classify_code")
    @Schema(description = "告警分类编号")
    @OpLogField(name = "告警分类编号", isKey = true)
    private String alarmClassifyCode;

    /**
     * 告警分类的名称
     */
    @TableField(value = "alarm_classify_name")
    @Schema(description = "告警分类名称")
    @OpLogField(name = "告警分类名称")
    private String alarmClassifyName;

    /**
     * 告警分类字段详情
     */
    @TableField(value = "alarm_classify_desc")
    @Schema(description = "告警分类字段详情")
    @OpLogField(name = "告警分类字段详情")
    private String alarmClassifyDesc;

    /**
     * 数据来源
     */
    @TableField(value = "data_sources")
    @Schema(description = "数据来源")
    @OpLogField(name = "数据来源")
    private String dataSources;

    /**
     * 备注
     */
    @TableField(value = "remark")
    @Schema(description = "备注")
    @OpLogField(name = "备注")
    private String remark;

    /**
     * 数据来源中文名
     */
    @TableField(exist = false)
    @Schema(description = "数据来源中文名")
    private String dataSourcesName;

    /**
     * 详细信息包含信息
     */
    @TableField(exist = false)
    @Schema(description = "详细信息包含信息")
    @OpLogField(name = "详细信息包含信息")
    private List<String> alarmClassifyDescTitleList;

    /**
     * 表头信息
     */
    @TableField(exist = false)
    @Schema(description = "表头信息")
    @OpLogField(name = "表头信息")
    private List<AlarmClassifyDescDTO> alarmClassifyDescDateList;

    /**
     * 更新人
     */
    @TableField(value = "update_by")
    @Schema(description = "更新人")
    private String updateBy;

    /**
     * 创建人
     */
    @TableField(value = "create_by")
    @Schema(description = "创建人")
    private String createBy;

    @TableField(exist = false)
    private String updateByName;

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


    @Override
    public Serializable pkVal() {
        return this.alarmClassifyId;
    }


}

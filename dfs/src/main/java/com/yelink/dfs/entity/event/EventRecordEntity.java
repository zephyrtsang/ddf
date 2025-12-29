package com.yelink.dfs.entity.event;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.event.dto.EventRecordDetailNameDTO;
import com.yelink.dfscommon.entity.AppendixEntity;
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
import java.util.Map;

/**
 * @author huangxiaocheng
 * @Date 2022-01-07 11:52
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_event_record")
public class EventRecordEntity extends Model<EventRecordEntity> {

    @Schema(description = "")
    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @Schema(description = "主键id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 事件编号ID
     */
    @Schema(description = "事件编号ID")
    @TableField(value = "event_code_id")
    private String eventCodeId;

    /**
     * 事件定义id
     */
    @Schema(description = "事件定义id")
    @TableField(value = "event_definition_code")
    private String eventDefinitionCode;

    /**
     * 事件定义名称
     */
    @Schema(description = "事件定义名称")
    @TableField(value = "event_definition_name")
    private String eventDefinitionName;

    /**
     * 事件分类code
     */
    @Schema(description = "事件分类code")
    @TableField(value = "event_classify_id")
    private Integer eventClassifyId;

    /**
     * 事件分类名称
     */
    @Schema(description = "事件分类名称")
    @TableField(value = "event_classify_name")
    private String eventClassifyName;

    /**
     * 事件显示详情（json）
     */
    @Schema(description = "事件显示详情（json）")
    @TableField(value = "event_detail")
    private String eventDetail;

    /**
     * 事件上报时间
     */
    @Schema(description = "事件上报时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "time")
    private Date time;

    /**
     * 事件上报人员（默认为系统上报）
     */
    @Schema(description = "事件上报人员（默认为系统上报）")
    @TableField(value = "event_report_personnel")
    private String eventReportPersonnel;

    /**
     * 事件上报人员（默认为系统上报）
     */
    @Schema(description = "事件上报人员（默认为系统上报）")
    @TableField(exist = false)
    private String eventReportPersonnelName;

    /**
     * 事件详情列表
     */
    @Schema(description = "事件详情列表")
    @TableField(exist = false)
    private List<EventRecordDetailNameDTO> eventRecordDetailDTOList;
    /**
     * 详情页面相关信息
     */
    @Schema(description = "详情页面相关信息")
    @TableField(exist = false)
    private Map<String, String> eventRecordDetailMap;

    /**
     * 事件描述
     */
    @Schema(description = "事件描述")
    @TableField(exist = false)
    private String eventDescription;

    /**
     * 事件备注
     */
    @Schema(description = "事件备注")
    @TableField(exist = false)
    private String remark;

    /**
     * 事件说明
     */
    @TableField(value = "event_explain")
    @Schema(description = "事件说明")
    private String eventExplain;

    /**
     * 影响工时(unit: h)
     */
    @TableField(value = "influence_work_hour")
    @Schema(description = "影响工时(unit: h)")
    private Double influenceWorkHour;

    @TableField(value = "is_stop_line")
    @Schema(description = "是否停线")
    private Boolean isStopLine;

    /**
     * 工单编号
     */
    @TableField(value = "work_order_number")
    @Schema(description = "工单编号")
    private String workOrderNumber;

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
     * 附件
     */
    @TableField(exist = false)
    @Schema(description = "附件")
    private List<AppendixEntity> appendixEntities;


    @Schema(description = "生产订单号")
    @TableField(exist = false)
    private String productOrderNumber;

    @Schema(description = "工作中心id")
    @TableField(exist = false)
    private Integer workCenterId;

    @Schema(description = "工作中心")
    @TableField(exist = false)
    private String workCenterName;

    @Schema(description = "工序 (多个','分隔)")
    @TableField(exist = false)
    private String procedureName;

    @Schema(description = "班组id (多个','分隔)")
    @TableField(exist = false)
    private String teamId;

    @Schema(description = "班组 (多个','分隔)")
    @TableField(exist = false)
    private String teamName;

    @Schema(description = "产线id")
    @TableField(exist = false)
    private Integer lineId;

    @Schema(description = "产线")
    @TableField(exist = false)
    private String lineName;

    @Schema(description = "设备id (多个','分隔)")
    @TableField(exist = false)
    private String deviceId;

    @Schema(description = "设备 (多个','分隔)")
    @TableField(exist = false)
    private String deviceName;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}

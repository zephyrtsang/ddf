package com.yelink.dfs.entity.notice.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.notice.InfoNoticeContactEntity;
import com.yelink.dfs.entity.notice.InfoNoticeDefectEntity;
import com.yelink.dfs.entity.notice.InfoNoticeInspectProcessEntity;
import com.yelink.dfs.entity.notice.InfoNoticeInspectTypeEntity;
import com.yelink.dfs.entity.notice.InfoNoticeLineEntity;
import com.yelink.dfs.entity.notice.InfoNoticeProcedureEntity;
import com.yelink.dfs.utils.EasyExcelDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;


/**
 * @author
 * @Date 2021/11/3 21:51
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class NoticeConfigExportExcelDTO extends EasyExcelDTO {


    /**
     * 通知名称
     */
    @ExcelProperty(value = "通知名称")
    private String configName;

    /**
     * 通知类型
     */
    @ExcelProperty(value = "通知类型")
    private String noticeTypeName;

    /**
     * 通知人员
     */
    @ExcelProperty(value = "通知人员")
    private String contactName;

    /**
     * 通知内容
     */
    @ExcelProperty(value = "通知内容")
    private String noticeContent;

    /**
     * 通知频率
     */
    @ExcelProperty(value = "通知频率")
    private Double frequency;

    /**
     * 通知方式
     */
    @ExcelProperty(value = "通知方式")
    private String noticeMethodName;

    /**
     * 触发方式名称
     */
    @ExcelProperty(value = "触发方式")
    private String triggerModeName;

    /**
     * 通知类型
     */
    @ExcelIgnore
    private String noticeType;

    /**
     * 工序名称
     */
    @ExcelProperty(value = "工序名称")
    private String procedureName;

    /**
     * 制造单元名称
     */
    @ExcelProperty(value = "制造单元名称")
    private String lineName;

    /**
     * 不良名称
     */
    @ExcelProperty(value = "不良名称")
    private String defectName;

    /**
     * 送检类型名称
     */
    @ExcelProperty(value = "送检类型名称")
    private String inspectTypeName;

    /**
     * 送检阶段名称
     */
    @ExcelProperty(value = "送检阶段名称")
    private String inspectProcessName;

    /**
     * 数据范围名称
     */
    @ExcelProperty(value = "数据范围")
    private String limitScopeName;

    /**
     * 是否重复通知
     */
    @ExcelProperty(value = "是否重复通知")
    private String isNoticeRepeatName;

    /**
     * 重发最大次数
     */
    @ExcelProperty(value = "重发最大次数")
    private Integer maxRepeatNotice;

    /**
     * 不良数量
     */
    @ExcelProperty(value = "不良数量")
    private Integer defectNum;

    /**
     * 不良率
     */
    @ExcelProperty(value = "不良率")
    private Double defectRate;

    /**
     * 通知启用状态
     */
    @ExcelProperty(value = "状态")
    private String stateName;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String remark;

    /**
     * 创建人名称
     */
    @ExcelProperty(value = "创建人")
    private String createByNickName;
    /**
     * 更新人名称
     */
    @ExcelProperty(value = "更新人")
    private String updateByNickName;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ExcelProperty(value = "创建时间")
    private Date createTime;

    /**
     * 修改时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ExcelProperty(value = "修改时间")
    private Date updateTime;

    /**
     * 通知类型
     */
    @ExcelIgnore
    private List<InfoNoticeContactEntity> contacts;

    /**
     * 产线
     */
    @ExcelIgnore
    private List<InfoNoticeLineEntity> lines;

    /**
     * 不良
     */
    @ExcelIgnore
    private List<InfoNoticeDefectEntity> defects;

    /**
     * 工序
     */
    @ExcelIgnore
    private List<InfoNoticeProcedureEntity> procedures;

    /**
     * 送检类型
     */
    @ExcelIgnore
    private List<InfoNoticeInspectTypeEntity> inspectTypes;

    /**
     * 送检阶段
     */
    @ExcelIgnore
    private List<InfoNoticeInspectProcessEntity> inspectProcesses;

}

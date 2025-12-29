package com.yelink.dfs.open.v2.label.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.constant.dfs.barcode.LabelTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author zhuangweiqin
 * @Date 2021-08-04 17:44
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class LabelVO {

    /**
     * 主键
     */
    @Schema(description = "主键")
    private Integer ruleId;

    /**
     * 规则编号
     */
    @Schema(description = "规则编号")
    @NotBlank(message = "规则编号不能为空")
    private String ruleCode;

    /**
     * 规则名称
     */
    @Schema(description = "规则名称")
    @NotBlank(message = "规则名称不能为空")
    private String ruleName;

    /**
     * 条码类型
     */
    @Schema(description = "条码类型")
    private String codeType;

    /**
     * 状态
     */
    @Schema(description = "状态")
    private Integer state;

    /**
     * 修改人
     */
    @Schema(description = "修改人")
    private String updateBy;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createBy;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 修改时间
     */
    @Schema(description = "修改时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 条码类型名称
     */
    @Schema(description = "条码类型名称")
    @TableField(exist = false)
    private String codeTypeName;

    /**
     * 该条码是否为默认条码
     */
    @Schema(description = "该条码是否为默认条码")
    private Boolean isDefault;

    /**
     * 宽度
     */
    @Schema(description = "宽度")
    private Double width;

    /**
     * 高度
     */
    @Schema(description = "高度")
    private Double height;

    /**
     * 每行标签数
     */
    @Schema(description = "每行标签数")
    private Double labelsPerLine;

    /**
     * 标签间距
     */
    @Schema(description = "标签间距")
    private Double labelSpacing;

    /**
     * 子标签行数
     */
    @Schema(description = "子标签行数")
    private Double subLabelLinesNumber;

    /**
     * 子标签列数
     */
    @Schema(description = "子标签列数")
    private Double subLabelColumnsNumber;

    /**
     * 打印机分辨率
     */
    @Schema(description = "打印机分辨率")
    private Double printerResolution;

    /**
     * 标签模板的内容（JSON格式）
     */
    @Schema(description = "标签模板的内容（JSON格式）")
    private String content;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

    /**
     * 是否旋转打印 （0：不旋转  1：旋转180°）
     */
    @Schema(description = "是否旋转打印 （0：不旋转  1：旋转180°）")
    private Integer direction;

    /**
     * 排序
     */
    @Schema(description = "排序")
    private String sort;

    public String getCodeTypeName() {
        return LabelTypeEnum.getNameByCode(codeType);
    }
}

package com.yelink.dfscommon.entity.dfs.barcode;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.dfscommon.constant.dfs.barcode.BarCodeRuleStateEnum;
import com.yelink.dfscommon.constant.dfs.barcode.LabelTypeEnum;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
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
@LogTag
@TableName("dfs_bar_code_rule")
public class LabelEntity extends Model<LabelEntity> {

    @Schema(hidden = true)
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @Schema(description = "主键")
    @TableId(value = "rule_id", type = IdType.AUTO)
    private Integer ruleId;

    /**
     * 规则编号
     */
    @Schema(description = "规则编号")
    @LogTag(name = "规则编号")
    @TableField(value = "rule_code")
    @NotBlank(message = "规则编号不能为空")
    @OpLogField(name = "规则编号", isKey = true)
    private String ruleCode;

    /**
     * 规则名称
     */
    @Schema(description = "规则名称")
    @LogTag(name = "规则名称")
    @TableField(value = "rule_name")
    @NotBlank(message = "规则名称不能为空")
    @OpLogField(name = "规则名称")
    private String ruleName;

    /**
     * 条码类型
     */
    @Schema(description = "条码类型")
    @TableField(value = "code_type")
    @OpLogField(name = "类型", enumClass = LabelTypeEnum.class)
    private String codeType;

    /**
     * 状态
     */
    @Schema(description = "状态")
    @LogTag(name = "状态")
    @TableField(value = "state")
    @OpLogField(name = "类型", enumClass = BarCodeRuleStateEnum.class)
    private Integer state;

    /**
     * 修改人
     */
    @Schema(description = "修改人")
    @LogTag(name = "修改人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @LogTag(name = "创建人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 修改时间
     */
    @Schema(description = "修改时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time")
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
    @TableField(value = "is_default")
    private Boolean isDefault;

    /**
     * 宽度
     */
    @Schema(description = "宽度")
    @TableField(value = "width")
    @LogTag(name = "宽度")
    @OpLogField(name = "宽度")
    private Double width;

    /**
     * 高度
     */
    @Schema(description = "高度")
    @TableField(value = "height")
    @LogTag(name = "高度")
    @OpLogField(name = "高度")
    private Double height;

    /**
     * 每行标签数
     */
    @Schema(description = "每行标签数")
    @TableField(value = "labels_per_line")
    @LogTag(name = "每行标签数")
    @OpLogField(name = "每行标签数")
    private Double labelsPerLine;

    /**
     * 标签间距
     */
    @Schema(description = "标签间距")
    @TableField(value = "label_spacing")
    @OpLogField(name = "标签间距")
    private Double labelSpacing;

    /**
     * 子标签行数
     */
    @Schema(description = "子标签行数")
    @TableField(value = "sub_label_lines_number")
    @OpLogField(name = "子标签行数")
    private Double subLabelLinesNumber;

    /**
     * 子标签列数
     */
    @Schema(description = "子标签列数")
    @TableField(value = "sub_label_columns_number")
    @OpLogField(name = "子标签列数")
    private Double subLabelColumnsNumber;

    /**
     * 打印机分辨率
     */
    @Schema(description = "打印机分辨率")
    @TableField(value = "printer_resolution")
    @OpLogField(name = "打印机分辨率")
    private Double printerResolution;

    /**
     * 标签模板的内容（JSON格式）
     */
    @Schema(description = "标签模板的内容（JSON格式）")
    @LogTag(name = "标签模板的内容")
    @TableField(value = "content")
    @OpLogField(name = "标签模板的内容")
    private String content;

    /**
     * 备注
     */
    @Schema(description = "备注")
    @TableField(value = "remark")
    @OpLogField(name = "备注")
    private String remark;

    /**
     * 是否旋转打印 （0：不旋转  1：旋转180°）
     */
    @Schema(description = "是否旋转打印 （0：不旋转  1：旋转180°）")
    @TableField(value = "direction")
    private Integer direction;

    /**
     * 前端存储的html内容
     */
    @Schema(description = "前端存储的html内容")
    @TableField(value = "html")
    private String html;

    /**
     * 排序
     */
    @Schema(description = "排序")
    @TableField(value = "sort")
    @OpLogField(name = "排序")
    private String sort;

    @Override
    public Serializable pkVal() {
        return this.ruleId;
    }

    public interface Insert {
    }

    public interface Update {
    }

}

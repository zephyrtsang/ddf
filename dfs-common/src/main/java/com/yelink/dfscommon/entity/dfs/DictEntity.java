package com.yelink.dfscommon.entity.dfs;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.dfscommon.common.validate.FieldValueValidate;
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
 * @author zengzhengfu
 * @Date 2021-02-22 17:23
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_dict")
public class DictEntity extends Model<DictEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @Schema(description = "主键id")
    @ExcelIgnore
    @TableId(value = "id", type = IdType.AUTO)
    @OpLogField(name = "id", isKey = true)
    private Integer id;

    /**
     * 码值
     */
    @Schema(description = "码值")
    @ExcelProperty(value = "码值")
    @TableField(value = "code")
    @OpLogField(name = "编码")
    private String code;

    /**
     * 名称
     */
    @Schema(description = "名称")
    @ExcelProperty(value = "名称")
    @TableField(value = "name")
    @OpLogField(name = "名称")
    private String name;

    /**
     * 类型
     */
    @Schema(description = "类型")
    @ExcelProperty(value = "type")
    @TableField(value = "type")
    @OpLogField(name = "类型")
    private String type;

    /**
     * 描述
     */
    @Schema(description = "描述")
    @ExcelProperty(value = "描述")
    @TableField(value = "des")
    @OpLogField(name = "描述")
    private String des;

    /**
     * 链接地址
     */
    @Schema(description = "链接地址")
    @ExcelProperty(value = "链接地址")
    @TableField(value = "url")
    private String url;

    /**
     * 单位
     */
    @Schema(description = "单位")
    @ExcelProperty(value = "单位")
    @TableField(value = "unit")
    @OpLogField(name = "单位")
    private String unit;

    /**
     * 值(多个按逗号分隔)
     */
    @Schema(description = "值(多个按逗号分隔)")
    @ExcelProperty(value = "值")
    @TableField(value = "value")
    @FieldValueValidate(message = "值(多个按逗号分隔)只能包含字母、数字、下划线")
    @OpLogField(name = "值")
    private String value;

    /**
     * 上级id
     */
    @Schema(description = "上级id")
    @TableField(value = "pid")
    @OpLogField(name = "上级id")
    private Integer pid;

    /**
     * 上级编码
     */
    @Schema(description = "上级编码")
    @TableField(value = "p_code")
    @OpLogField(name = "上级编码")
    private String pCode;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @ExcelIgnore
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @ExcelIgnore
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @ExcelIgnore
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    @ExcelIgnore
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @ExcelIgnore
    @TableField(exist = false)
    private String createByName;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    @ExcelIgnore
    @TableField(exist = false)
    private String updateByName;

    /**
     * 附件列表
     */
    @Schema(description = "附件列表")
    @ExcelIgnore
    @TableField(exist = false)
    @OpLogField(name = "附件信息")
    private List<DictFileEntity> fileList;

    /**
     * 默认工艺名称
     */
    @TableField(exist = false)
    @OpLogField(name = "默认工艺名称")
    private String defaultCraftNames;

    /**
     * 质量等级(多个按逗号分隔)
     */
    @Schema(description = "质量等级(多个按逗号分隔)")
    @TableField(value = "quality_level")
    @FieldValueValidate
    @OpLogField(name = "质量等级")
    private String qualityLevel;

    /**
     * 是否是工装品
     */
    @Schema(description = "是否是工装品")
    @TableField(value = "is_process_assembly")
    @OpLogField(name = "是否是工装品")
    private Boolean isProcessAssembly;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

    public interface TermsInsert {
    }

    public interface TermsUpdate {
    }

    public interface UnitInsert {
    }

    public interface UnitUpdate {
    }

    public interface MaterialTypeInsert {
    }

    public interface MaterialTypeUpdate {
    }
}

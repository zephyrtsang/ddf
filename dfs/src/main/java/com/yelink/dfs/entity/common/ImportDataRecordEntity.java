package com.yelink.dfs.entity.common;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * @author xiong
 * @Date 2022-03-15 16:21
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_import_data_record")
public class ImportDataRecordEntity extends Model<ImportDataRecordEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @Schema(description = "Id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 导入文件名
     */
    @Schema(description = "导入文件名")
    @TableField(value = "import_file_name")
    private String importFileName;

    /**
     * 导入类型
     */
    @Schema(description = "导入类型")
    @TableField(value = "import_type")
    private String importType;
    /**
     * 导入类型
     */
    @Schema(description = "导入类型")
    @TableField(exist = false)
    private String importTypeName;

    /**
     * 操作人
     */
    @Schema(description = "操作人")
    @TableField(value = "operator")
    private String operator;

    /**
     * 操作人
     */
    @Schema(description = "操作人")
    @TableField(exist = false)
    private String operatorName;

    /**
     * 导入时间
     */
    @Schema(description = "导入时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "import_time")
    private Date importTime;

    /**
     * 成功数量
     */
    @Schema(description = "成功数量")
    @TableField(value = "success_number")
    private Integer successNumber;

    /**
     * 失败数量
     */
    @Schema(description = "失败数量")
    @TableField(value = "fail_number")
    private Integer failNumber;

    /**
     * 日志详情路径
     */
    @Schema(description = "日志详情路径")
    @TableField(value = "log_url")
    private String logUrl;
    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    @TableField(value = "update_by")
    private String updateBy;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}

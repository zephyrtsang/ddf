package com.yelink.dfs.entity.product;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 工序定义附件
 * @author shiqidi
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("dfs_procedure_def_file")
public class ProcedureDefFileEntity extends BaseProcedureDefModel {
    /**
     * 工序定义编码
     */
    @Schema(description = "工序定义编码")
    @TableField(value = "procedure_code")
    @OpLogField(name = "工序定义编码", isKey = true)
    private String procedureCode;



    /**
     * 附件url
     */
    @Schema(description = "附件url")
    @TableField(value = "file_url")
    @OpLogField(name = "附件url")
    private String fileUrl;

    /**
     * 附件名称
     */
    @Schema(description = "附件名称")
    @TableField(value = "name")
    @OpLogField(name = "附件名称")
    private String name;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    @TableField(value = "update_by")
    private String updateBy;


    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 创建人姓名
     */
    @Schema(description = "创建人")
    @TableField(exist = false)
    private String createByName;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;


    /**
     * 编制人
     */
    @Schema(description = "编制人")
    @TableField(value = "editor")
    @OpLogField(name = "编制人")
    private String editor;

    /**
     * 编制人中文名
     */
    @Schema(description = "编制人中文名")
    @TableField(exist = false)
    @OpLogField(name = "编制人中文名")
    private String editorName;


}

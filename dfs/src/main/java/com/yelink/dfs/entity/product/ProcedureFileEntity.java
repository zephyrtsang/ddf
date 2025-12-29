package com.yelink.dfs.entity.product;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @author zhuangweiqin
 * @Date 2021-03-24 10:40
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_procedure_file")
public class ProcedureFileEntity extends Model<ProcedureFileEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @Schema(description = "Id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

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
     * 工艺工序关联表的主键id
     */
    @Schema(description = "工艺工序关联表的主键id")
    @TableField(value = "procedure_id")
    @OpLogField(name = "关联的工艺工序id", isKey = true)
    private Integer procedureId;

    /**
     * 关联的工艺id
     */
    @Schema(description = "关联的工艺id")
    @TableField(value = "craft_id")
    private Integer craftId;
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
     * 工序文件上传人名称
     */
    @Schema(description = "工序文件上传人名称")
    @TableField(exist = false)
    private String createUserName;

    /**
     * 工序名称
     */
    @Schema(description = "工序名称")
    @TableField(exist = false)
    private String procedureName;

    /**
     * 编制人
     */
    @Schema(description = "编制人")
    @TableField(value = "editor")
    private String editor;

    /**
     * 编制人中文名
     */
    @Schema(description = "编制人")
    @TableField(value = "editor_name")
    private String editorName;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}

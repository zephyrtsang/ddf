package com.yelink.dfs.open.v2.procedure.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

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
public class ProcedureDefFileVO{

    @Schema(description = "附件url")
    @TableField(value = "file_url")
    private String fileUrl;

    /**
     * 附件名称
     */
    @Schema(description = "附件名称")
    @TableField(value = "name")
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
    private String editor;

    /**
     * 编制人中文名
     */
    @Schema(description = "编制人中文名")
    @TableField(exist = false)
    private String editorName;

}

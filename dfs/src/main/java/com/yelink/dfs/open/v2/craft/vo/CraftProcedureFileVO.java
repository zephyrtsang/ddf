package com.yelink.dfs.open.v2.craft.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;

import java.util.Date;

/**
 * 工序附件
 * @author idea
 */
@Data
@ToString
public class CraftProcedureFileVO {

    @Schema(description = "Id")
    private Integer id;


    @Schema(description = "工艺工序id")
    private Integer procedureId;


    @Schema(description = "工艺id")
    private Integer craftId;

    /**
     * 附件url
     */
    @Schema(description = "附件url")
    @TableField(value = "file_url")
    private String fileUrl;

    /**
     * 附件名称
     */
    @Schema(description = "附件名称")
    private String name;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    private String updateBy;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createBy;


    @Schema(description = "工序文件上传人名称")
    private String createUserName;
    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;



}

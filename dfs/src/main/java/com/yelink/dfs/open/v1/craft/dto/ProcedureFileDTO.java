package com.yelink.dfs.open.v1.craft.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author zhuangweiqin
 * @Date 2021-03-24 10:40
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProcedureFileDTO implements Serializable {

    private static final long serialVersionUID = 1L;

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
    @TableField(value = "name")
    private String name;


    /**
     * 编制人
     */
    @Schema(description = "编制人")
    @TableField(value = "editor")
    private String editor;

}

package com.yelink.dfs.open.v1.common.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description:附件实体类
 * @Author: SQ
 * @Date: 2022/3/28 11:05
 * @Version:1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class AppendixInsertDTO {

    /**
     * 附件名称
     */
    @Schema(description = "附件名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "file_name")
    private String fileName;

    /**
     * 附件大小
     */
    @Schema(description = "附件大小")
    @TableField(value = "file_size")
    private String fileSize;

    /**
     * 附件地址
     */
    @Schema(description = "附件地址", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "file_path")
    private String filePath;

    /**
     * 关联ID
     */
    @Schema(description = "关联ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "relate_id")
    private String relateId;

    /**
     * 附件类型
     */
    @Schema(description = "附件类型", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "type")
    private String type;

    /**
     * 关联名称
     */
    @Schema(description = "关联名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "relate_name")
    private String relateName;

    /**
     * 备注
     */
    @Schema(description = "备注")
    @TableField(value = "remark")
    private String remark;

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

}

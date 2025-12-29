package com.yelink.dfs.open.v2.common.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.AppendixTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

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
public class AppendixDTO {

    /**
     * id
     */
    @Schema(description = "id")
    private Integer id;

    /**
     * 附件名称
     */
    @Schema(description = "附件名称")
    private String fileName;

    /**
     * 附件大小
     */
    @Schema(description = "附件大小")
    private String fileSize;

    /**
     * 附件地址
     */
    @Schema(description = "附件地址")
    private String filePath;

    /**
     * 关联ID
     */
    @Schema(description = "关联ID")
    private String relateId;

    /**
     * 附件类型
     */
    @Schema(description = "附件类型")
    private String type;

    /**
     * 附件类型名称
     */
    @Schema(description = "附件类型名称")
    private String typeName;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createUser;

    /**
     * 修改人
     */
    @Schema(description = "修改人")
    private String updateUser;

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
     * 是否被引用
     */
    @Schema(description = "是否被引用")
    private Boolean isUsed;

    /**
     * 关联名称
     */
    @Schema(description = "关联名称")
    private String relateName;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

    /**
     * 编制人
     */
    @Schema(description = "编制人")
    private String editor;

    /**
     * 编制人中文名
     */
    @Schema(description = "编制人")
    private String editorName;

    public String getTypeName() {
        return AppendixTypeEnum.getNameByCode(type);
    }

}

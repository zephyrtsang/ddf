package com.yelink.dfs.open.v1.common.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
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
    @Schema(description = "附件地址", requiredMode = Schema.RequiredMode.REQUIRED)
    private String filePath;

    /**
     * 附件类型
     */
    @Schema(description = "附件类型 materialCode-物料附件 deviceCode-设备附件 workOrderCode-工单附件 procedureCode-工序附件", requiredMode = Schema.RequiredMode.REQUIRED)
    private String type;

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
     * 关联名称
     */
    @Schema(description = "关联名称，如物料附件，则填物料名")
    private String relateName;

}

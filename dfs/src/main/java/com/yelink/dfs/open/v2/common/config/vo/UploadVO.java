package com.yelink.dfs.open.v2.common.config.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;

import java.util.Date;


/**
 * @author idea
 */
@Data
@ToString
public class UploadVO {


    @Schema(description = "id")
    private String id;


    @Schema(description = "获取改数据的key，便于前端自定义")
    private String imageCode;


    @Schema(description = "图片地址")
    private String url;


    @Schema(description = "是否被引用")
    private Boolean isUsed;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建人")
    private String createBy;

    @Schema(description = "创建人")
    private String createUserName;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;


    @Schema(description = "文件大小")
    private String size;

    /**
     * 文件类型，例如 image/jpeg
     */
    @Schema(description = "文件类型")
    private String fileType;


    @Schema(description = "文件名称")
    private String fileName;


    @Schema(description = "是否被删除")
    private Boolean isDelete;


    @Schema(description = "删除时间")
    private Date deleteTime;

}

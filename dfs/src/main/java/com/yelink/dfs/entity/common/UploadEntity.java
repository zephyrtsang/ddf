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

import java.util.Date;

/**
 * @description: 文件实体类
 * @author: zengfu
 * @create: 2020-06-13 10:41
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
@TableName("dfs_upload")
public class UploadEntity extends Model<UploadEntity> {


    @Schema(description = "id")
    @TableId(value = "id", type = IdType.AUTO)
    private String id;


    @Schema(description = "获取改数据的key，便于前端自定义")
    @TableField(value = "image_code")
    private String imageCode;


    @Schema(description = "图片地址")
    @TableField(value = "url")
    private String url;


    @Schema(description = "是否被引用")
    @TableField(value = "is_used")
    private Boolean isUsed;


    @Schema(description = "备注")
    @TableField(value = "remark")
    private String remark;


    @Schema(description = "创建人")
    @TableField(value = "create_by")
    private String createBy;


    @Schema(description = "创建时间")
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;


    @Schema(description = "文件大小")
    @TableField(value = "size")
    private String size;

    /**
     * 文件类型，例如 image/jpeg
     */
    @Schema(description = "文件类型")
    @TableField(value = "file_type")
    private String fileType;


    @Schema(description = "文件名称")
    @TableField(value = "file_name")
    private String fileName;


    @Schema(description = "是否被删除")
    @TableField(value = "is_delete")
    private Boolean isDelete;


    @Schema(description = "删除时间")
    @TableField(value = "delete_time")
    private Date deleteTime;

    /**
     * 图片宽度
     */
    @Schema(description = "图片宽度")
    @TableField(exist = false)
    private Integer width;

    /**
     * 图片高度
     */
    @Schema(description = "图片高度")
    @TableField(exist = false)
    private Integer height;


    /**
     * 文件后缀
     */
    @Deprecated
    @Schema(description = "文件类型")
    @TableField(exist = false)
    private String type;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(exist = false)
    private String createUserName;
}

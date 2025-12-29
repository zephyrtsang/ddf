package com.yelink.dfscommon.entity;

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
@TableName("dfs_appendix")
public class AppendixEntity extends Model<AppendixEntity> {

    /**
     * id
     */
    @Schema(description = "id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 附件名称
     */
    @Schema(description = "附件名称")
    @TableField(value = "file_name")
    @OpLogField(name = "附件名称")
    private String fileName;

    /**
     * 附件大小
     */
    @Schema(description = "附件大小")
    @TableField(value = "file_size")
    @OpLogField(name = "附件大小")
    private String fileSize;

    /**
     * 附件地址
     */
    @Schema(description = "附件地址")
    @TableField(value = "file_path")
    @OpLogField(name = "附件地址")
    private String filePath;

    /**
     * 关联ID
     */
    @Schema(description = "关联ID")
    @TableField(value = "relate_id")
    @OpLogField(name = "关联ID", isKey = true)
    private String relateId;


    /**
     * 附件类型
     */
    @Schema(description = "附件类型")
    @TableField(value = "type")
    @OpLogField(name = "附件类型", isKey = true)
    private String type;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_user")
    private String createUser;

    /**
     * 修改人
     */
    @Schema(description = "修改人")
    @TableField(value = "update_user")
    private String updateUser;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 修改时间
     */
    @Schema(description = "修改时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 是否被引用
     */
    @Schema(description = "是否被引用")
    @TableField(value = "is_used")
    private Boolean isUsed;

    /**
     * 关联名称
     */
    @Schema(description = "关联名称")
    @TableField(value = "relate_name")
    private String relateName;

    /**
     * 备注
     */
    @Schema(description = "备注")
    @TableField(value = "remark")
    @OpLogField(name = "备注")
    private String remark;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(exist = false)
    private String createUserName;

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
    @Schema(description = "编制人")
    @TableField(value = "editor_name")
    @OpLogField(name = "编制人")
    private String editorName;

}

package com.yelink.dfs.entity.common;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.model.VersionModelIdEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.Optional;

/**
 * 版本变更记录
 *
 * @author idea*/
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("dfs_version_change_record")
public class VersionChangeRecordEntity extends Model<VersionChangeRecordEntity> {

    @Schema(description = "id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 模型类型枚举
     */
    @TableField(value = "relate_type")
    private VersionModelIdEnum relateType;

    /**
     * 关联的id
     */
    @TableField(value = "relate_id")
    private Integer relateId;

    /**
     * 最初版的id
     */
    @TableField(value = "first_id")
    private Integer firstId;

    /**
     * <p>历史id链: {id1}...,{id2},{idn}</p>
     * v3.13.3 未启用
     */
    @TableField(value = "link_id")
    private String linkId;

    /**
     * 当前版本号
     */
    @TableField(value = "version_current")
    private String versionCurrent;

    /**
     * 上一个版本号
     */
    @TableField(value = "version_last")
    private String versionLast;

    /**
     * 操作者username
     */
    @TableField(value = "editor")
    private String editor;
    @TableField(exist = false)
    private String editorName;

    /**
     * 操作者username
     */
    @TableField(value = "change_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date changeTime;

    /**
     * 变更次数: 累加
     */
    @TableField(value = "change_count")
    private Integer changeCount;

    /**
     * 变更日志
     */
    @TableField(value = "change_log")
    private String changeLog;

    public String getRelateTypeName() {
        return Optional.ofNullable(relateType).map(VersionModelIdEnum::getName).orElse(null);
    }
}

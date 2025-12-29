package com.yelink.dfscommon.entity.dfs.productFlowCode;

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

import java.io.Serializable;
import java.util.Date;

/**
 * @author zengzhengfu
 * @Date 2021-02-22 17:23
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_code_log")
public class CodeLogEntity extends Model<CodeLogEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 条码
     */
    @Schema(description = "条码")
    @TableField(value = "code")
    private String code;

    /**
     * 关联类型
     */
    @Schema(description = "关联类型")
    @TableField(value = "relation_type")
    private String relationType;

    /**
     * 关联类型名称
     */
    @Schema(description = "关联类型名称")
    @TableField(exist = false)
    private String relationTypeName;

    /**
     * 关联编码
     */
    @Schema(description = "关联编码")
    @TableField(value = "relation_number")
    private String relationNumber;

    /**
     * 操作类型
     */
    @Schema(description = "操作类型")
    @TableField(value = "type")
    private String type;

    /**
     * 操作描述
     */
    @Schema(description = "操作描述")
    @TableField(value = "des")
    private String des;

    /**
     * 操作人账号
     */
    @Schema(description = "操作人账号")
    @TableField(value = "username")
    private String username;

    /**
     * 操作人姓名
     */
    @Schema(description = "操作人姓名")
    @TableField(value = "nickname")
    private String nickname;

    /**
     * 日期
     */
    @Schema(description = "日期")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;

    @Schema(description = "备注")
    @TableField(value = "remark")
    private String remark;

    /**
     * 链接类型，小程序app，其他other
     */
    @Schema(description = "链接类型")
    @TableField(value = "url_type")
    private String urlType;

    @Schema(description = "appId")
    @TableField(value = "app_id")
    private String appId;

    @Schema(description = "链接信息")
    @TableField(value = "url")
    private String url;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}

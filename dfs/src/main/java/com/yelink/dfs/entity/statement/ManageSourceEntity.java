package com.yelink.dfs.entity.statement;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * 报表数据源(DfsManageSource)实体类
 *
 * @author makejava
 * @since 2024-06-26 10:32:10
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("dfs_manage_source")
public class ManageSourceEntity extends Model<ManageSourceEntity> {
    @TableId(value = "source_id", type = IdType.AUTO)
    private Integer sourceId;
    /**
     * 数据源编码
     */
    @TableField("source_code")
    private String sourceCode;
    /**
     * 数据源名称
     */
    @TableField("source_name")
    private String sourceName;
    /**
     * 来源类型，dfs自定义数据
     * {@link com.yelink.dfs.constant.statement.SourceTypeEnum}
     */
    @TableField("source_type")
    private String sourceType;

    /**
     * 数据源描述
     */
    @TableField("source_desc")
    private String sourceDesc;
    /**
     * api请求路径
     */
    @TableField("api_url")
    private String apiUrl;
    /**
     * 请求方式：get、post
     */
    @TableField("method")
    private String method;
    /**
     * 请求头
     */
    @TableField("header")
    private String header;
    /**
     * 请求体
     */
    @TableField("body")
    private String body;

    /**
     * 所属数据库
     */
    @TableField("table_schema")
    private String tableSchema;
    /**
     * 所属表名
     */
    @TableField("table_name")
    private String tableName;

    /**
     * 数据装换脚本类型,java、js
     * {@link com.yelink.dfs.constant.statement.ScriptTypeEnum}
     */
    @TableField("script_type")
    private String scriptType;
    /**
     * 数据装换脚本
     */
    @TableField("trans_script")
    private String transScript;

    /**
     * 创建时间
     */
    @TableField("create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    /**
     * 更新时间
     */
    @TableField("update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;
    /**
     * 创建人
     */
    @TableField("create_by")
    private String createBy;
    @TableField(exist = false)
    private String createByName;
    /**
     * 更新人
     */
    @TableField("update_by")
    private String updateBy;
    @TableField(exist = false)
    private String updateByName;

    /**
     * 请求参数
     */
    @TableField(exist = false)
    private List<ManageSourceParamEntity> params;
    /**
     * 响应字段列表
     */
    @TableField(exist = false)
    private List<ManageSourceFieldEntity> respFields;

}

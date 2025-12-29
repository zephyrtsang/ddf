package com.yelink.dfs.entity.feed;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author yangyang
 * @Description 品质反馈定义表
 * @Date 2022/3/29 17:56
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_feed_back_definition")
public class FeedBackDefinitionEntity {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 物料编码
     */
    @TableField(value = "material_code")
    protected String materialCode;

    /**
     * 物料类型
     */
    @TableField(value = "type")
    protected Integer type;

    /**
     * 物料类型查询（逗号分割）
     */
    @TableField(exist = false)
    private String types;

    /**
     * 物料类型名称
     */
    @TableField(value = "type_name")
    protected String typeName;

    /**
     * 物料名称
     */
    @TableField(value = "material_name")
    protected String materialName;

    /**
     * 物料规格
     */
    @TableField(value = "standard")
    protected String standard;

    /**
     * 物料规格
     */
    @TableField(value = "remark")
    protected String remark;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 创建人
     */
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 更新人
     */
    @TableField(value = "update_by")
    private String updateBy;


    /**
     * 当前页
     */
    @TableField(exist = false)
    private Integer currentPage;
    /**
     * 当前页的个数
     */
    @TableField(exist = false)
    private Integer size;
}

package com.yelink.dfs.entity.node;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * @author xiong
 * @Date 2022-04-22 10:34
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_node_sequence")
public class NodeSequenceEntity extends Model<NodeSequenceEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    /**
     * 节点配置代号
     */
    @TableField(value = "node_configure_code")
    private String nodeConfigureCode;
    /**
     * 顺序
     */
    @TableField(value = "sequence")
    private Integer sequence;

    /**
     * 节点定义编号
     */
    @TableField(value = "node_definition_code")
    private String nodeDefinitionCode;

    /**
     * 节点定义名称
     */
    @TableField(value = "node_definition_name")
    private String nodeDefinitionName;
    /**
     * 是否选择
     */
    @TableField(value = "is_select")
    private Boolean isSelect;

    /**
     * 创建人
     */
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 修改人
     */
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 修改时间
     */
    @TableField(value = "update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}

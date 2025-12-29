package com.yelink.dfs.entity.node;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author xiong
 * @Date 2022-04-22 10:34
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_node_definition_exception")
public class NodeDefinitionExceptionEntity extends Model<NodeDefinitionExceptionEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 节点定义id
     */
    @TableField(value = "node_definition_id")
    private Integer nodeDefinitionId;

    /**
     * 节点异常定义id
     */
    @TableField(value = "node_exception_id")
    private Integer nodeExceptionId;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}

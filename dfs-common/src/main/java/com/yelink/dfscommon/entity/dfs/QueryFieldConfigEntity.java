package com.yelink.dfscommon.entity.dfs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.yelink.dfscommon.constant.Constants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 查询字段配置表
 *
 * @author zhenghengqiu
 * @Date 2023-04-17 15:59
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_query_field_config")
public class QueryFieldConfigEntity extends Model<QueryFieldConfigEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @Schema(description = "Id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 前缀
     */
    @Schema(description = "前缀")
    @TableField(value = "prefix")
    private String prefix;

    /**
     * 字段编码
     */
    @Schema(description = "字段编码")
    @TableField(value = "field_code")
    private String fieldCode;

    /**
     * 字段名称
     */
    @Schema(description = "字段名称")
    @TableField(value = "field_name")
    private String fieldName;

    /**
     * 表字段
     */
    @Schema(description = "表字段")
    @TableField(value = "table_field_code")
    private String tableFieldCode;

    /**
     * 备注
     */
    @Schema(description = "备注")
    @TableField(value = "remark")
    private String remark;

    /**
     * 字段
     */
    @Schema(description = "字段")
    @TableField(exist = false)
    private String field;

    public String getField() {
        return prefix + Constants.SPOT + fieldCode;
    }

}

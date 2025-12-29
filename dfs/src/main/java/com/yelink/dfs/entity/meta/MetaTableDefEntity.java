package com.yelink.dfs.entity.meta;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author idea
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_meta_table_def")
public class MetaTableDefEntity extends Model<MetaTableDefEntity> {

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @TableField("def_id")
    private Integer defId;

    @TableField("table_id")
    private Integer tableId;

    /**
     * 是否为附属表
     */
    @TableField("attached")
    private Boolean attached;
}

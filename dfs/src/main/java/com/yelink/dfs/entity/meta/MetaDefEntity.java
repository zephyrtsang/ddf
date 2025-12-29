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
@TableName("dfs_meta_def")
public class MetaDefEntity extends Model<MetaDefEntity> {

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @TableField("name")
    private String name;

    @TableField("cleanable")
    private Boolean cleanable;

    @TableField("group_name")
    private String groupName;
}

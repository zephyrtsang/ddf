package com.yelink.dfscommon.entity.dfs.barcode;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 标签类型与tag的关联标
 *
 * @author zhuangweiqin
 * @Date 2024-07-01 11:44
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_label_type_tag_relate")
public class LabelTypeTagRelateEntity extends Model<LabelTypeTagRelateEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 标签类型编码
     */
    @Schema(description = "标签类型编码")
    @TableField(value = "label_type_code")
    private String labelTypeCode;

    /**
     * tag
     */
    @Schema(description = "tag")
    @TableField(value = "tag")
    private String tag;

}

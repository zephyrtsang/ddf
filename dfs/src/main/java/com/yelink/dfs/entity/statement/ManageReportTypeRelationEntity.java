package com.yelink.dfs.entity.statement;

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
 * 报表和类型关联表(DfsManageReportTypeRelation)实体类
 *
 * @author makejava
 * @since 2024-08-16 11:26:59
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("dfs_manage_report_type_relation")
public class ManageReportTypeRelationEntity extends Model<ManageReportTypeRelationEntity> {
    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    /**
     * 报表id
     */
    @TableField("report_id")
    private Integer reportId;
    /**
     * 报表类型id
     */
    @TableField("type_id")
    private Integer typeId;
}

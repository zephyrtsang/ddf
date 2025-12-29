package com.yelink.dfs.entity.statement;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.oplog.annotation.OpLogField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * 报表类型(DfsManageReportType)实体类
 *
 * @author makejava
 * @since 2024-08-16 11:26:38
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("dfs_manage_report_type")
public class ManageReportTypeEntity extends Model<ManageReportTypeEntity> {
    /**
     * 报表类型id
     */
    @TableId(value = "type_id", type = IdType.AUTO)
    @OpLogField(name = "报表类型id", isKey = true)
    private Integer typeId;
    /**
     * 报表类型名称
     */
    @TableField("type_name")
    @OpLogField(name = "报表类型名称", isKey = true)
    private String typeName;

    /**
     * 关联了该类型的报表
     */
    @TableField(exist = false)
    private List<ManageReportEntity> manageReports;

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
    /**
     * 更新人
     */
    @TableField("update_by")
    private String updateBy;
}

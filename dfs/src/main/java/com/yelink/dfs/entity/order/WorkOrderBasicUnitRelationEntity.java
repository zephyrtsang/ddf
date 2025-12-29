package com.yelink.dfs.entity.order;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfscommon.constant.model.WorkCenterTypeEnum;
import com.yelink.oplog.annotation.OpLogField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_work_order_basic_unit_relation")
public class WorkOrderBasicUnitRelationEntity {

    @TableId(type = IdType.AUTO)
    private Integer id;

    @TableField("work_order_number")
    private String workOrderNumber;

    @TableField("work_center_id")
    private Integer workCenterId;

    @TableField("work_center_type")
    @OpLogField(name = "工作中心类型", isKey = true, enumClass = WorkCenterTypeEnum.class)
    private String workCenterType;

    @TableField("production_basic_unit_id")
    private Integer productionBasicUnitId;

    @TableField("production_basic_unit_code")
    private String productionBasicUnitCode;

    @TableField("production_basic_unit_name")
    @OpLogField(name = "生产基本单元名称", isKey = true)
    private String productionBasicUnitName;

    /**
     * 隔离id: ${工作中心id}-${生产基本单元id}
     */
    @TableField("isolation_id")
    private String isolationId;

    /**
     * 是否正在投产当前工单
     */
    @TableField("is_producing")
    private Boolean isProducing;

    @TableField("create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    public String getUniCode() {
        return workOrderNumber
                + Constant.UNDERLINE + workCenterType
                + Constant.UNDERLINE + productionBasicUnitId
                ;
    }
}
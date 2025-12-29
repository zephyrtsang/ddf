package com.yelink.dfs.entity.order;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * @author yangyang
 * @Description 人员计件计时管理表
 * @Date 2022/8/2 14:58
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_staff_piece_work_time")
public class StaffPieceWorkTimeEntity extends Model<StaffPieceWorkTimeEntity> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 人员计件计时id
     */
    @TableId(value = "staff_piece_work_time_id", type = IdType.AUTO)
    private Integer staffPieceWorkTimeId;

    /**
     * 员工编号
     */
    @TableField(value = "staff_code")
    private String staffCode;

    /**
     * 员工姓名
     */
    @TableField(value = "staff_name")
    private String staffName;

    /**
     * 生产日期
     */
    // @LogTag(name = "生产日期")
    @OpLogField(name = "生产日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @TableField(value = "product_record")
    private Date productRecord;

    /**
     * 班次
     */
    @TableField(value = "shift")
    private String shift;

    /**
     * 生产工单
     */
    @TableField(value = "work_order_number")
    private String workOrderNumber;

    /**
     * 作业工单
     */
    @TableField(value = "assignment_number")
    private String assignmentNumber;

    /**
     * 生产数量
     */
    @TableField(value = "product_num")
    private Double productNum;

    /**
     * 工时
     */
    @TableField(value = "hours")
    private Double hours;

    /**
     * 上报时间
     */
    @TableField(value = "report_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date reportTime;

    /**
     * 报工记录id
     */
    @TableField(value = "report_id")
    private Integer reportId;


    @Override
    public Serializable pkVal() {
        return this.staffPieceWorkTimeId;
    }


}

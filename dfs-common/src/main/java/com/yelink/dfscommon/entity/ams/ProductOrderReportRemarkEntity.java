package com.yelink.dfscommon.entity.ams;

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
import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

/**
 * 生产订单报工 生产备注
 *
 * @author Chensn
 * @Date 2022-11-21 11:56
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("ams_product_order_report_remark")
public class ProductOrderReportRemarkEntity extends Model<ProductOrderReportRemarkEntity> {
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 生产订单id
     */
    @NotNull(groups = {Insert.class}, message = "生产订单id不能为空")
    @TableField(value = "product_order_id")
    private Integer productOrderId;

    /**
     * 工单id
     */
    @NotNull(groups = {Insert.class}, message = "工单id不能为空")
    @TableField(value = "work_order_id")
    private Integer workOrderId;

    /**
     * 工艺工序id
     */
    @NotNull(groups = {Insert.class}, message = "工艺工序id不能为空")
    @TableField(value = "craft_procedure_id")
    private Integer craftProcedureId;


    /**
     * 工序名
     */
    @TableField(value = "procedure_name")
    private String procedureName;

    /**
     * 上报时间
     */
    @TableField(value = "report_time")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date reportTime;


    /**
     * 上报人
     */
    @TableField(value = "report_by")
    private String reportBy;

    /**
     * 生产备注
     */
    @TableField(value = "work_remark")
    private String workRemark;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

    public interface Insert {
    }

    public interface Update {
    }

}

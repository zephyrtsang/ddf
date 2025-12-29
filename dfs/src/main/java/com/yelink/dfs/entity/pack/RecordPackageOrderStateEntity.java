package com.yelink.dfs.entity.pack;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * 包装层级
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_record_package_order_state")
public class RecordPackageOrderStateEntity extends Model<RecordPackageOrderStateEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 包装工单id
     */
    @TableField(value = "package_order_id")
    private Integer packageOrderId;

    /**
     * 包装工单号
     */
    @TableField(value = "package_order_number")
    private String packageOrderNumber;

    /**
     * 状态
     */
    @TableField(value = "state")
    private Integer state;

    /**
     * 状态名称
     */
    @TableField(exist = false)
    private String stateName;

    /**
     * 时间
     */
    @TableField(value = "time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date time;

    /**
     * 操作员
     */
    @TableField(value = "operator")
    private String operator;

    /**
     * 操作员名称
     */
    @TableField(exist = false)
    private String operatorName;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}

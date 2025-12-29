package com.yelink.dfs.entity.common;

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
 * 单据操作记录
 *
 * @author Chensn
 * @Date 2022-07-07 16:24
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_order_change_log")
public class OrderChangeLogEntity extends Model<OrderChangeLogEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 操作模块
     */
    @TableField(value = "model")
    private String model;

    /**
     * 单据编号
     */
    @TableField(value = "order_number")
    private String orderNumber;

    /**
     * 标题
     */
    @TableField(value = "title")
        private String title;


    /**
     * 操作描述
     */
    @TableField(value = "des")
    private String des;

    /**
     * 操作人账号
     */
    @TableField(value = "username")
    private String username;

    /**
     * 操作人姓名
     */
    @TableField(value = "nickname")
    private String nickname;

    /**
     * 操作日期
     */
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}

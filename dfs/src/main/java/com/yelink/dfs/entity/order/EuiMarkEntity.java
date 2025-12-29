package com.yelink.dfs.entity.order;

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

import java.util.Date;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/3/8
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_eui_mark")
public class EuiMarkEntity extends Model<EuiMarkEntity> {

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    /**
     * eui
     */
    @TableField(value = "eui")
    private String eui;
    /**
     * 计数表上次计算记录id
     */
    @TableField(value = "count_id")
    private Integer countId;
    /**
     * 计数表上次记录时间
     */
    @TableField(value = "count_record_time")
    private Date countRecordTime;
    /**
     * 记录类型
     */
    @TableField(value = "type")
    private String type;
    /**
     * 记录id
     */
    @TableField(value = "record_id")
    private Integer recordId;

    @TableField(exist = false)
    private Double count;
}

package com.yelink.dfs.entity.screen;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * @author huangxiaocheng
 * @Date 2021-06-03 11:57
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_config_yzj_screen")
public class ConfigYzjScreenEntity extends Model<ConfigYzjScreenEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 屏幕eui
     */
    @TableField(value = "eui")
    private String eui;

    /**
     * 屏幕标题
     */
    @TableField(value = "screen_name")
    private String screenName;

    /**
     * 模型id
     */
    @TableField(value = "model_id")
    private Integer modelId;

    /**
     * 设备id
     */
    @TableField(value = "device_id")
    private Integer deviceId;

    /**
     * 设备名
     */
    @TableField(value = "device_name")
    private String deviceName;

    /**
     * 指标名
     */
    @TableField(value = "target_name")
    private String targetName;

    /**
     * 指标名中文名
     */
    @TableField(value = "target_cnname")
    private String targetCnname;

    /**
     * 显示类型（1-详情 2-图表 3-告警 4-人员 5-灯检1 6-灯检2  7-OEE 8-联动）
     */
    @TableField(value = "type")
    private Integer type;

    /**
     * 创建时间
     */
    @TableField(value = "create_date")
    private Date createDate;

    /**
     * 修改时间
     */
    @TableField(value = "update_date")
    private Date updateDate;

    /**
     * 车间名称
     */
    @TableField(value = "grid_name")
    private String gridName;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}

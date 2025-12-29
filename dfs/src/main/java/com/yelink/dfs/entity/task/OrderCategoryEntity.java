package com.yelink.dfs.entity.task;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @Description: 表单配置
 * @Author: zengzhengfu
 * @Date: 2024/12/5
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_order_category")
public class OrderCategoryEntity extends Model<OrderCategoryEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @Schema(description = "Id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 单据类型
     */
    @Schema(description = "单据类型")
    @TableField(value = "order_category")
    private String orderCategory;

    /**
     * 单据名称
     */
    @Schema(description = "单据名称")
    @TableField(value = "order_name")
    private String orderName;

    /**
     * 小程序id
     */
    @Schema(description = "小程序id")
    @TableField(value = "application_id")
    private String applicationId;

    /**
     * 详情路由
     */
    @Schema(description = "详情路由")
    @TableField(value = "detail_path")
    private String detailPath;

    /**
     * 请求前缀
     */
    @Schema(description = "请求前缀")
    @TableField(value = "request_prefix")
    private String requestPrefix;

    /**
     * 是否展示
     */
    @Schema(description = "是否展示", hidden = true)
    @TableField(value = "is_show")
    private Boolean isShow;

    /**
     * 是否系统数据
     */
    @Schema(description = "是否系统数据", hidden = true)
    @TableField(value = "is_sys_data")
    private Boolean isSysData;

    /**
     * x轴
     */
    @Schema(description = "x轴")
    @TableField(value = "location_x")
    private Double locationX;

    /**
     * y轴
     */
    @Schema(description = "y轴")
    @TableField(value = "location_y")
    private Double locationY;

    /**
     * 背景色
     */
    @Schema(description = "背景色")
    @TableField(value = "background_color")
    private String backgroundColor;

    /**
     * 字体色
     */
    @Schema(description = "字体色")
    @TableField(value = "font_color")
    private String fontColor;

    /**
     * 下推流程图横坐标
     */
    @Schema(description = "下推流程图横坐标")
    @TableField(value = "push_down_location_x")
    private Double pushDownLocationX;

    /**
     * 下推流程图纵坐标
     */
    @Schema(description = "下推流程图纵坐标")
    @TableField(value = "push_down_location_y")
    private Double pushDownLocationY;

}

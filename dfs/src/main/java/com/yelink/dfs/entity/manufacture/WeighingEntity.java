package com.yelink.dfs.entity.manufacture;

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
 * @author zengzhengfu
 * @Date 2020-12-22 16:01
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_weighing")
public class WeighingEntity extends Model<WeighingEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "weighing_id", type = IdType.AUTO)
    private Integer weighingId;

    /**
     * 运单号
     */
    @TableField(value = "tracking_number")
    private String trackingNumber;

    /**
     * 车牌号
     */
    @TableField(value = "car_number")
    private String carNumber;

    /**
     * 司机姓名
     */
    @TableField(value = "driver_name")
    private String driverName;

    /**
     * 称重地址
     */
    @TableField(value = "address")
    private String address;

    /**
     * 经度
     */
    @TableField(value = "lng")
    private String lng;

    /**
     * 纬度
     */
    @TableField(value = "lat")
    private String lat;

    /**
     * 来料名
     */
    @TableField(value = "materiel_name")
    private String materielName;

    /**
     * 来源
     */
    @TableField(value = "source")
    private String source;

    /**
     * 批次编号
     */
    @TableField(value = "batch_number")
    private String batchNumber;

    /**
     * 第一次称重
     */
    @TableField(value = "first_weighing")
    private Double firstWeighing;

    /**
     * 第一次称重照片
     */
    @TableField(value = "first_weighing_img")
    private String firstWeighingImg;

    /**
     * 第二次称重
     */
    @TableField(value = "second_weighing")
    private Double secondWeighing;

    /**
     * 第二次称重照片
     */
    @TableField(value = "second_weighing_img")
    private String secondWeighingImg;

    /**
     * 铅封照片
     */
    @TableField(value = "seal_img")
    private String sealImg;

    /**
     * 单位
     */
    @TableField(value = "unit")
    private String unit;

    /**
     * 修改人工号
     */
    @TableField(value = "update_by_id")
    private String updateById;

    /**
     * 更新人
     */
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 登记人
     */
    @TableField(value = "recorder")
    private String recorder;
    /**
     * 登记人工号
     */
    @TableField(value = "create_by_id")
    private String createById;

    /**
     * 创建人
     */
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 更新时间
     */
    @TableField(value = "update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;


    @Override
    public Serializable pkVal() {
        return this.weighingId;
    }

}

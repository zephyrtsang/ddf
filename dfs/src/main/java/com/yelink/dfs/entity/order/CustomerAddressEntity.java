package com.yelink.dfs.entity.order;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.yelink.oplog.annotation.OpLogField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author sunwu
 * @Date 2024/1/4 10:33
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("dfs_customer_address")
public class CustomerAddressEntity extends Model<CustomerAddressEntity> {

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    /**
     * 客户id
     */
    @TableField("customer_id")
    private Integer customerId;
    /**
     * 客户编号
     */
    @TableField("customer_code")
    @OpLogField(name = "客户编号", isKey = true)
    private String customerCode;
    /**
     * 省份id
     */
    @TableField("province_id")
    private Integer provinceId;
    /**
     * 省份名称
     */
    @TableField("province_name")
    @OpLogField(name = "省份名称", isKey = true)
    private String provinceName;
    /**
     * 城市id
     */
    @TableField("city_id")
    private Integer cityId;
    /**
     * 城市名称
     */
    @TableField("city_name")
    @OpLogField(name = "城市名称", isKey = true)
    private String cityName;
    /**
     * 区域id
     */
    @TableField("area_id")
    private Integer areaId;
    /**
     * 区域名称
     */
    @TableField("area_name")
    @OpLogField(name = "区域名称", isKey = true)
    private String areaName;
    /**
     * 详细地址
     */
    @TableField("detail_address")
    @OpLogField(name = "详细地址", isKey = true)
    private String detailAddress;
    /**
     * 客户地址：省份名称+城市名称+区域名称+详细地址
     */
    @TableField(exist = false)
    private String customerAddress;
    /**
     * 联系人
     */
    @TableField("contact_person")
    private String contactPerson;
    /**
     * 联系方式
     */
    @TableField("phone")
    private String phone;
    /**
     * 是否为默认地址
     */
    @TableField("is_default")
    private Boolean isDefault;
//    /**
//     * 电子邮箱
//     */
//    @TableField("email")
//    private String email;

}

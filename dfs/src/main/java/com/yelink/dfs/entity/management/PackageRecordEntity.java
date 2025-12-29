package com.yelink.dfs.entity.management;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.management.dto.PackagingPropertiesDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author xiong
 * @Date 2021-11-16 17:58
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_package_record")
public class PackageRecordEntity extends Model<PackageRecordEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 批次号
     */
    @TableField(value = "bar_code")
    private String barCode;

    /**
     * 工单编号
     */
    @TableField(value = "work_order_number")
    private String workOrderNumber;

    /**
     * 物料编号
     */
    @TableField(value = "material_code")
    private String materialCode;

    /**
     * 物料名称
     */
    @TableField(value = "material_name")
    private String materialName;

    /**
     * 上报时间 （操作时间）
     */
    @TableField(value = "report_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date reportTime;

    /**
     * 上报设备id
     */
    @TableField(value = "device_id")
    private Integer deviceId;
    /**
     * 上报设备名称
     */
    @TableField(exist = false)
    private String deviceName;

    /**
     * 包装属性json格式
     */
    @TableField(value = "package_attribute")
    private String packageAttribute;
    /**
     * 包装属性json格式
     */
    @TableField(exist = false)
    private List<PackagingPropertiesDTO> packageAttributeMap;

    /**
     * 包装属性(导出用)
     */
    @TableField(exist = false)
    private String attribute;

    /**
     * 产品SN
     */
    @TableField(value = "product_sn")
    private String productSn;

    /**
     * 操作类型 PackageRecordTypeEnum packaging-包装 devanning-拆箱
     */
    @TableField(value = "pack_type")
    private String packType;

    /**
     * 操作类型 名称
     */
    @TableField(exist = false)
    private String packTypeName;
    /**
     * 包装层级id
     */
    @TableField(value = "package_level_id")
    private Integer packageLevelId;

    /**
     * 包装层级
     */
    @TableField(exist = false)
    private Integer packageLevel;

    /**
     * 容器SN
     */
    @TableField(value = "container_sn")
    private String containerSn;

    /**
     * 操作人
     */
    @TableField(value = "operator")
    private String operator;

    /**
     * 数量
     */
    @TableField(value = "number")
    private Integer number;


    /**
     * 重量
     */
    @TableField(value = "weight")
    private Double weight;

    /**
     * 是否删除
     */
    @TableField(value = "is_delete")
    private Integer isDelete;

    /**
     * 操作人姓名
     */
    @TableField(exist = false)
    private String operatorName;

    /**
     * 产线ID
     */
    @TableField(value = "line_id")
    private Integer lineId;

    /**
     * 工位ID
     */
    @TableField(value = "fid")
    private Integer fid;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}

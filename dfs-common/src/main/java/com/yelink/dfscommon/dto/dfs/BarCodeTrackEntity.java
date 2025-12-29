package com.yelink.dfscommon.dto.dfs;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.annotation.LogTag;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author huangxiaocheng
 * @Date 2021-09-24 15:56
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_bar_code_track")
@LogTag(bean = "barCodeTrackServiceImpl", method = "getById", param = "id")
public class BarCodeTrackEntity extends Model<BarCodeTrackEntity> {

    /**
     * Id
     */
    private Integer id;

    /**
     * 批次号
     */
    private String barCode;

    /**
     * 批次号id
     */
    private Integer barCodeId;

    /**
     * 物料编码
     */
    private String materialCode;

    /**
     * 物料名称
     */
    private String materialName;

    /**
     * 跟踪方向（出入口类型、去向or来源）
     */
    private String trackingDirection;

    /**
     * 跟踪方向名称（出入口类型、去向or来源）
     */
    private String trackingName;

    /**
     * 跟踪方向--子类型
     */
    private String subInOrOutType;

    /**
     * 单据编号（出入库单号）
     */
    private String stockNo;

    /**
     * 单据名称（出入库名称）
     */
    private String stockName;

    /**
     * 单位
     */
    private String unit;

    /**
     * 出库数量
     */
    private Double num;

    /**
     * 出库数量校验值，前端修改时校验用
     */
    private Double checkNum;

    /**
     * 当前库存数量
     */
    private Double allNum;

    /**
     * 条码类型名字（不同类型关联不同单号）
     */
    private String ruleTypeName;

    /**
     * 所在仓库名字
     */
    private String warehouseName;

    /**
     * 所在仓库代号
     */
    private String warehouseCode;


    /**
     * 创建人
     */
    private String createBy;

    /**
     * 修改人
     */
    private String updateBy;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 修改时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 入库时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date warehousingDate;

    /**
     * 在库时长
     */
    private String stockDuration;

    /**
     * 库位编码
     */
    private String stockLocationNum;

    /**
     * 库位名称
     */
    private String stockLocationName;

    /**
     * 备注
     */
    private String remark;

    /**
     * 出入库单据
     */
    @TableField(exist = false)
    private String inAndOutOdd;

    /**
     * 出入库类型
     */
    @TableField(exist = false)
    private String inAndOutType;

    /**
     * 关联单据类型
     */
    @TableField(exist = false)
    private String relationType;

    /**
     * 关联单据
     */
    @TableField(exist = false)
    private String relationOdd;

    /**
     * 出库数量
     */
    @TableField(exist = false)
    private Double outboundQuantity;

    /**
     * 出库数量
     */
    @TableField(exist = false)
    private Double receiptQuantity;

}

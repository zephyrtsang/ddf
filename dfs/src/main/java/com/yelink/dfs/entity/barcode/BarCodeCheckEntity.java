package com.yelink.dfs.entity.barcode;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.entity.dfs.MaterialEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 批次库存初始化
 * @author
 * @Date 2023-01-29 12:30
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BarCodeCheckEntity extends Model<BarCodeEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @Schema(description = "主键")
    @TableId(value = "check_id", type = IdType.AUTO)
    private Integer checkId;

    /**
     * 盘点单号
     */
    @TableField(value = "check_number")
    private String checkNumber;

    /**
     * 库房id
     */
    @Schema(description = "库房id")
    @TableField(value = "warehouse_id")
    private Integer warehouseId;

    /**
     * 库房名称
     */
    @Schema(description = "库房名称")
    @TableField(value = "warehouse_name")
    private String warehouseName;

    /**
     * 盘点类型
     */
    @Schema(description = "盘点类型")
    @TableField(value = "check_type")
    private String checkType;

    /**
     * 操作人
     */
    @Schema(description = "操作人")
    @TableField(value = "check_by")
    private String checkBy;

    /**
     * 库存盘点时间
     */
    @Schema(description = "库存盘点时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "check_time")
    private Date checkTime;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 修改人
     */
    @Schema(description = "修改人")
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 修改时间
     */
    @Schema(description = "修改时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 盘点物料列表
     */
    @Schema(description = "批次物料列表")
    @TableField(exist = false)
    private List<BarCodeEntity> materielEntities;


    /**
     * 物料字段
     */
    @Schema(description = "物料字段")
    @TableField(exist = false)
    private MaterialEntity materialFields;


    @Override
    public Serializable pkVal() {
        return this.checkId;
    }


}

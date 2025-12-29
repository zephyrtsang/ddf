package com.yelink.dfs.entity.code.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.yelink.dfs.entity.product.MaterialEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author yangyang
 * @Description 扫描批次后展示给前端的对象
 * @Date 2022/4/1 10:30
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BarCodeScanDTO {
    /**
     * 物料字段
     */
    @TableField(exist = false)
    private MaterialEntity materialFields;

    /**
     * 物料编码
     */
    private String materialCode;
    /**
     * 批次码
     */
    private String batchNumber;
    /**
     * 供应商
     */
    private String supplierName;
    /**
     * 数量
     */
    private Double materialNum;
}

package com.yelink.dfs.entity.code.dto;

import com.yelink.dfs.open.v2.barcode.dto.GenerateAndInsertBarCodeV2DTO;
import com.yelink.dfs.open.v2.code.dto.GenerateAndInsertCodeV2DTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author yangyang
 * @Description 打印流水码的打印条件
 * @Date 2022/4/1 10:30
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CodeAndBatchAddDTO {

    /**
     * 是否成品入库
     */
    private Boolean isFinishInWarehouse;

    /**
     * 批次号
     */
    private String barCode;

    /**
     * 是否新增批次
     */
    private Boolean isAddBarCode;

    /**
     * 批次生成信息
     */
    private GenerateAndInsertBarCodeV2DTO barCodeDTO;

    /**
     * 条码生成信息
     */
    private GenerateAndInsertCodeV2DTO codeDTO;

}

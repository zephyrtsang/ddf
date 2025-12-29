package com.yelink.dfscommon.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * 下载打印单据模板
 * @author zm
 * @date 2023-2-14
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ExportBillBatchDTO {

    /**
     * 单据模板地址
     */
    private String fileAddress;

    /**
     * 单据名称
     */
    private String fileName;

    /**
     * 勾选的单据号
     */
    private  List<String> exportBillNumberList;

}

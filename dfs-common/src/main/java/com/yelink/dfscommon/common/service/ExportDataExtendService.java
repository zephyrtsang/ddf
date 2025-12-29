package com.yelink.dfscommon.common.service;

import com.yelink.dfscommon.dto.ExportBillBatchDTO;

import java.io.File;

/**
 * @description: 下载打印单据标准模板方法
 * @author: zm
 * @time: 2023/2/15
 */
public interface ExportDataExtendService extends ExportDataService{


    /**
     * 导出pdf文件
     * @param batchDTO
     * @return
     */
    File asposePrintDataToPdf(ExportBillBatchDTO batchDTO);


    /**
     * 导出excel文件
     * @param batchDTO
     * @return
     */
    File asposePrintDataToExcel(ExportBillBatchDTO batchDTO);



}

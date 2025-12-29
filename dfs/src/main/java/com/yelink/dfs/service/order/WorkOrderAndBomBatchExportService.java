package com.yelink.dfs.service.order;

import com.yelink.dfs.entity.order.vo.WorkOrderBatchVO;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;

/**
 * 【中山泛华】批量导出工单以及BOM信息
 * @author liangyurong
 * @date 2022-9-21 16:12
 */
public interface WorkOrderAndBomBatchExportService {


    /**
     * 使用free将工单信息和bom信息导出为pdf
     * 注意：此方法对单个excel最长限制三页，超过三页不会再进行转换
     * @param batchVO  模板文件地址、生产工单编号列表
     * @return
     */
    File freePrintDataToPdf( WorkOrderBatchVO batchVO) ;

    /**
     * 使用aspose包的方式将工单信息和bom信息导出为pdf
     * @param batchVO
     * @return
     */
    File asposePrintDataToPdf(WorkOrderBatchVO batchVO);

    /**
     * 上传模板
     * @param username
     * @param file
     */
    void uploadTemplate(String username,MultipartFile file);

    /**
     * 默认模板下载
     * @return
     */
    byte[] downloadDefaultTemplate();

    /**
     * 根据id删除模板数据
     * @param id
     */
    void removeTemplateById(Integer id);

    /**
     * 导出单据为EXCEL
     * @param batchVO
     * @throws Exception
     */
    File asposePrintDataToExcel( WorkOrderBatchVO batchVO);
}


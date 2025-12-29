package com.yelink.dfs.service.impl.target;

import cn.hutool.extra.spring.SpringUtil;
import com.alibaba.excel.EasyExcel;
import com.asyncexcel.core.inner.HeaderRgbWriteHandler;
import com.asyncexcel.core.inner.WidthCellWriteHandler;
import com.asyncexcel.core.model.ExcelTask;
import com.asyncexcel.springboot.context.service.IExcelTaskService;
import com.yelink.dfs.constant.target.JingzhiVectorEnum;
import com.yelink.dfs.entity.common.UploadEntity;
import com.yelink.dfs.entity.sys.dto.DataPageDTO;
import com.yelink.dfs.entity.sys.vo.DataPageVO;
import com.yelink.dfs.service.common.UploadService;
import com.yelink.dfs.service.target.TargetModelService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 *
 * @author idea
 */
@Service
@Slf4j
public class TargetModelExtendService {
    @Resource
    private TargetModelService targetModelService;
    @Resource
    private UploadService uploadService;
    @Resource
    private IExcelTaskService excelTaskService;

    @Async
    @EventListener(ApplicationReadyEvent.class)
    public void jingzhiVector() {
        TargetModelService targetModelService = SpringUtil.getBean(TargetModelService.class);
        for (JingzhiVectorEnum vector : JingzhiVectorEnum.values()) {
            // 配合flyway打的标记，项目就绪后执行，执行需要串行（他们的接口特性）
            if(vector.needTrigger()) {
                int tryCount = 0;
                while (tryCount < 3) {
                    try {
                        targetModelService.aiVector(vector);
                        break;
                    }catch (Exception e) {
                        tryCount ++;
                        log.error("【AI向量化信息】 - {} 接口调用失败.", vector.name, e);
                    }
                    try {
                        TimeUnit.MINUTES.sleep(10);
                        log.info("【AI向量化信息】 - {} 接口开始第{}次重试.", vector.name, tryCount);
                    } catch (InterruptedException ex) {
                        break;
                    }
                }
            }
        }
    }

    @Async
    public void asyncExport(DataPageDTO dto, ExcelTask task) {
        dto.setCurrent(1);
        dto.setSize(10000);
        DataPageVO dataPageVO = targetModelService.dataPage(dto);
        String fileName = dataPageVO.getTargetCnName();

        // 构建表头
        Map<String, String> customHeaders = dataPageVO.getColumnCodeNameMap();
        List<LinkedHashMap<String, Object>> records = dataPageVO.getPage().getRecords();
        List<List<String>> head = new ArrayList<>();
        for (String header : customHeaders.values()) {
            head.add(Collections.singletonList(header));
        }
        // 构建数据
        List<List<Object>> data = buildData(records, customHeaders);
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            EasyExcel.write(outputStream)
                    .head(head)
                    .sheet("指标数据")
                    .registerWriteHandler(new HeaderRgbWriteHandler())
                    .registerWriteHandler(new WidthCellWriteHandler())
                    .doWrite(data);

            MultipartFile multipartFile = new MockMultipartFile(
                    fileName + ".xlsx",
                    fileName + ".xlsx",
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                    outputStream.toByteArray()
            );
            UploadEntity uploadEntity = uploadService.uploadReferencedFile(multipartFile, task.getCreateUserCode());
            task.setStatus(2);
            task.setTotalCount(dataPageVO.getPage().getTotal());
            task.setSuccessCount(dataPageVO.getPage().getTotal());
            task.setFailedCount(0L);
            task.setFileUrl(uploadEntity.getUrl());
            excelTaskService.updateById(task);

        } catch (Exception e) {
            log.error("指标[{}]导出失败", fileName, e);
            task.setStatus(3);
            task.setTotalCount(dataPageVO.getPage().getTotal());
            task.setSuccessCount(0L);
            task.setFailedCount(dataPageVO.getPage().getTotal());
            task.setFailedMessage(e.getMessage());
            excelTaskService.updateById(task);
        }
    }
    private List<List<Object>> buildData(List<LinkedHashMap<String, Object>> dataList,
                                         Map<String, String> headers) {
        List<List<Object>> result = new ArrayList<>();
        for (Map<String, Object> dataMap : dataList) {
            List<Object> row = new ArrayList<>();
            for (Map.Entry<String, String> header : headers.entrySet()) {
                row.add(dataMap.getOrDefault(header.getKey(), "")); // 没有该字段就填空字符串
            }
            result.add(row);
        }
        return result;
    }
}

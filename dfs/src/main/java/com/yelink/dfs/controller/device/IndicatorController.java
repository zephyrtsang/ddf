package com.yelink.dfs.controller.device;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.service.common.ImportProgressService;
import com.yelink.dfs.service.device.IndicatorService;
import com.yelink.dfscommon.constant.RedisKeyPrefix;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.utils.ExcelTemplateImportUtil;
import com.yelink.dfscommon.utils.ExcelUtil;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;

/**
 * @author Shawn
 * @description:
 * @time 2021/5/26 15:02
 */
@Slf4j
@RestController
@RequestMapping("/indicator")
public class IndicatorController extends BaseController {
    @Resource
    private IndicatorService indicatorService;
    @Resource
    private ImportProgressService importProgressService;

    //    @GetMapping("/list")
//    public ResponseData listData(@RequestParam(value = "tableName", required = false) String tableName,
//                                 @RequestParam(value = "fieldName", required = false) String fieldName) {
//        List<IndicatorEntity> list = indicatorService.getDateList(tableName, fieldName,92);
//        return success(list);
//
//    }
    @GetMapping("add")
    public ResponseData add(@RequestParam(value = "tableName", required = false) String tableName,
                            @RequestParam(value = "fieldName", required = false) String fieldName) {
//        int x = indicatorService.addIndicator(tableName, fieldName, 92, "203", new Date());
//        if (x > 0) {
//            return success();
//        } else {
//            return fail();
//        }
        return null;
    }


/*    @GetMapping("list")
    public ResponseData list() {
        Map<String, IndicatorEntityDTO> list = new HashMap<String, IndicatorEntityDTO>(10);
        IndicatorEntityDTO indicatorEntityDTO = IndicatorEntityDTO.builder()
                .id("1")
                .dataVal("18")
                .targetName("洗瓶机速度").build();
        list.put("c", indicatorEntityDTO);
        return success(list);

    }*/


    /**
     * 设备数采历史导入：默认模板下载
     */
    @GetMapping("/export/default/template")
    public void downloadMaterialUsedDefaultTemplate(HttpServletResponse response) throws IOException {
        //找到导出的模板
        byte[] bytes = ExcelUtil.exportDefaultExcel("classpath:template/deviceIndicatorsTemplate.xlsx");
        ExcelTemplateImportUtil.responseToClient(response, bytes, "设备数采历史指标导入默认模板" + Constant.XLSX);
    }


    /**
     * 数采数据导入
     */
    @PostMapping("/excel/import")
    public ResponseData importExcel(MultipartFile file) throws IOException {
        //1、判断导入文件的合法性
        ExcelUtil.checkImportExcelFile(file);
        // 安全处理文件名，只保留文件名部分，避免路径遍历攻击
        String safeFileName = new File(file.getOriginalFilename()).getName();
        indicatorService.importExcel(file.getInputStream(), safeFileName, getUsername());
        return success();
    }

    /**
     * 数采数据导入:
     * 获取数采数据导入的进度
     */
    @GetMapping("/import/progress")
    public ResponseData getIndicatorImportProgress() {
        return success(importProgressService.importProgress(RedisKeyPrefix.INDICATOR_IMPORT_PROGRESS));
    }

}

package com.yelink.dfs.service.impl.work.calendar;

import com.alibaba.excel.EasyExcelFactory;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.google.zxing.BarcodeFormat;
import com.spire.xls.Worksheet;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.ReportFormConstant;
import com.yelink.dfs.constant.barcode.BarCodeStateEnum;
import com.yelink.dfs.constant.common.ModelUploadFileEnum;
import com.yelink.dfs.constant.product.BomStateEnum;
import com.yelink.dfs.constant.product.MaterialStateEnum;
import com.yelink.dfs.entity.barcode.BarCodeEntity;
import com.yelink.dfs.entity.common.ModelUploadFileEntity;
import com.yelink.dfs.entity.common.UploadEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.vo.BomMaterialVO;
import com.yelink.dfs.entity.order.vo.WorkOrderAndBarCodeVO;
import com.yelink.dfs.entity.order.vo.WorkOrderAndBomBatchVO;
import com.yelink.dfs.entity.order.vo.WorkOrderBatchVO;
import com.yelink.dfs.entity.product.BomEntity;
import com.yelink.dfs.entity.product.BomRawMaterialEntity;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.product.ProcedureEntity;
import com.yelink.dfs.entity.product.vo.ProcedureImportVO;
import com.yelink.dfs.provider.FastDfsClientService;
import com.yelink.dfs.service.barcode.BarCodeService;
import com.yelink.dfs.service.common.ModelUploadFileService;
import com.yelink.dfs.service.common.config.OrderTypeConfigService;
import com.yelink.dfs.service.order.WorkOrderAndBomBatchExportService;
import com.yelink.dfs.service.order.WorkOrderProcedureRelationService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.BomRawMaterialService;
import com.yelink.dfs.service.product.BomService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.product.ProcedureService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.CategoryTypeEnum;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.barcode.BarCodeTypeEnum;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
import com.yelink.dfscommon.dto.common.config.BusinessTypeListVO;
import com.yelink.dfscommon.dto.common.config.OrderTypeSelectDTO;
import com.yelink.dfscommon.entity.common.ExcelExportTemplateSetDTO;
import com.yelink.dfscommon.utils.EasyExcelUtil;
import com.yelink.dfscommon.utils.ExcelDeleteRowUtils;
import com.yelink.dfscommon.utils.ExcelManageUtils;
import com.yelink.dfscommon.utils.PathUtils;
import com.yelink.dfscommon.utils.PdfUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.pdfbox.io.MemoryUsageSetting;
import org.apache.pdfbox.multipdf.PDFMergerUtility;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * @author liangyurong
 * @date 2022-09-21
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WorkOrderAndBomBatchExportServiceImpl implements WorkOrderAndBomBatchExportService {

    private final WorkOrderService workOrderService;
    private final MaterialService materialService;
    private final BomService bomService;
    private final BomRawMaterialService bomRawMaterialService;
    private final FastDfsClientService fastDfsClientService;
    private final ModelUploadFileService modelUploadFileService;
    private final WorkOrderProcedureRelationService workOrderProcedureRelationService;
    private final ProcedureService procedureService;
    private final OrderTypeConfigService orderTypeConfigService;
    private final BarCodeService barCodeService;
    private final SysUserService sysUserService;


    @Override
    public File freePrintDataToPdf(WorkOrderBatchVO batchVO) {
        // 1、创建创建一个空的文件夹, 用于存储单个Excel转成的pdf
        String dirPath = PathUtils.getAbsolutePath(this.getClass()) + File.separator + UUID.randomUUID();
        File templateFile = null;
        try {
            // 2、查找生产工单列表
            List<WorkOrderEntity> list = workOrderService.lambdaQuery()
                    .in(WorkOrderEntity::getWorkOrderNumber, batchVO.getWorkOrderNumberList())
                    .list();
            // 查询单据类型和业务类型
            List<BusinessTypeListVO> vos = orderTypeConfigService.getOrderTypeListByOrderCategory(OrderTypeSelectDTO.builder().categoryCode(CategoryTypeEnum.WORK_ORDER.getTypeCode()).build());
            Map<String, String> businessTypeMap = vos.stream().collect(Collectors.toMap(BusinessTypeListVO::getBusinessTypeCode, BusinessTypeListVO::getBusinessTypeName));
            Map<String, String> ordertTypeMap = vos.stream().flatMap(v -> v.getOrderTypeListVOList().stream()).collect(Collectors.toMap(BusinessTypeListVO.OrderTypeListVO::getOrderType, BusinessTypeListVO.OrderTypeListVO::getOrderTypeName));

            // 3、将工单信息转成对应的excel表格数据对象
            List<WorkOrderAndBomBatchVO> workOrderAndBomBatchVOs = list.stream().map(workOrderEntity -> {
                workOrderEntity.setBusinessTypeName(businessTypeMap.get(workOrderEntity.getBusinessType()));
                workOrderEntity.setOrderTypeName(ordertTypeMap.get(workOrderEntity.getOrderType()));
                WorkOrderAndBomBatchVO vo = buildWorkOrderAndBomBatchVO(workOrderEntity);
                List<BomMaterialVO> bomMaterialVos = getBomMaterialVos(workOrderEntity.getMaterialCode());
                vo.setBomMaterialVos(bomMaterialVos);
                return vo;
            }).collect(Collectors.toList());

            //4、下载模板文件
            templateFile = getTemplateFile(batchVO.getFileAddress());
            //5、将数据转成excel
            List<File> excelFiles = dealVoToExcel(templateFile, workOrderAndBomBatchVOs);
            if (excelFiles.size() > 0) {
                //多个excel文件转pdf
                return changeExcelsToPdf(excelFiles, batchVO.getFileName(), dirPath);
            }
            throw new ResponseException(RespCodeEnum.FILE_EXPORT_FAILED);
        } finally {
            FileUtils.deleteQuietly(templateFile);
            try {
                // 删除临时文件夹
                FileUtils.deleteDirectory(new File(dirPath));
            } catch (IOException e) {
                log.error("删除临时文件失败", e);
            }
        }
    }

    @Override
    public File asposePrintDataToPdf(WorkOrderBatchVO batchVO) {
        String excelDirectoryPath = null;
        String pdfDirectoryPath = null;
        try {
            //处理数据生成Excel
            excelDirectoryPath = dealData(batchVO);
            //excel文件转成pdf文件
            pdfDirectoryPath = PathUtils.getAbsolutePath(this.getClass()) + File.separator + UUID.randomUUID() + File.separator;
            boolean mkdirs = new File(pdfDirectoryPath).mkdirs();
            if (mkdirs) {
                File[] files = new File(excelDirectoryPath).listFiles();
                for (int i = 0; i < Objects.requireNonNull(files).length; i++) {
                    //调整行高
                    ExcelManageUtils.changeExcelHeight(files[i].getPath());
                    //excel文件转成pdf文件
                    PdfUtil.excelToPdf(files[i], pdfDirectoryPath);
                }
                //多个pdf文件合成一个pdf文件
                return mergePdf(pdfDirectoryPath, batchVO.getFileName());
            }
        }catch (Exception e) {
            log.error("生成二维码失败", e);
        }
        finally {
            //打扫战场
            //删除模板文件
            if (excelDirectoryPath != null) {
                FileUtils.deleteQuietly(new File(excelDirectoryPath));
            }
            if (pdfDirectoryPath != null) {
                FileUtils.deleteQuietly(new File(pdfDirectoryPath));
            }
        }
        return null;
    }

    @Override
    public File asposePrintDataToExcel(WorkOrderBatchVO batchVO) {
        String excelDirectoryPath = null;
        String pdfDirectoryPath = null;
        try {
            //处理数据生成Excel
            excelDirectoryPath = dealData(batchVO);
            //多个excel文件合并成多个sheet的单个Excel文件
            pdfDirectoryPath = PathUtils.getAbsolutePath(this.getClass()) + File.separator + "temp"  + File.separator + batchVO.getFileName() + Constant.XLSX;
            File[] files = new File(excelDirectoryPath).listFiles();
            if (files.length > 0) {
                //ExcelManageUtils.dealExcel(files, 1, 3,true);
                File file = ExcelManageUtils.mergerExcels(files,pdfDirectoryPath);
                return file;
            }
        } catch (Exception e) {
            log.error("单据转换成Excel失败");
            throw new RuntimeException(e);
        } finally {
            //打扫战场
            //删除模板文件
            if (excelDirectoryPath != null) {
                FileUtils.deleteQuietly(new File(excelDirectoryPath));
            }
        }
        return null;
    }

    /**
     * 处理数据生成Excel并返回
     *
     * @param batchVO
     * @return
     */
    private String dealData(WorkOrderBatchVO batchVO) throws Exception {
        File templateFile = null;
        // 1、查找生产工单列表
        List<WorkOrderEntity> list = workOrderService.lambdaQuery()
                .in(WorkOrderEntity::getWorkOrderNumber, batchVO.getWorkOrderNumberList())
                .list();
        // 查询单据类型和业务类型
        List<BusinessTypeListVO> vos = orderTypeConfigService.getOrderTypeListByOrderCategory(OrderTypeSelectDTO.builder().categoryCode(CategoryTypeEnum.WORK_ORDER.getTypeCode()).build());
        Map<String, String> businessTypeMap = vos.stream().collect(Collectors.toMap(BusinessTypeListVO::getBusinessTypeCode, BusinessTypeListVO::getBusinessTypeName));
        Map<String, String> ordertTypeMap = vos.stream().flatMap(v -> v.getOrderTypeListVOList().stream()).collect(Collectors.toMap(BusinessTypeListVO.OrderTypeListVO::getOrderType, BusinessTypeListVO.OrderTypeListVO::getOrderTypeName));

        // 2、将工单信息 + 关联物料信息转成模板文件对应的excel表格原始数据对象
        List<WorkOrderAndBomBatchVO> workOrderAndBomBatchVOs = list.stream().map(workOrderEntity -> {
            workOrderEntity.setBusinessTypeName(businessTypeMap.get(workOrderEntity.getBusinessType()));
            workOrderEntity.setOrderTypeName(ordertTypeMap.get(workOrderEntity.getOrderType()));
            WorkOrderAndBomBatchVO vo = buildWorkOrderAndBomBatchVO(workOrderEntity);
            //查询BOM信息
            List<BomMaterialVO> bomMaterialVos = getBomMaterialVos(workOrderEntity.getMaterialCode());
            // 查询工艺工序
            List<CraftProcedureEntity> craftProcedureEntities = workOrderProcedureRelationService.getCraftProcedureListByWorkOrderNumber(workOrderEntity.getWorkOrderNumber());
            if (!CollectionUtils.isEmpty(craftProcedureEntities)) {
                List<CraftProcedureEntity> craftProcedureEntityList = getProcedureCodeById(craftProcedureEntities);
                List<ProcedureImportVO> procedureImportVOS = ProcedureImportVO.setProcedureImport(craftProcedureEntityList);
                vo.setProcedureImportVOS(procedureImportVOS);
            }
            // 查询批次信息
            List<WorkOrderAndBarCodeVO> workOrderAndBarCodeVOS = getWorkOrderAndBarCodeVOS(workOrderEntity.getWorkOrderNumber());
            vo.setWorkOrderAndBarCodeVOS(workOrderAndBarCodeVOS);

            vo.setBomMaterialVos(bomMaterialVos);
            return vo;
        }).collect(Collectors.toList());
        if (org.springframework.util.CollectionUtils.isEmpty(workOrderAndBomBatchVOs)) {
            throw new ResponseException("数据为空,请确认");
        }
        //3、下载模板文件
        templateFile = getTemplateFile(batchVO.getFileAddress());
        //读取二维码导出配置
        List<ExcelExportTemplateSetDTO> exportTemplateSetDTOS = EasyExcelUtil.read(Files.newInputStream(templateFile.toPath()), ExcelExportTemplateSetDTO.class, 4, 3);
        //3、将数据列表根据模板转成多个excel
        String path = writeExcel(workOrderAndBomBatchVOs, templateFile);
        //处理生成二维码
        createCode(exportTemplateSetDTOS, path);
        return path;
    }

    /**
     * 根据工单号查询批次信息列表
     *
     * @param workOrderNumber 工单号
     * @return 批次信息列表
     */
    private List<WorkOrderAndBarCodeVO> getWorkOrderAndBarCodeVOS(String workOrderNumber) {
        List<WorkOrderAndBarCodeVO> vos = new ArrayList<>();
        List<BarCodeEntity> barCodeEntities = barCodeService.lambdaQuery()
                .eq(BarCodeEntity::getRelateNumber, workOrderNumber)
                .eq(BarCodeEntity::getRuleType, BarCodeTypeEnum.FINISHED.getCode())
                .list();
        if (CollectionUtils.isEmpty(barCodeEntities)) {
            return vos;
        }
        // 批量查询创建人昵称
        List<String> createByList = barCodeEntities.stream()
                .map(BarCodeEntity::getCreateBy)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
        Map<String, String> nickNameMap = sysUserService.getUserNameNickMap(createByList);

        for (BarCodeEntity barCodeEntity : barCodeEntities) {
            String createByNickName = nickNameMap.get(barCodeEntity.getCreateBy());
            if (StringUtils.isBlank(createByNickName)) {
                createByNickName = barCodeEntity.getCreateBy();
            }
            WorkOrderAndBarCodeVO vo = WorkOrderAndBarCodeVO.builder()
                    .barCode(barCodeEntity.getBarCode())
                    .stateName(BarCodeStateEnum.getNameByCode(barCodeEntity.getState()))
                    .count(barCodeEntity.getCount() != null ? String.valueOf(barCodeEntity.getCount()) : null)
                    .finishCount(barCodeEntity.getFinishCount() != null ? String.valueOf(barCodeEntity.getFinishCount()) : null)
                    .unqualified(barCodeEntity.getUnqualified() != null ? String.valueOf(barCodeEntity.getUnqualified()) : null)
                    .createByNickName(createByNickName)
                    .remarks(barCodeEntity.getRemarks())
                    .build();
            vos.add(vo);
        }
        return vos;
    }

    private List<CraftProcedureEntity> getProcedureCodeById(List<CraftProcedureEntity> craftProcedureEntities) {
        List<CraftProcedureEntity> craftProcedureEntityList = new ArrayList<>();
        craftProcedureEntities.forEach(craftProcedureEntity -> {
            ProcedureEntity one = procedureService.lambdaQuery().eq(ProcedureEntity::getProcedureId, craftProcedureEntity.getProcedureId()).one();
            craftProcedureEntity.setProcedureCode(one.getProcedureCode());
            craftProcedureEntityList.add(craftProcedureEntity);
        });
        return craftProcedureEntityList;
    }

    private void createCode(List<ExcelExportTemplateSetDTO> exportTemplateSetDTOS, String path) throws Exception {
        File[] files = new File(path).listFiles();
        if (files.length > 0) {
            ExcelManageUtils.dealExcel(files, 1, 5, false);
            for (int i = 0; i < Objects.requireNonNull(files).length; i++) {
                //删除其余Excel,否则读取映射后的数据会有问题
                ExcelDeleteRowUtils.deleteExcelFormula(files[i].getPath());
                Workbook workbook = new XSSFWorkbook(files[i].getPath());
                //遍历配置信息
                for (ExcelExportTemplateSetDTO excelExportTemplateSetDTO : exportTemplateSetDTOS) {
                    if ("二维码".equals(excelExportTemplateSetDTO.getCodeType())) {
                        ExcelManageUtils.createCode(workbook, 0, excelExportTemplateSetDTO, BarcodeFormat.QR_CODE);
                    }
                    if ("条形码".equals(excelExportTemplateSetDTO.getCodeType())) {
                        ExcelManageUtils.createCode(workbook, 0, excelExportTemplateSetDTO, BarcodeFormat.CODE_128);
                    }
                }
                workbook.close();
                //删除空白行
                int deleteRowCount = 1;
                if (!CollectionUtils.isEmpty(exportTemplateSetDTOS)) {
                    Integer count = exportTemplateSetDTOS.get(0).getCount();
                    if (count != null && count != 8) {
                        deleteRowCount = count;
                    }
                }
                ExcelDeleteRowUtils.deleteExcelEmptyRows(files[i].getPath(), deleteRowCount);
                //ExcelDeleteRowUtils.deleteExcelEmptyRows(files[i].getPath(), null == exportTemplateSetDTOS.get(0).getCount()|| exportTemplateSetDTOS.get(0).getCount() == 8  ? 1 : exportTemplateSetDTOS.get(0).getCount());
            }
        }
    }

    /**
     * 将文件夹中的pdf文件合并成一个pdf文件
     *
     * @param pdfDirectoryPath
     * @return
     */
    private File mergePdf(String pdfDirectoryPath, String pdfFileName) {
        try {
            String targetPath = PathUtils.getAbsolutePath(this.getClass()) + File.separator + "temp" + File.separator + pdfFileName + Constant.PDF;
            PDFMergerUtility mergePdf = new PDFMergerUtility();
            File[] files = new File(pdfDirectoryPath).listFiles();
            if (files == null) {
                return null;
            }
            // 设置合并生成pdf文件名称
            mergePdf.setDestinationFileName(targetPath);
            for (File file : files) {
                mergePdf.addSource(file);
            }
            mergePdf.mergeDocuments(MemoryUsageSetting.setupTempFileOnly());
            return new File(targetPath);
        } catch (IOException e) {
            log.error("多个pdf合并为一个pdf失败,{}", e.getMessage());
            throw new ResponseException("多个pdf合并为一个pdf失败");
        }
    }


    /**
     * 将数据对象根据模板转换成excel表格并存储到随机名称文件夹
     *
     * @param workOrderAndBomBatchVOs
     * @param templateFile
     * @return
     */
    private String writeExcel(List<WorkOrderAndBomBatchVO> workOrderAndBomBatchVOs, File templateFile) {
        String excelDirectoryPath = PathUtils.getAbsolutePath(this.getClass()) + File.separator + UUID.randomUUID() + File.separator;
        //建立一级文件夹
        boolean mkdirResult = new File(excelDirectoryPath).mkdir();
        if (!mkdirResult) {
            throw new ResponseException(RespCodeEnum.PERMISSION_DENIED);
        }
        try {
            //生成excel文件
            for (WorkOrderAndBomBatchVO workOrderAndBomBatchVO : workOrderAndBomBatchVOs) {
                //创建写入数据的excel文件
                File excelFile = new File(excelDirectoryPath + UUID.randomUUID() + Constant.XLSX);
                boolean targetFile = excelFile.createNewFile();
                if (targetFile) {
                    ExcelWriter excelWriter = EasyExcelFactory.write(excelFile)
                            .withTemplate(templateFile)
                            .excelType(ExcelTypeEnum.XLSX)
                            .build();
                    Workbook workbook = excelWriter.writeContext().writeWorkbookHolder().getWorkbook();
                    String sheetName = workbook.getSheetAt(1).getSheetName();
                    String sheetName1 = workbook.getSheetAt(2).getSheetName();
                    String sheetName2 = workbook.getSheetAt(3).getSheetName();
                    String sheetName3 = workbook.getSheetAt(4).getSheetName();
                    int numberOfSheets = workbook.getNumberOfSheets();
                    //移除剩下的excel
                    int index = 1;
                    while (index < numberOfSheets) {
                        workbook.removeSheetAt(1);
                        index++;
                    }
                    List<WorkOrderAndBomBatchVO> workOrderAndBomBatchVOS = new ArrayList<>();
                    workOrderAndBomBatchVOS.add(workOrderAndBomBatchVO);
                    //写工单信息
                    WriteSheet writeSheet = EasyExcelFactory.writerSheet(sheetName)
                            .head(WorkOrderAndBomBatchVO.class)
                            .build();
                    excelWriter.write(workOrderAndBomBatchVOS, writeSheet);
                    //写工序信息
                    WriteSheet writeSheet1 = EasyExcelFactory.writerSheet(sheetName1)
                            .head(ProcedureImportVO.class)
                            .build();
                    excelWriter.write(workOrderAndBomBatchVO.getProcedureImportVOS(), writeSheet1);
                    //写物料信息
                    WriteSheet writeSheet2 = EasyExcelFactory.writerSheet(sheetName2)
                            .head(BomMaterialVO.class)
                            .build();
                    excelWriter.write(workOrderAndBomBatchVO.getBomMaterialVos(), writeSheet2);
                    // 写批次信息
                    WriteSheet writeSheet3 = EasyExcelFactory.writerSheet(sheetName3)
                            .head(WorkOrderAndBarCodeVO.class)
                            .build();
                    excelWriter.write(workOrderAndBomBatchVO.getWorkOrderAndBarCodeVOS(), writeSheet3);
                    workbook.setSheetName(0, workOrderAndBomBatchVO.getWorkOrderNumber().replaceAll(com.yelink.dfscommon.constant.Constant.EXCEL_SHEET_NAME, com.yelink.dfscommon.constant.Constant.Empty));
                    excelWriter.finish();
                }
            }
        } catch (Exception e) {
            log.error("数据转换成excel错误", e);
        } finally {
            FileUtils.deleteQuietly(templateFile);
        }
        return excelDirectoryPath;
    }


    /**
     * 将多个excel转为pdf
     *
     * @param files
     * @param pdfFileName
     * @return
     */
    private File changeExcelsToPdf(List<File> files, String pdfFileName, String dirPath) {
        try {
            //excel转成单个pdf
            for (File file : files) {
                com.spire.xls.Workbook workbook = new com.spire.xls.Workbook();
                FileInputStream fileInputStream = new FileInputStream(file);
                workbook.loadFromStream(fileInputStream);
                // 设置页面适应工作表内容大小
                workbook.getConverterSetting().setSheetFitToPage(true);
                // 获取第一个sheet列
                Worksheet worksheet = workbook.getWorksheets().get(0);
                // pdf文件名
                String filePath = dirPath + File.separator + UUID.randomUUID() + Constant.PDF;
                worksheet.saveToPdf(filePath);
                //删除excel文件
                workbook.dispose();
                fileInputStream.close();
                FileUtils.deleteQuietly(file);
            }
            // 获取临时文件夹下的多个pdf
            File[] pdfFiles = new File(dirPath).listFiles();
            List<File> pdfFileList = new ArrayList<>(Arrays.asList(pdfFiles));
            // 将多个pdf文件合并成一个pdf文件，并设置pdf文件名称
            String targetPath = PathUtils.getAbsolutePath(this.getClass()) + File.separator + "temp" + File.separator + pdfFileName + Constant.PDF;
            return PdfUtil.mergePdfsToSinglePdf(pdfFileList, targetPath);
        } catch (IOException e) {
            log.error("导出单据pdf失败", e);
            throw new ResponseException(RespCodeEnum.OPERATION_FAIL);
        }
    }


    /**
     * 将vo数据根据模板转成excel文件
     *
     * @param templateFile
     * @param workOrderAndBomBatchVOs
     */
    private List<File> dealVoToExcel(File templateFile, List<WorkOrderAndBomBatchVO> workOrderAndBomBatchVOs) {
        List<File> excelFiles = new ArrayList<>();
        try {
            for (WorkOrderAndBomBatchVO workOrderAndBomBatchVO : workOrderAndBomBatchVOs) {
                //创建写入数据的excel文件
                String excelPath = PathUtils.getAbsolutePath(this.getClass()) + File.separator + "temp" + File.separator + UUID.randomUUID() + Constant.XLSX;
                File excelFile = new File(excelPath);
                if (!excelFile.getParentFile().exists()) {
                    //文件夹不存在 生成
                    excelFile.getParentFile().mkdirs();
                }
                if (!excelFile.exists()) {
                    excelFile.createNewFile();
                }
                // 追加数据,目标文件与原始文件不能是同一个文件；withTemplate():指定模板文件 file():指定目标文件
                ExcelWriter excelWriter = EasyExcelFactory.write(excelFile)
                        .withTemplate(templateFile)
                        .excelType(ExcelTypeEnum.XLSX)
                        .autoCloseStream(true)
                        .build();
                Workbook workbook = excelWriter.writeContext().writeWorkbookHolder().getWorkbook();
                List<Sheet> sheets = getAllSheet(workbook);
                for (Sheet sheet : sheets) {
                    int sheetIndex = workbook.getSheetIndex(sheet);
                    // 不处理第一个sheet
                    if (sheetIndex == 0) {
                        continue;
                    }
                    String sheetName = sheet.getSheetName();
                    // 删除原sheet
                    workbook.removeSheetAt(sheetIndex);
                    // 将vo数据写到sheet列
                    writeToSheetDetail(excelWriter, workOrderAndBomBatchVO, sheetName);
                }
                // 设置强制计算公式
                workbook.setForceFormulaRecalculation(true);
                // 一定要关闭流
                excelWriter.finish();
                excelFiles.add(excelFile);
            }
        } catch (Exception e) {
            log.error("数据根据模板转测excel文件错误", e);
            if (!CollectionUtils.isEmpty(excelFiles)) {
                for (File excelFile : excelFiles) {
                    FileUtils.deleteQuietly(excelFile);
                }
            }
            throw new ResponseException(RespCodeEnum.OPERATION_FAIL);
        }
        return excelFiles;
    }

    /**
     * 获取workbook所有的sheet
     *
     * @param workbook
     * @return
     */
    private List<Sheet> getAllSheet(Workbook workbook) {
        Iterator<Sheet> iterator = workbook.sheetIterator();
        List<Sheet> sheets = new ArrayList<>();
        while (iterator.hasNext()) {
            sheets.add(iterator.next());
        }
        return sheets;
    }

    /**
     * 将vo数据写到sheet列
     * 备注：1.18.3.7分支 - 中山泛华批量导出需求 - 特定需求特殊处理，其他需求不要照抄
     * 备注：
     *
     * @param excelWriter
     * @param vo
     */
    private void writeToSheetDetail(ExcelWriter excelWriter, WorkOrderAndBomBatchVO vo, String sheetName) {
        // 特定需求特殊处理
        // 工单详情
        if ("工单追溯-工单详情".equals(sheetName)) {
            ArrayList<Object> list = new ArrayList<>();
            list.add(vo);
            //写入新的sheet
            WriteSheet writeSheet = EasyExcelFactory.writerSheet(sheetName)
                    .head(WorkOrderAndBomBatchVO.class)
                    .build();
            excelWriter.write(list, writeSheet);
        }
        // bom物料详情
        if ("工单追溯-BOM".equals(sheetName)) {
            List<BomMaterialVO> bomMaterialVos = vo.getBomMaterialVos();
            //写入新的sheet
            WriteSheet writeSheet = EasyExcelFactory.writerSheet(sheetName)
                    .head(BomMaterialVO.class)
                    .build();
            excelWriter.write(bomMaterialVos, writeSheet);
        }
    }

    /**
     * 根据文件地址下载文件
     *
     * @param fileAddress fast-dfs文件地址
     * @return
     */
    private File getTemplateFile(String fileAddress) {
        try {
            String dirPath = PathUtils.getAbsolutePath(this.getClass()) + File.separator + "temp" + File.separator;
            String temFilePath = dirPath + UUID.randomUUID() + Constant.XLSX;
            File file = new File(temFilePath);
            byte[] bytes = null;
            if (StringUtils.isBlank(fileAddress)) {
                bytes = downloadDefaultTemplate();
            } else {
                bytes = fastDfsClientService.getFileStream(fileAddress);
            }
            if (!file.getParentFile().exists()) {
                file.getParentFile().mkdirs();
            }
            Files.write(Paths.get(temFilePath), bytes);
            return new File(temFilePath);
        } catch (Exception e) {
            log.error("模板文件不存在", e);
            throw new ResponseException(RespCodeEnum.TEMPLATE_NOT_EXIST);
        }
    }

    /**
     * 根据生产工单的物料编码，获取所有的bom物料VO列表
     *
     * @param materialCode 物料编码
     * @return
     */
    private List<BomMaterialVO> getBomMaterialVos(String materialCode) {
        List<BomMaterialVO> vos = new ArrayList<>();
        // 根据物料编码，找到生效且创建时间最新的BOM信息
        BomEntity bomEntity = bomService.lambdaQuery()
                .eq(BomEntity::getCode, materialCode)
                .eq(BomEntity::getState, MaterialStateEnum.RELEASE.getCode())
                .orderByDesc(BomEntity::getCreateTime)
                .orderByDesc(BomEntity::getId)
                .last("limit 1")
                .one();
        if (bomEntity == null) {
            return vos;
        }
        List<BomRawMaterialEntity> bomRawMaterialList = bomRawMaterialService.lambdaQuery().eq(BomRawMaterialEntity::getBomId, bomEntity.getId()).list();
        if (CollectionUtils.isEmpty(bomRawMaterialList)) {
            return vos;
        }
        for (int i = 0; i < bomRawMaterialList.size(); i++) {
            BomMaterialVO vo = buildBomMaterialVO(bomEntity, bomRawMaterialList.get(i), i);
            vos.add(vo);
        }
        return vos;
    }

    /**
     * 构建bom物料vo
     *
     * @param bomEntity            bom实体
     * @param bomRawMaterialEntity bom物料关联表实体
     * @param i
     * @return
     */
    private BomMaterialVO buildBomMaterialVO(BomEntity bomEntity, BomRawMaterialEntity bomRawMaterialEntity, int i) {
        MaterialEntity materialEntity = materialService.getSimpleMaterialByCode(bomRawMaterialEntity.getCode());
        BomMaterialVO vo = new BomMaterialVO();
        vo.setBomNum(bomEntity.getBomNum());
        vo.setBomName(bomEntity.getBomName());
        vo.setStateName(BomStateEnum.getNameByCode(bomEntity.getState()));
        vo.setCode(bomRawMaterialEntity.getCode());
        vo.setName(materialEntity.getName());
        vo.setStandard(materialEntity.getStandard());
        vo.setComp(materialEntity.getComp());
        vo.setNum(bomRawMaterialEntity.getNum());
        vo.setNumber(bomRawMaterialEntity.getNumber());
        vo.setRemark(bomRawMaterialEntity.getRemark());
        vo.setSeq(String.valueOf(i + 1));

        // 设置物料扩展字段
        vo.setCustomFieldOne(materialEntity.getCustomFieldOne());
        vo.setCustomFieldTwo(materialEntity.getCustomFieldTwo());
        vo.setCustomFieldThree(materialEntity.getCustomFieldThree());
        vo.setCustomFieldFour(materialEntity.getCustomFieldFour());
        vo.setCustomFieldFive(materialEntity.getCustomFieldFive());
        vo.setCustomFieldSix(materialEntity.getCustomFieldSix());
        vo.setCustomFieldSeven(materialEntity.getCustomFieldSeven());
        vo.setCustomFieldEight(materialEntity.getCustomFieldEight());
        vo.setCustomFieldNine(materialEntity.getCustomFieldNine());
        vo.setCustomFieldTen(materialEntity.getCustomFieldTen());
        vo.setCustomFieldEleven(materialEntity.getCustomFieldEleven());
        return vo;
    }

    /**
     * 将生产工单实体组装成WorkOrderAndBomBatchVO
     *
     * @param en 生产工单实体
     * @return vo
     */
    private WorkOrderAndBomBatchVO buildWorkOrderAndBomBatchVO(WorkOrderEntity en) {
        MaterialEntity materialEntity = materialService.getSimpleMaterialByCode(en.getMaterialCode());
        WorkOrderAndBomBatchVO vo = new WorkOrderAndBomBatchVO();
        vo.setWorkOrderName(en.getWorkOrderName());
        vo.setWorkOrderNumber(en.getWorkOrderNumber());
        vo.setMaterialName(materialEntity.getName());
        vo.setMaterialCode(en.getMaterialCode());
        vo.setPlanQuantity(en.getPlanQuantity());
        vo.setUnit(materialEntity.getUnit());
        vo.setMaterialStandard(materialEntity.getStandard());
        vo.setOrderNumber(en.getProductOrderNumber());
        vo.setSaleOrderNumber(en.getSaleOrderNumber());
        vo.setMagNickname(en.getMagNickname());
        vo.setMagPhone(en.getMagPhone());
        vo.setOrderTypeName(en.getOrderTypeName());
        vo.setBusinessTypeName(en.getBusinessTypeName());
//        vo.setOrderTypeName(WorkOrderTypeEnum.getNameByCode(en.getOrderType()));
        vo.setCreateDate(en.getCreateDate());
        vo.setStartDate(en.getStartDate());
        vo.setEndDate(en.getEndDate());
        vo.setLineName(en.getLineName());
        vo.setStateName(WorkOrderStateEnum.getNameByCode(en.getState()));
        vo.setPriority(en.getPriority());
        vo.setFinishCount(en.getFinishCount());
        vo.setUnqualified(en.getUnqualified());
        vo.setActualStartDate(en.getActualStartDate());
        vo.setActualEndDate(en.getActualEndDate());
        vo.setRemark(en.getRemark());
        vo.setCustomerMaterialCode(en.getCustomerMaterialCode());
        vo.setCustomerMaterialName(en.getCustomerMaterialName());
        vo.setCustomerSpecification(en.getCustomerSpecification());
        vo.setCurrentInventory(en.getCurrentInventory());
        vo.setMagNickname(en.getMagNickname());
        vo.setBusinessUnitCode(en.getBusinessUnitCode());
        vo.setBusinessUnitName(en.getBusinessUnitName());
        return vo;
    }

    @Override
    public void uploadTemplate(String username, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ResponseException(RespCodeEnum.IMPORT_FILE_IS_NULL);
        }
        //文件后缀判断
        String originalFilename = file.getOriginalFilename();
        if (StringUtils.isEmpty(originalFilename) ) {
            throw new ResponseException(RespCodeEnum.TEMPLATE_IS_ERROR_FORMAT);
        }
        // 文件名+后缀
        String fileName = FilenameUtils.getName(originalFilename);
        // 保存文件到fast-dfs
        try {
            UploadEntity uploadEntity = fastDfsClientService.uploadFile(file, username);
            // 添加记录到表。如果名字相同，则更新
            ModelUploadFileEntity entity = modelUploadFileService.lambdaQuery().eq(ModelUploadFileEntity::getFileName, fileName).one();
            if (null == entity) {
                ModelUploadFileEntity en = new ModelUploadFileEntity();
                en.setModelType(ModelUploadFileEnum.WORK_ORDER.getCode());
                en.setFileName(fileName);
                en.setFileAddress(uploadEntity.getUrl());
                en.setUploadTime(new Date());
                en.setUploadPerson(username);
                modelUploadFileService.save(en);
            } else {
                entity.setFileAddress(uploadEntity.getUrl());
                entity.setUploadTime(new Date());
                entity.setUploadPerson(username);
                modelUploadFileService.updateById(entity);
            }
        } catch (Exception e) {
            log.error("上传文件错误", e);
            throw new ResponseException(RespCodeEnum.FILE_UPLOAD_EXCEPTION);
        }
    }


    @Override
    public byte[] downloadDefaultTemplate() {
        String fileName = ReportFormConstant.DEFAULT_WORK_ORDER_BOM_TEMPLATE + Constant.XLSX;
        // 下载默认模板
        ResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        Resource resource = resolver.getResource("classpath:template" + File.separator + fileName);
        if (resource.exists()) {
            InputStream bis = null;
            try {
                bis = new BufferedInputStream(resource.getInputStream());
                byte[] buffer = new byte[bis.available()];
                bis.read(buffer);
                return buffer;
            } catch (IOException ex) {
                log.error("文件获取失败", ex);
                throw new ResponseException(RespCodeEnum.FILE_DOWNLOAD_FAILED);
            } finally {
                IOUtils.closeQuietly(bis);
            }
        }
        throw new ResponseException(RespCodeEnum.TEMPLATE_NOT_EXIST);
    }

    @Override
    public void removeTemplateById(Integer id) {
        ModelUploadFileEntity byId = modelUploadFileService.getById(id);
        if (Objects.isNull(byId)) {
            throw new ResponseException(RespCodeEnum.TEMPLATE_NOT_EXIST);
        }
        fastDfsClientService.deleteFile(byId.getFileAddress());
        modelUploadFileService.removeById(id);
    }


}


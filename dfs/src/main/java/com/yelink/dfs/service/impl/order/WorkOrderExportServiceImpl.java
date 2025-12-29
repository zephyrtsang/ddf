package com.yelink.dfs.service.impl.order;

import com.alibaba.excel.EasyExcelFactory;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.excel.write.metadata.fill.FillWrapper;
import com.alibaba.fastjson.JSON;
import com.aspose.cells.Cell;
import com.aspose.cells.Cells;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.maintain.MaintainTypeDictEnum;
import com.yelink.dfs.constant.order.WorkOrderExportStateEnum;
import com.yelink.dfs.constant.product.CraftStateEnum;
import com.yelink.dfs.entity.code.ProductFlowCodeEntity;
import com.yelink.dfs.entity.code.ProductFlowCodeRecordEntity;
import com.yelink.dfs.entity.defect.MaintainFaultTypeDefineEntity;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.feed.FeedRecordEntity;
import com.yelink.dfs.entity.maintain.MaintainRecordEntity;
import com.yelink.dfs.entity.model.CompanyEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.vo.CodeTargetRecordExportVO;
import com.yelink.dfs.entity.order.vo.CraftProcedureExportVO;
import com.yelink.dfs.entity.order.vo.MaintainRecordExportVO;
import com.yelink.dfs.entity.order.vo.ProductFlowCodeExportVO;
import com.yelink.dfs.entity.order.vo.WorkOrderFeedRecordExportVO;
import com.yelink.dfs.entity.order.vo.WorkOrderFlowCardVO;
import com.yelink.dfs.entity.product.CraftEntity;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.mapper.code.ProductFlowCodeRecordMapper;
import com.yelink.dfs.service.code.CodeRelevanceService;
import com.yelink.dfs.service.code.CodeTargetRecordService;
import com.yelink.dfs.service.code.ProductFlowCodeRecordService;
import com.yelink.dfs.service.code.ProductFlowCodeService;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.common.config.BusinessConfigValueService;
import com.yelink.dfs.service.defect.MaintainFaultTypeDefineService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.feed.FeedRecordService;
import com.yelink.dfs.service.maintain.MaintainRecordService;
import com.yelink.dfs.service.model.CompanyService;
import com.yelink.dfs.service.order.WorkOrderExportService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.CraftProcedureService;
import com.yelink.dfs.service.product.CraftService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.product.ProcedureInspectionConfigService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfs.utils.BeanListUtils;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.code.FeedStateEnum;
import com.yelink.dfscommon.constant.dfs.code.ProductFlowCodeTypeEnum;
import com.yelink.dfscommon.constant.dfs.config.ConfigConstant;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import com.yelink.dfscommon.entity.dfs.productFlowCode.CodeRelevanceEntity;
import com.yelink.dfscommon.entity.dfs.productFlowCode.CodeTargetRecordEntity;
import com.yelink.dfscommon.entity.dfs.productFlowCode.ProcedureInspectionConfigEntity;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.ExcelDeleteRowUtils;
import com.yelink.dfscommon.utils.ExcelManageUtils;
import com.yelink.dfscommon.utils.PathUtils;
import com.yelink.dfscommon.utils.PdfUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.pdfbox.io.MemoryUsageSetting;
import org.apache.pdfbox.multipdf.PDFMergerUtility;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 *
 * @author shenzm
 * @date 2022-10-21
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WorkOrderExportServiceImpl implements WorkOrderExportService {

    @Autowired
    private CraftService craftService;
    @Autowired
    private CraftProcedureService craftProcedureService;
    @Autowired
    private SysUserService sysUserService;
    @Autowired
    private ProductFlowCodeRecordService productFlowCodeRecordService;
    @Autowired
    private ProductFlowCodeService productFlowCodeService;
    @Autowired
    private CodeTargetRecordService codeTargetRecordService;
    @Autowired
    private ProcedureInspectionConfigService procedureInspectionConfigService;
    @Autowired
    private MaintainRecordService maintainRecordService;
    @Autowired
    private FeedRecordService feedRecordService;
    @Autowired
    private CodeRelevanceService codeRelevanceService;
    @Autowired
    private MaintainFaultTypeDefineService maintainFaultTypeDefineService;
    @Autowired
    private DictService dictService;
    @Autowired
    private ProductFlowCodeRecordMapper productFlowCodeRecordMapper;
    @Autowired
    private BusinessConfigValueService businessConfigValueService;
    @Autowired
    private CompanyService companyService;
    @Autowired
    private DeviceService deviceService;
    @Autowired
    private WorkOrderService workOrderService;
    @Autowired
    protected MaterialService materialService;

    @Override
    public File exportFlowCart(WorkOrderFlowCardVO flowCardVO) {
        String excelDirectoryPath = null;
        String pdfDirectoryPath = null;
        try {
            //1、模板文件地址
            //String fileUrl = ResourceUtils.getFile(WorkOrderExportStateEnum.FILE_URL.getName()).getPath();
            ResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
            //File fileUrl = resolver.getResource(WorkOrderExportStateEnum.FILE_URL.getName()).getFile();
            Resource resource = null;
            if (WorkOrderExportStateEnum.EXPORT_FLAG.getCode().equals(flowCardVO.getFileAddress())) {
                resource = resolver.getResource(WorkOrderExportStateEnum.FILE_URLS.getName());
            }else {
                resource =  resolver.getResource(WorkOrderExportStateEnum.FILE_URL.getName());
            }
            if (!resource.exists()) {
                throw new ResponseException(RespCodeEnum.TEMPLATE_NOT_EXIST);
            }
            //2、将数据列表根据模板转成多个excel返回EXCEL存放文件夹
            excelDirectoryPath = writeExcel(flowCardVO,resource);
            //3、excel文件转成pdf文件
            pdfDirectoryPath = PathUtils.getAbsolutePath(this.getClass()) + File.separator + UUID.randomUUID() + File.separator;
            boolean mkdirs = new File(pdfDirectoryPath).mkdirs();
            if(mkdirs){
                File[] files = new File(excelDirectoryPath).listFiles();
                for (int i = 0; i < Objects.requireNonNull(files).length; i++) {
                    PdfUtil.excelToPdf(files[i],pdfDirectoryPath);
                }
                //4、多个pdf文件合成一个pdf文件
                return mergePdf(pdfDirectoryPath,flowCardVO.getFileName());
            }
        }  finally {
            //5、打扫战场
            //删除模板文件
            if(excelDirectoryPath != null){
                FileUtils.deleteQuietly(new File(excelDirectoryPath));
            }
            if(pdfDirectoryPath != null){
                FileUtils.deleteQuietly(new File(pdfDirectoryPath));
            }
        }
        return null;
    }

    /**
     * 将数据对象根据模板转换成excel表格并存储到随机名称文件夹
     * @return
     */
    private String writeExcel(WorkOrderFlowCardVO flowCardVO ,Resource fileUrl) {
        String excelDirectoryPath = PathUtils.getAbsolutePath(this.getClass()) + File.separator + UUID.randomUUID() + File.separator;
        //建立一级文件夹
        boolean mkdirResult = new File(excelDirectoryPath).mkdir();
        if(!mkdirResult){
            throw new ResponseException(RespCodeEnum.PERMISSION_DENIED);
        }
        try {
            //生成excel文件
            for (String flowCode : flowCardVO.getFlowCardCodes()) {
                //创建写入数据的excel文件
                File excelFile = new File(excelDirectoryPath + UUID.randomUUID() + Constant.XLSX);
                boolean targetFile = excelFile.createNewFile();
                if(targetFile){
                    //获取追溯报告表
                    ProductFlowCodeExportVO productFlowCodeExportVO = this.getProductFlowExport(flowCode);
                    //获取上料信息
                    List<WorkOrderFeedRecordExportVO> workOrderFeedRecordExportVO = this.getWorkOrderFeedRecordExportVO(flowCode);
                    // 物料名称为空时，取扫描码根据“/”分隔后的第一个字符串为分隔后的物料编码
                    workOrderFeedRecordExportVO.stream().filter(o -> StringUtils.isBlank(o.getMaterialName()))
                            .forEach(o -> o.setSplitMaterialCode((o.getMaterialCode().split("/"))[0]));
                    List<String> materialCodes = workOrderFeedRecordExportVO.stream().map(WorkOrderFeedRecordExportVO::getSplitMaterialCode)
                            .filter(StringUtils::isNotBlank).distinct().collect(Collectors.toList());
                    Map<String, String> materialNameMap = materialService.getMaterialCodeNameMap(materialCodes);
                    for (WorkOrderFeedRecordExportVO exportVO : workOrderFeedRecordExportVO) {
                        if (StringUtils.isBlank(exportVO.getMaterialName())) {
                            exportVO.setMaterialName(materialNameMap.get(exportVO.getSplitMaterialCode()));
                        }
                    }
                    //获取工序信息
                    List<CraftProcedureExportVO> craftProcedureExportVO = this.getCraftProcedureExportVO(flowCode, productFlowCodeExportVO.getMaterialCode());
                    //获取检查项信息
                    List<CodeTargetRecordExportVO> codeTargetRecordExportVO = this.getCodeTargetRecordExportVO(flowCode,productFlowCodeExportVO.getMaterialCode());
                    //获取维修信息
                    List<MaintainRecordExportVO> maintainRecordExportVO = this.getMaintainRecordExportVO(flowCode,productFlowCodeExportVO.getMaterialCode());
                    if (WorkOrderExportStateEnum.EXPORT_FLAG.getCode().equals(flowCardVO.getFileAddress())) {
                        maintainRecordExportVO = null;
                    }
                    if (CollectionUtils.isNotEmpty(maintainRecordExportVO)) {
                        productFlowCodeExportVO.setMaintainResult("合格");
                        productFlowCodeExportVO.setCheckResult(maintainRecordExportVO.stream().map(MaintainRecordExportVO::getMaintainName).collect(Collectors.joining(Constants.CN_DUN_HAO)));
                    } else {
                        productFlowCodeExportVO.setCheckResult("合格");
                    }
                    // 创建一个工作簿对象
                    ExcelWriter workBook = EasyExcelFactory.write(excelFile).withTemplate(fileUrl.getInputStream()).build();
                    // 创建工作表对象
                    WriteSheet sheet = EasyExcelFactory.writerSheet("sheet1").build();
                    WriteSheet sheet2 = EasyExcelFactory.writerSheet("sheet2").build();
                    workBook.fill(productFlowCodeExportVO,sheet)
                            .fill(new FillWrapper("workOrderFeedRecordExportVOS",workOrderFeedRecordExportVO),sheet)
                            .fill(new FillWrapper("craftProcedureExportVOS",craftProcedureExportVO),sheet)
                            .fill(new FillWrapper("maintainRecordExportVOS",maintainRecordExportVO),sheet);
                    workBook.fill(productFlowCodeExportVO,sheet2)
                            .fill(new FillWrapper("codeTargetRecordExportVOS",codeTargetRecordExportVO),sheet2)
                            .fill(new FillWrapper("maintainRecordExportVOS",maintainRecordExportVO),sheet2);
                    // 关闭流 ！！！
                    workBook.finish();
                    //删除空行excel
                    ExcelDeleteRowUtils.deleteExcelEmptyRows(excelFile);
                    //调整工序信息行高
                    //changeHigh(excelFile.getPath(),workOrderFeedRecordExportVO.size(),craftProcedureExportVO.size());
                    //删除指定sheet页第三页为设置行高时生成的
                    //ExcelDeleteRowUtils.deleteSheet(excelFile.getPath(),2);
                    ExcelManageUtils.changeExcelHeight(excelFile.getPath());
                }
            }
        }catch (Exception e){
            log.error("数据转换成excel错误",e);
            //当出现异常时删除临时文件
            FileUtils.deleteQuietly(new File(excelDirectoryPath));
            if (e.getMessage() == null) {
                throw new ResponseException("数据转换Excel失败");
            }else {
                throw new ResponseException(e.getMessage());
            }
        }
        return excelDirectoryPath;
    }

    /**
     *
     * @param targetFileName
     * @param size
     * @param num
     */
    private void changeHigh(String targetFileName, int size, int num) {
        try {
            com.aspose.cells.Workbook wb = new com.aspose.cells.Workbook(targetFileName);
            Cells cells = wb.getWorksheets().get(0).getCells();
            setCellHeight(cells,size,num);
            wb.save(targetFileName);
            wb.dispose();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    /**
     * 调整流程卡工序对应行高
     * @param cells  源文件
     * @param size     物料数量
     * @param count     工序数量
     */
    private void setCellHeight(Cells cells, int size, int count) {
        int c = 7 + size;
        for (int i = c; i < c + count; i++) {
            Cell cell = cells.get(i, 6);
            Cell cell1 = cells.get(i, 2);
            String value = (String) cell.getValue();
            String value1 = (String) cell1.getValue();
            double ceil = Math.ceil(value.length() / 18.0);
            double ceil1 = Math.ceil(value1.length() / 5.0);
            double max = Math.max(ceil, ceil1);
            cells.setRowHeight(i, max * 13);
        }


    }

    /**
     * 将文件夹中的pdf文件合并成一个pdf文件
     * @param pdfDirectoryPath
     * @return
     */
    private File mergePdf(String pdfDirectoryPath,String pdfFileName) {
        try {
            String excelDirectoryPath = PathUtils.getAbsolutePath(this.getClass()) + File.separator + "card" + File.separator;
            //建立一级文件夹
            if (!new File(excelDirectoryPath).exists()){
                boolean mkdirResult = new File(excelDirectoryPath).mkdir();
                if(!mkdirResult){
                    throw new ResponseException(RespCodeEnum.PERMISSION_DENIED);
                }
            }
            String targetPath = excelDirectoryPath + File.separator + pdfFileName+ Constant.PDF;
            PDFMergerUtility mergePdf = new PDFMergerUtility();
            File[] files = new File(pdfDirectoryPath).listFiles();
            if(files == null ){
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
            log.error("多个pdf合并为一个pdf失败", e);

            throw new ResponseException("多个pdf合并为一个pdf失败");
        }
    }


    /**
     * 获取工序信息
     *
     * @param productFlowCode 成品码或流水码
     * @return
     */
    private  List<CraftProcedureExportVO> getCraftProcedureExportVO(String productFlowCode,String code){
        String flowCard = this.getFlowCard(productFlowCode);
        LambdaQueryWrapper<CraftEntity> wrapperCraft = new LambdaQueryWrapper<>();
        wrapperCraft.eq(CraftEntity::getMaterialCode, code).eq(CraftEntity::getIsTemplate, Constants.FALSE);
        wrapperCraft.eq(CraftEntity::getState, CraftStateEnum.RELEASED.getCode());
        wrapperCraft.orderByDesc(CraftEntity::getUpdateTime)
                .orderByDesc(CraftEntity::getCraftId).last("limit 1");
        CraftEntity craftEntity = craftService.getOne(wrapperCraft);
        List<CraftProcedureEntity> craftRoutes = craftProcedureService.getProcedureList(craftEntity.getCraftId());
        List<CraftProcedureExportVO> craftProcedureExportVOS = BeanListUtils.copyListProperties(craftRoutes, CraftProcedureExportVO::new);//工艺路线表
        // 获取忽略工序配置
        String value = businessConfigValueService.getValue(ConfigConstant.IGNORE_PROCEDURE);
        List<Integer> ignoreProcedureIds = JSON.parseArray(value, Integer.class);
        if (CollectionUtils.isNotEmpty(ignoreProcedureIds)) {
            // 去除忽略的工序
            craftProcedureExportVOS = craftProcedureExportVOS.stream().filter(o -> !ignoreProcedureIds.contains(o.getProcedureId())).collect(Collectors.toList());
        }
        for (int c = 0; c < craftProcedureExportVOS.size(); c++) {
            //获取该工序操作人信息
            LambdaQueryWrapper<ProductFlowCodeRecordEntity> queryWrapper = new LambdaQueryWrapper<>();
            //当工序为包装工序时取成品码
            CraftProcedureExportVO craftProcedureExportVO = craftProcedureExportVOS.get(c);
            String procedureName = craftProcedureExportVO.getProcedureName();
            if (WorkOrderExportStateEnum.PACKING.getName().equals(procedureName)) {
                LambdaQueryWrapper<CodeRelevanceEntity> codeQuery = new LambdaQueryWrapper<>();
                codeQuery.eq(CodeRelevanceEntity::getRelevanceCode, flowCard).last("limit 1");
                CodeRelevanceEntity one = codeRelevanceService.getOne(codeQuery);
                if (one == null) {
                    throw new ResponseException(RespCodeEnum.NOT_FOUND_FLOW_CARD);
                }
                flowCard = one.getCode();
            }
            queryWrapper.eq(ProductFlowCodeRecordEntity::getProductFlowCode, flowCard)
                    .eq(ProductFlowCodeRecordEntity::getProdureId, craftProcedureExportVO.getId())
                    .orderByDesc(ProductFlowCodeRecordEntity::getId)
                    .last("limit 1");
            ProductFlowCodeRecordEntity productFlowCodeRecordEntity = productFlowCodeRecordService.getOne(queryWrapper);
            ////获取工单生产过程中检查项信息（工艺工序检验配置）
            if (productFlowCodeRecordEntity != null) {
                craftProcedureExportVO.setOperator(sysUserService.getNicknameByUsername(productFlowCodeRecordEntity.getReportBy()));
                craftProcedureExportVO.setCreateTime(DateUtil.dateTimeStr(productFlowCodeRecordEntity.getReportTime()));
                // 包装工序备注特殊处理
                if (WorkOrderExportStateEnum.PACKING.getName().equals(procedureName)) {
                    this.processPacking(productFlowCodeRecordEntity.getRelationNumber(), craftProcedureExportVO);
                }
            }
            craftProcedureExportVO.setNum(String.valueOf(c+1));
        }
        return craftProcedureExportVOS;
    }

    /**
     * 包装工序备注特殊处理
     */
    public void processPacking(String workOrderNumber, CraftProcedureExportVO craftProcedureExportVO) {
        String remark = craftProcedureExportVO.getRemark();
        if (StringUtils.isBlank(remark)) {
            return;
        }
        WorkOrderEntity workOrderEntity = workOrderService.getSimpleWorkOrderByNumber(workOrderNumber);
        if (workOrderEntity == null) {
            return;
        }
        String workOrderExtendFieldOne = workOrderEntity.getWorkOrderExtendFieldOne();
        if (workOrderExtendFieldOne != null) {
            remark = remark.replace("{workOrderExtendFieldOne}", workOrderExtendFieldOne);
        }
        String workOrderExtendFieldTwo = workOrderEntity.getWorkOrderExtendFieldTwo();
        if (workOrderExtendFieldTwo != null) {
            remark = remark.replace("{workOrderExtendFieldTwo}", workOrderExtendFieldTwo);
        }
        craftProcedureExportVO.setRemark(remark);
    }

    /**
     * 获取追溯报告表信息
     * @param num  成品码或流水码
     * @return
     */
    private ProductFlowCodeExportVO getProductFlowExport(String num) {
        String flowCard = this.getFlowCard(num);
        //获取成品码对应产品型号及产品编码(追溯报告表)
        LambdaQueryWrapper<ProductFlowCodeEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.in(ProductFlowCodeEntity::getProductFlowCode, flowCard);
        ProductFlowCodeEntity one = productFlowCodeService.getOne(lambdaQueryWrapper);
        if (one == null) {
            throw new ResponseException(RespCodeEnum.NOT_FOUND_FLOW_CARD);
        }
        //将查询的数据赋值给追溯报告表用于写入sheet
        ProductFlowCodeExportVO productFlowCodeExportVO = new ProductFlowCodeExportVO();
        BeanUtils.copyProperties(one, productFlowCodeExportVO);//追溯报告表
        ProductFlowCodeRecordEntity recordEntity = this.getCheckRecord(flowCard, productFlowCodeExportVO.getMaterialCode());
        if (recordEntity != null) {
            String nickname = sysUserService.getNicknameByUsername(recordEntity.getReportBy());
            if (StringUtils.isNotBlank(nickname)) {
                productFlowCodeExportVO.setCheckBy(nickname);
                productFlowCodeExportVO.setCheckByAndDate(nickname + Constants.DIAGONAL_LINE + DateUtil.dateStr(recordEntity.getReportTime()));
            }
            if (StringUtils.isNotBlank(recordEntity.getDeviceId())) {
                List<String> deviceIds = Arrays.stream(recordEntity.getDeviceId().split(Constants.SEP)).collect(Collectors.toList());
                for (int i = 0; i < deviceIds.size(); i++) {
                    DeviceEntity deviceEntity = deviceService.getById(deviceIds.get(i));
                    if (deviceEntity != null) {
                        if (i == 0) {
                            productFlowCodeExportVO.setCheckDeviceCode(deviceEntity.getDeviceCode());
                        } else if (i == 1) {
                            productFlowCodeExportVO.setPressureDeviceCode(deviceEntity.getDeviceCode());
                        }
                    }
                }
            }
        }
        LambdaQueryWrapper<CodeRelevanceEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CodeRelevanceEntity::getRelevanceCode, flowCard).last("limit 1");
        CodeRelevanceEntity codeRelevanceEntity = codeRelevanceService.getOne(wrapper);
        if (codeRelevanceEntity != null) {
            flowCard = codeRelevanceEntity.getCode();
        }
        productFlowCodeExportVO.setProductFlowCode(flowCard);
        // 查询公司名称
        CompanyEntity companyEntity = companyService.detail();
        if (companyEntity != null) {
            productFlowCodeExportVO.setCname(companyEntity.getCname());
        }
        return productFlowCodeExportVO;
    }

    /**
     * 获取检查项信息
     * @param num  成品码或流水码
     * @return
     */
    private List<CodeTargetRecordExportVO> getCodeTargetRecordExportVO(String num,String code) {
        String flowCard = this.getFlowCard(num);
        //获得最新成品检验工序对应的扫码记录ID
        Integer integer = productFlowCodeRecordMapper.getCheckProduceId(flowCard, code, WorkOrderExportStateEnum.INSPECTION.getName());
        LambdaQueryWrapper<CodeTargetRecordEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CodeTargetRecordEntity::getCodeRecordId, integer);
        List<CodeTargetRecordEntity> targetRecordEntities = codeTargetRecordService.list(queryWrapper);
        List<CodeTargetRecordExportVO> codeTargetRecordExportVOS;
        if (!CollectionUtils.isEmpty(targetRecordEntities)) {
            for (CodeTargetRecordEntity codeTargetRecordEntity : targetRecordEntities) {
                ProcedureInspectionConfigEntity procedureInspectionConfigEntity = procedureInspectionConfigService.getProcedureInspectionConfigDetail(codeTargetRecordEntity.getProcedureInspectionConfigId());
                if (procedureInspectionConfigEntity == null) {
                    continue;
                }
                codeTargetRecordEntity.setInspectionInstrument(procedureInspectionConfigEntity.getInspectionInstrument());
                codeTargetRecordEntity.setStandardValue(procedureInspectionConfigEntity.getStandardValue());
                codeTargetRecordEntity.setComparator(procedureInspectionConfigEntity.getComparator());
                codeTargetRecordEntity.setDownLimit(procedureInspectionConfigEntity.getDownLimit());
                codeTargetRecordEntity.setUpperLimit(procedureInspectionConfigEntity.getUpperLimit());
                codeTargetRecordEntity.setReportBy(sysUserService.getNicknameByUsername(codeTargetRecordEntity.getReportBy()));
                codeTargetRecordEntity.setInspectionStandard(procedureInspectionConfigEntity.getInspectionStandard());
            }
        }
        codeTargetRecordExportVOS = BeanListUtils.copyListProperties(targetRecordEntities, CodeTargetRecordExportVO::new);//工艺工序检验配置
        return codeTargetRecordExportVOS;
    }

    /**
     * 获取工单上料信息表
     * @param num  成品码或流水码
     * @return
     */
    private List<WorkOrderFeedRecordExportVO> getWorkOrderFeedRecordExportVO(String num) {
        String flowCard = this.getFlowCard(num);
        List<Integer> integers = this.getFlowCardId(flowCard);
        QueryWrapper<FeedRecordEntity> feedRecordEntityLambdaQueryWrapper = new QueryWrapper<>();
        feedRecordEntityLambdaQueryWrapper.select("distinct material_Code,material_Name,code_Record_Id");
        feedRecordEntityLambdaQueryWrapper.in("code_Record_Id", integers);
        feedRecordEntityLambdaQueryWrapper.lambda().eq(FeedRecordEntity::getState, FeedStateEnum.RELEASED.getCode());
        List<FeedRecordEntity> feedRecordEntities = feedRecordService.list(feedRecordEntityLambdaQueryWrapper);
        List<WorkOrderFeedRecordExportVO> workOrderFeedRecordExportVOS = BeanListUtils.copyListProperties(feedRecordEntities, WorkOrderFeedRecordExportVO::new);//工单上料信息表
        return workOrderFeedRecordExportVOS;
    }

    /**
     * 获取维修信息
     * @param num  成品码或流水码
     * @return
     */
    private List<MaintainRecordExportVO> getMaintainRecordExportVO(String num,String code) {
        String flowCard = this.getFlowCard(num);
        //获取质检返工表（质检返工表）
        LambdaQueryWrapper<MaintainRecordEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(MaintainRecordEntity::getBarCode, flowCard);
        List<MaintainRecordEntity> maintainRecordEntities = maintainRecordService.list(queryWrapper);
        List<MaintainRecordExportVO> maintainRecordExportVOS = BeanListUtils.copyListProperties(maintainRecordEntities, MaintainRecordExportVO::new);//质检返工表
        String checkName = getCheckName( flowCard,  code);
        maintainRecordExportVOS.forEach(maintainRecordExportVO -> {
            maintainRecordExportVO.setCheckBy(checkName);
            maintainRecordExportVO.setCreateBy(sysUserService.getNicknameByUsername(maintainRecordExportVO.getCreateBy()));
            maintainRecordExportVO.setResult(WorkOrderExportStateEnum.CHECK_RESULT.getName());
            String faultType = maintainRecordExportVO.getFaultType();
            String[] split = faultType.split(",");
            ArrayList<String> arrayList = new ArrayList<>();
            for (String s : split) {
                LambdaQueryWrapper<MaintainFaultTypeDefineEntity> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(MaintainFaultTypeDefineEntity::getMaintainFaultCode, s);
                MaintainFaultTypeDefineEntity one = maintainFaultTypeDefineService.getOne(wrapper);
                if (one != null) {
                    arrayList.add(one.getMaintainFaultName());
                }
            }
            String join = String.join(",", arrayList);
            maintainRecordExportVO.setFaultType(join);
            String maintainType = maintainRecordExportVO.getMaintainType();
            String[] split1 = maintainType.split(",");
            ArrayList<String> list = new ArrayList<>();
            for (String s : split1) {
                LambdaQueryWrapper<DictEntity> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(DictEntity::getCode, s);
                wrapper.eq(DictEntity::getType, MaintainTypeDictEnum.MAINTAIN_TYPE.getCode());
                DictEntity one = dictService.getOne(wrapper);
                if (one != null) {
                    list.add(one.getName());
                }
            }
            String join1 = String.join(",", list);
            maintainRecordExportVO.setMaintainType(join1);
        });
        return  maintainRecordExportVOS;
    }

    /**
     * 获取成品检验工序操作人
     * @param productFlowCode
     * @param code
     * @return
     */
    private String getCheckName(String productFlowCode, String code) {
        ProductFlowCodeRecordEntity recordEntity = this.getCheckRecord(productFlowCode, code);
        if (recordEntity != null) {
            return sysUserService.getNicknameByUsername(recordEntity.getReportBy());
        }
        return null;
    }

    /**
     * 获取成品检验工序记录
     * @param productFlowCode
     * @param code
     * @return
     */
    private ProductFlowCodeRecordEntity getCheckRecord(String productFlowCode, String code) {
        LambdaQueryWrapper<CraftEntity> wrapperCraft = new LambdaQueryWrapper<>();
        wrapperCraft.eq(CraftEntity::getMaterialCode, code).eq(CraftEntity::getIsTemplate, Constants.FALSE);
        wrapperCraft.eq(CraftEntity::getState, CraftStateEnum.RELEASED.getCode());
        wrapperCraft.orderByDesc(CraftEntity::getUpdateTime)
                .orderByDesc(CraftEntity::getCraftId).last("limit 1");
        CraftEntity craftEntity = craftService.getOne(wrapperCraft);
        LambdaQueryWrapper<CraftProcedureEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CraftProcedureEntity::getCraftId, craftEntity.getCraftId());
        wrapper.eq(CraftProcedureEntity::getProcedureName, WorkOrderExportStateEnum.INSPECTION.getName());
        CraftProcedureEntity one = craftProcedureService.getOne(wrapper);
        if (one == null) {
            return null;
        }
        LambdaQueryWrapper<ProductFlowCodeRecordEntity> wrapper1 = new LambdaQueryWrapper<>();
        wrapper1.eq(ProductFlowCodeRecordEntity::getProductFlowCode, productFlowCode);
        wrapper1.eq(ProductFlowCodeRecordEntity::getProdureId, one.getId())
                .orderByDesc(ProductFlowCodeRecordEntity::getStartTime)
                .orderByDesc(ProductFlowCodeRecordEntity::getId).last("limit 1");
        ProductFlowCodeRecordEntity recordEntity = productFlowCodeRecordService.getOne(wrapper1);
        return recordEntity;
    }

    /**
     * 通过流水码获取所有的扫码记录ID
     * @param num  成品码或流水码
     * @return
     */
    private List<Integer> getFlowCardId(String num) {
        String flowCard = this.getFlowCard(num);
        LambdaQueryWrapper<ProductFlowCodeRecordEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductFlowCodeRecordEntity::getProductFlowCode, flowCard).orderByDesc(ProductFlowCodeRecordEntity::getStartTime);
        List<ProductFlowCodeRecordEntity> productFlowCodeRecordEntities = productFlowCodeRecordService.list(wrapper);
        List<Integer> integers = new ArrayList<>();
        productFlowCodeRecordEntities.forEach(productFlowCodeRecordEntity -> {
            integers.add(productFlowCodeRecordEntity.getId());
        });
        return  integers;
    }

    /**
     * 将成品码变成流水码输出
     * @param num  成品码或流水码
     * @return  流水码
     */
    private String getFlowCard(String num) {
        String productFlowCode = num;
        //获取成品码对应产品型号及产品编码(追溯报告表)
        LambdaQueryWrapper<ProductFlowCodeEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.in(ProductFlowCodeEntity::getProductFlowCode, num);
        ProductFlowCodeEntity one = productFlowCodeService.getOne(lambdaQueryWrapper);
        if (one == null) {
            throw new ResponseException(RespCodeEnum.NOT_FOUND_FLOW_CARD);
        }
        if (one.getType() == ProductFlowCodeTypeEnum.FINISHED_PRODUCT_CODE.getCode()) {
            LambdaQueryWrapper<CodeRelevanceEntity> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(CodeRelevanceEntity::getCode, num).last("limit 1");
            CodeRelevanceEntity codeRelevanceEntity = codeRelevanceService.getOne(wrapper);
            productFlowCode = codeRelevanceEntity.getRelevanceCode();
        }
        return productFlowCode;
    }

}

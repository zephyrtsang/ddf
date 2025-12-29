package com.yelink.dfs.service.impl.export.handler;

import com.asyncexcel.core.DataParam;
import com.asyncexcel.core.ExcelContext;
import com.asyncexcel.core.ExportPage;
import com.asyncexcel.core.annotation.ExcelHandle;
import com.asyncexcel.core.exporter.DataExportParam;
import com.asyncexcel.core.exporter.ExportContext;
import com.asyncexcel.core.exporter.ExportHandler;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.yelink.dfs.entity.product.dto.MaterialExcelDTO;
import com.yelink.dfs.filter.search.impl.MaterialSearchHandler;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.vo.dfs.MaterialFieldVO;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfs.service.product.MaterialConfigFieldService;
import com.yelink.dfs.constant.product.MaterialStateEnum;
import com.yelink.dfs.constant.product.MaterialSortEnum;
import com.yelink.dfscommon.enums.MaterialCraftStatusEnum;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.ExcelExportFormEnum;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.filter.domain.QueryDTO;
import com.yelink.filter.domain.WebPageResult;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;


/**
 * 生产工单列表数据导出
 *
 * @author Chensn
 * @Date 2023/7/5 11:18
 */
@Slf4j
@ExcelHandle
@RequiredArgsConstructor
public class MaterialExportV2Handler implements ExportHandler<MaterialExcelDTO> {

    public static final ExcelExportFormEnum EXPORT_FORM =  ExcelExportFormEnum.MATERIAL;

    private final MaterialSearchHandler materialSearchHandler;
    private final CommonService commonService;
    @Resource
    private final SysUserService sysUserService;

    /**
     * 导出数据最大不能超过100万行
     */
    public static final long EXPORT_MAX_ROWS = 1000000;

    @Override
    public void init(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        String cleanSheetNames = (String) param.getParameters().get("cleanSheetNames");
        Integer templateId = (Integer) param.getParameters().get("templateId");
        String templateSheetName = (String) param.getParameters().get("material");
//        String templateFileUrl = (String) param.getParameters().get("templateFileUrl");
        //此处的sheetNo会被覆盖，为了兼容一个文件多sheet导出
//        WriteSheet sheet = EasyExcelFactory.writerSheet(0, "数据列表").head(MaterialExcelDTO.class).build();
//        if (StringUtils.isNotBlank(templateFileUrl)) {
//            // 模板文件是一个url地址
//            commonService.initExcelContext(templateFileUrl, templateSheetName, cleanSheetNames, context, MaterialExcelDTO.class, EXPORT_FORM.getFullPathCode());
//        } else {
            commonService.initExcelContext(templateId,templateSheetName, cleanSheetNames, context, MaterialExcelDTO.class, EXPORT_FORM.getFullPathCode());
//        }
//        context.setWriteSheet(sheet);
    }


    @Override
    public ExportPage<MaterialExcelDTO> exportData(int startPage, int limit, DataExportParam param) {
        QueryDTO<?> queryDTO = (QueryDTO<?>) param.getParameters().get(QueryDTO.class.getName());

        // 设置分页参数
        queryDTO.setCurrent(startPage);
        queryDTO.setSize(limit);

        // 获取数据
        WebPageResult<MaterialFieldVO> webPageResult = materialSearchHandler.webSearchRead(queryDTO);
//        Class<MaterialExcelDTO> clazz = MaterialExcelDTO.class;
//        // 设置类信息中物料扩展字段 @ExcelProperty注解的value值
//        materialConfigFieldService.setExcelPropertyAnnotationVale(clazz);

        // 转换为导出DTO
        List<MaterialExcelDTO> list = convertToExportDTO(webPageResult.getRecords());

        ExportPage<MaterialExcelDTO> result = new ExportPage<>();
        result.setTotal(Math.min(webPageResult.getTotal(), EXPORT_MAX_ROWS));
        result.setCurrent((long) startPage);
        result.setSize((long) limit);
        result.setRecords(list);
        return result;
    }

    /**
     * 转换为导出DTO 直接将MaterialFieldVO列表转换为MaterialExcelDTO列表
     */
    private List<MaterialExcelDTO> convertToExportDTO(List<MaterialFieldVO> vos) {
        if (CollectionUtils.isEmpty(vos)) {
            return List.of();
        }

        List<MaterialExcelDTO> result = new ArrayList<>();

        for (MaterialFieldVO detailVO : vos) {
            MaterialExcelDTO exportDTO = convertOrderToExportDTO(detailVO);
            result.add(exportDTO);
        }

        return result;
    }

    /**
     * 将MaterialFieldVO列表转换为MaterialExcelDTO
     */
    private MaterialExcelDTO convertOrderToExportDTO(MaterialFieldVO detailVO) {
        MaterialExcelDTO exportDTO = JacksonUtil.convertObject(detailVO, MaterialExcelDTO.class);

        // 补充和修正字段映射
        if (exportDTO != null) {
            // 基础字段映射（大部分已通过JacksonUtil自动映射）

            // 状态相关字段映射
            if (detailVO.getState() != null) {
                exportDTO.setState(MaterialStateEnum.getNameByCode(detailVO.getState()));
            }

            // 分类相关字段映射
            if (detailVO.getSort() != null) {
                exportDTO.setSort(MaterialSortEnum.getNameByCode(detailVO.getSort()));
            }

            // 布尔值字段映射（显示为中文）
            if (detailVO.getHaveBom() != null) {
                exportDTO.setHaveBom(detailVO.getHaveBom() ? "有" : "无");
            }
            if (detailVO.getCraftStatus() != null) {
                exportDTO.setCraftStatus(MaterialCraftStatusEnum.getNameByCode(detailVO.getCraftStatus()));
            }

            // 双单位相关字段映射
            if (detailVO.getIsDoubleUnit() != null && detailVO.getIsDoubleUnit()) {
                exportDTO.setIsDoubleUnit(true);
                exportDTO.setUnit(detailVO.getUnit());
                exportDTO.setUnitNumerator(detailVO.getUnitNumerator());
                exportDTO.setUnitDenominator(detailVO.getUnitDenominator());
                // 计算换算系数
                if (detailVO.getUnitNumerator() != null && detailVO.getUnitDenominator() != null
                    && detailVO.getUnitDenominator() != 0) {
                    exportDTO.setScaleFactor(detailVO.getUnitNumerator() / detailVO.getUnitDenominator());
                }
            }
            // 创建人信息映射（需要从其他地方获取中文名，这里先使用英文名）
            exportDTO.setCreateByName(sysUserService.getNicknameByUsername(detailVO.getCreateBy()));

            // 特征参数映射
            exportDTO.setSkuName(CollectionUtils.isNotEmpty(detailVO.getAuxiliaryAttrEntities()) ? "有" : "无");

        }

        return exportDTO;
    }

    @Override
    public void beforePerPage(ExportContext ctx, DataExportParam param) {
        ExportHandler.super.beforePerPage(ctx, param);
    }

    @Override
    public void afterPerPage(List<MaterialExcelDTO> list, ExportContext ctx, DataExportParam param) {
        ExportHandler.super.afterPerPage(list, ctx, param);
    }
}

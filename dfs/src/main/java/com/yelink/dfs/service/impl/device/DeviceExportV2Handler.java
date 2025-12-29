package com.yelink.dfs.service.impl.device;

import com.asyncexcel.core.DataParam;
import com.asyncexcel.core.ExcelContext;
import com.asyncexcel.core.ExportPage;
import com.asyncexcel.core.annotation.ExcelHandle;
import com.asyncexcel.core.exporter.DataExportParam;
import com.asyncexcel.core.exporter.ExportContext;
import com.asyncexcel.core.exporter.ExportHandler;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.yelink.dfs.entity.device.vo.DeviceExcelVO;
import com.yelink.dfs.filter.search.impl.DeviceAccountSearchHandler;
import com.yelink.dfs.open.v2.model.vo.DeviceDetailVO;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfscommon.common.unit.UnitUtil;
import com.yelink.dfscommon.constant.ExcelExportFormEnum;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.filter.domain.QueryDTO;
import com.yelink.filter.domain.WebPageResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * @author xuxinyu
 * @date 2025/10/22 10:05
 */
@Slf4j
@ExcelHandle
@RequiredArgsConstructor
public class DeviceExportV2Handler implements ExportHandler<DeviceExcelVO> {

    public static final ExcelExportFormEnum EXPORT_FORM =  ExcelExportFormEnum.DEVICE;


    private final DeviceService deviceService;
    private final CommonService commonService;
    private final DeviceAccountSearchHandler deviceAccountSearchHandler;

    /**
     * 导出数据最大不能超过100万行
     */
    public static final long EXPORT_MAX_ROWS = 1000000;

    @Override
    public void init(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        String cleanSheetNames = (String) param.getParameters().get("cleanSheetNames");
        Integer templateId = (Integer) param.getParameters().get("templateId");
        String templateSheetName = (String) param.getParameters().get("device");
        String templateFileUrl = (String) param.getParameters().get("templateFileUrl");
        if (StringUtils.isNotBlank(templateFileUrl)) {
            // 模板文件是一个url地址
            commonService.initExcelContext(templateFileUrl, templateSheetName, cleanSheetNames, context, DeviceExcelVO.class, EXPORT_FORM.getFullPathCode());
        } else {
            commonService.initExcelContext(templateId,templateSheetName, cleanSheetNames, context, DeviceExcelVO.class, EXPORT_FORM.getFullPathCode());
        }
    }


    @Override
    public ExportPage<DeviceExcelVO> exportData(int startPage, int limit, DataExportParam param) {

        QueryDTO<?> queryDTO = (QueryDTO<?>) param.getParameters().get(QueryDTO.class.getName());

        // 设置分页参数
        queryDTO.setCurrent(startPage);
        queryDTO.setSize(limit);

        // 通过workOrderSearchHandler获取数据
        WebPageResult<DeviceDetailVO> webPageResult = deviceAccountSearchHandler.webSearchRead(queryDTO);

        UnitUtil.formatObj(webPageResult);

        // 转换为导出DTO
        List<DeviceExcelVO> list = convertToExportDTO(webPageResult.getRecords());

        ExportPage<DeviceExcelVO> result = new ExportPage<>();
        result.setTotal(Math.min(webPageResult.getTotal(), EXPORT_MAX_ROWS));
        result.setCurrent((long) startPage);
        result.setSize((long) limit);
        result.setRecords(list);
        return result;
    }

    /**
     * 转换为导出DTO 直接将WorkOrderDetailVO列表转换为WorkOrderExportDTO列表
     */
    private List<DeviceExcelVO> convertToExportDTO(List<DeviceDetailVO> deviceDetailVOS) {
        if (CollectionUtils.isEmpty(deviceDetailVOS)) {
            return List.of();
        }

        List<DeviceExcelVO> result = new ArrayList<>();

        for (DeviceDetailVO detailVO : deviceDetailVOS) {
            DeviceExcelVO exportDTO = convertOrderToExportDTO(detailVO);
            result.add(exportDTO);
        }

        return result;
    }

    private DeviceExcelVO convertOrderToExportDTO(DeviceDetailVO detailVO) {
        DeviceExcelVO exportDTO = JacksonUtil.convertObject(detailVO, DeviceExcelVO.class);

        // 补充和修正字段映射
        if (exportDTO != null) {
            // 基础字段映射（大部分已通过JacksonUtil自动映射）


        }

        return exportDTO;
    }


    @Override
    public void beforePerPage(ExportContext ctx, DataExportParam param) {
        log.info("开始查询第{}页", (long) Math.ceil(ctx.getSuccessCount() + ctx.getFailCount()) / ctx.getLimit());
    }

    @Override
    public void afterPerPage(List<DeviceExcelVO> list, ExportContext ctx, DataExportParam param) {
        log.info("已完成数量：{}", ctx.getSuccessCount());
    }

    @Override
    public void callBack(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        log.info("导出完成：{}", context.getFailMessage());
    }
}

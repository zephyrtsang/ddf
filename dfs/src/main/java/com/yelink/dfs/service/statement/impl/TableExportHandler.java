package com.yelink.dfs.service.statement.impl;

import com.alibaba.excel.util.ListUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.asyncexcel.core.DataParam;
import com.asyncexcel.core.ExcelContext;
import com.asyncexcel.core.ExportPage;
import com.asyncexcel.core.annotation.ExcelHandle;
import com.asyncexcel.core.exporter.DataExportParam;
import com.asyncexcel.core.exporter.ExportContext;
import com.asyncexcel.core.exporter.ExportHandler;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.constant.sys.TableFieldTypeEnum;
import com.yelink.dfs.entity.statement.ManageSourceFieldEntity;
import com.yelink.dfs.entity.statement.dto.TableOrApiExportHandlerDTO;
import com.yelink.dfs.entity.sys.dto.TableFieldSelectDTO;
import com.yelink.dfs.mapper.sys.TableMapper;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfs.service.statement.ManageSourceFieldService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.InputTypeEnum;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.inner.utils.FieldUtil;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 记录导出
 *
 * @author sunwu
 */
@Slf4j
@ExcelHandle
@RequiredArgsConstructor
public class TableExportHandler implements ExportHandler<List<Object>> {
    private ThreadLocal<TableOrApiExportHandlerDTO> threadLocal = new ThreadLocal<>();

    private final ManageSourceFieldService manageSourceFieldService;
    private final TableMapper tableMapper;
    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    private final CommonService commonService;

    public static final String REDIS_KEY = "ManageReport:tableExports";

    /**
     * 导出数据最大不能超过100万行
     */
    public static final Long EXPORT_MAX_ROWS = 1000000L;


    @Override
    public void init(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;

        TableOrApiExportHandlerDTO tableExport = (TableOrApiExportHandlerDTO) redisTemplate.opsForList().leftPop(TableExportHandler.REDIS_KEY);
        threadLocal.set(tableExport);

        assert tableExport != null;
        String templateSheetName = tableExport.getTemplateSheetName();
        List<List<String>> head = tableExport.getHead();

        Integer templateId = (Integer) param.getParameters().get("templateId");
        String cleanSheetNames = (String) param.getParameters().get("cleanSheetNames");
        String templateFileUrl = (String) param.getParameters().get("templateFileUrl");
        if (StringUtils.isNotBlank(templateFileUrl)) {
            // 模板文件是一个url地址
            commonService.initExcelContext(templateFileUrl, templateSheetName, cleanSheetNames, context, head, null);
        } else {
            commonService.initExcelContext(templateId, templateSheetName, cleanSheetNames, context, head, null);
        }
    }

    @Override
    public ExportPage<List<Object>> exportData(int startPage, int limit, DataExportParam param) {
        TableOrApiExportHandlerDTO tableExport = threadLocal.get();
        String tableSchema = tableExport.getTableSchema();
        String tableName = tableExport.getTableName();
        String tableExportSelect = tableExport.getExportSelect();
        JSONObject selectDTO = JSON.parseObject(tableExportSelect);

        List<ManageSourceFieldEntity> fields = manageSourceFieldService.listTableFields(tableSchema, tableName);
        // 组装查询条件
        List<TableFieldSelectDTO> fieldSelects = new ArrayList<>();
        for (ManageSourceFieldEntity fieldConfig : fields) {
            String fieldCode = fieldConfig.getFieldCode();
            TableFieldSelectDTO fieldSelectDTO = null;
            // 下划线 转 驼峰
            String humpFieldCode = FieldUtil.underlineToCamel(fieldConfig.getFieldCode());
            if (TableFieldTypeEnum.DATETIME.getType().equals(fieldConfig.getFieldType()) || TableFieldTypeEnum.DATE.getType().equals(fieldConfig.getFieldType())) {
                String fieldStartTime = (String) selectDTO.get(humpFieldCode + "StartTime"), fieldEndTime = (String) selectDTO.get(humpFieldCode + "EndTime");
                if (StringUtils.isNotBlank(fieldStartTime) && StringUtils.isNotBlank(fieldEndTime)) {
                    fieldSelectDTO = TableFieldSelectDTO.builder()
                            .fieldCode(fieldCode)
                            .fieldStartTime("'" + fieldStartTime + "'")
                            .fieldEndTime("'" + fieldEndTime + "'")
                            .build();
                }
            } else if (TableFieldTypeEnum.VARCHAR.getType().equals(fieldConfig.getFieldType())) {
                String fieldSelect = (String) selectDTO.get(humpFieldCode);
                if (StringUtils.isNotBlank(fieldSelect)) {
                    fieldSelectDTO = TableFieldSelectDTO.builder().fieldCode(fieldCode).fieldLikeValue(fieldSelect).build();
                }
            }
            // 如果是枚举
            if (InputTypeEnum.SELECT.getType().equals(fieldConfig.getInputType())
                    && Constants.TABLE.equals(fieldConfig.getOptionValuesType())) {
                String fieldSelect = (String) selectDTO.get(humpFieldCode);
                if (StringUtils.isNotBlank(fieldSelect)) {
                    fieldSelectDTO = TableFieldSelectDTO.builder().fieldCode(fieldCode).fieldEqualValue(fieldSelect).build();
                }
            }

            if (Objects.nonNull(fieldSelectDTO)) {
                fieldSelects.add(fieldSelectDTO);
            }
        }
        Page<Map> page = tableMapper.selectTable(tableSchema, tableName, fieldSelects, new Page<>(startPage, limit));
        List<Map> records = page.getRecords();
        List<List<Object>> dataList = new ArrayList<>();
        for (Map record : records) {
            List<Object> data = ListUtils.newArrayList();
            for (ManageSourceFieldEntity fieldConfig : fields) {
                String fieldCode = fieldConfig.getFieldCode();
                Object fieldValue = record.get(fieldCode);
                String fieldValueStr = null;
                if (Objects.nonNull(fieldValue)) {
                    // 日期类型需要装换,不然导出报错
                    if (TableFieldTypeEnum.DATETIME.getType().equals(fieldConfig.getFieldType())) {
                        fieldValueStr = DateUtil.format(toDate(fieldValue), DateUtil.DATETIME_FORMAT);
                    } else if (TableFieldTypeEnum.DATE.getType().equals(fieldConfig.getFieldType())) {
                        fieldValueStr = DateUtil.format(toDate(fieldValue), DateUtil.DATE_FORMAT);
                    }
                }
                data.add(StringUtils.isNotBlank(fieldValueStr) ? fieldValueStr : fieldValue);
            }
            dataList.add(data);
        }

        ExportPage<List<Object>> result = new ExportPage<>();
        result.setTotal(Math.min(page.getTotal(), EXPORT_MAX_ROWS));
        result.setCurrent((long) startPage);
        result.setSize((long) limit);
        result.setRecords(dataList);
        return result;
    }

    /**
     * 兼容 LocalDateTime 和 Date 和 String
     *
     * @param fieldValue
     * @return
     */
    private Date toDate(Object fieldValue) {
        if (fieldValue instanceof LocalDateTime ldt) {
            return DateUtil.parseDate(ldt);
        } else if (fieldValue instanceof Date d) {
            return d;
        } else if (fieldValue instanceof String s) {
            return cn.hutool.core.date.DateUtil.parse(s);
        }
        throw new IllegalArgumentException("不支持的日期类型: " + fieldValue.getClass());
    }


    @Override
    public void beforePerPage(ExportContext ctx, DataExportParam param) {
        log.info("开始查询第{}页", Math.ceil(ctx.getSuccessCount() + ctx.getFailCount()) / ctx.getLimit());
    }

    @Override
    public void afterPerPage(List<List<Object>> list, ExportContext ctx, DataExportParam param) {
        log.info("已完成数量：{}", ctx.getSuccessCount());
    }

    @Override
    public void callBack(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        log.info("导出完成：{}", context.getFailMessage());
    }
}

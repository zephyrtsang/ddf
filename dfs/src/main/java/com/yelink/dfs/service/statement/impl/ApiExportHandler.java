package com.yelink.dfs.service.statement.impl;

import com.alibaba.excel.util.ListUtils;
import com.asyncexcel.core.DataParam;
import com.asyncexcel.core.ExcelContext;
import com.asyncexcel.core.ExportPage;
import com.asyncexcel.core.annotation.ExcelHandle;
import com.asyncexcel.core.exporter.DataExportParam;
import com.asyncexcel.core.exporter.ExportContext;
import com.asyncexcel.core.exporter.ExportHandler;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.yelink.dfs.constant.sys.TableFieldTypeEnum;
import com.yelink.dfs.entity.statement.ManageSourceEntity;
import com.yelink.dfs.entity.statement.ManageSourceFieldEntity;
import com.yelink.dfs.entity.statement.ManageSourceParamEntity;
import com.yelink.dfs.entity.statement.dto.TableOrApiExportHandlerDTO;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfs.service.statement.ManageSourceFieldService;
import com.yelink.dfs.service.statement.ManageSourceParamService;
import com.yelink.dfs.service.statement.ManageSourceService;
import com.yelink.dfscommon.utils.JacksonUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpMethod;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Api自定义数据源导出
 *
 * @author sunwu
 */
@Slf4j
@ExcelHandle
@RequiredArgsConstructor
public class ApiExportHandler implements ExportHandler<List<Object>> {
    private ThreadLocal<TableOrApiExportHandlerDTO> threadLocal = new ThreadLocal<>();

    private final ManageSourceService manageSourceService;
    private final ManageSourceParamService manageSourceParamService;
    private final ManageSourceFieldService manageSourceFieldService;
    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    private final CommonService commonService;

    public static final String REDIS_KEY = "ManageReport:apiExports";

    /**
     * 导出数据最大不能超过100万行
     */
    public static final Long EXPORT_MAX_ROWS = 1000000L;


    @Override
    public void init(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;

        TableOrApiExportHandlerDTO tableExport = (TableOrApiExportHandlerDTO) redisTemplate.opsForList().leftPop(ApiExportHandler.REDIS_KEY);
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
            commonService.initExcelContext(templateId,templateSheetName, cleanSheetNames, context, head, null);
        }
    }

    @Override
    public ExportPage<List<Object>> exportData(int startPage, int limit,DataExportParam param) {
        TableOrApiExportHandlerDTO tableExport = threadLocal.get();
        // Api自定义数据源
        String sourceCode = tableExport.getSourceCode();
        ManageSourceEntity manageSource = manageSourceService.lambdaQuery().eq(ManageSourceEntity::getSourceCode, sourceCode).one();
        // 筛选条件
        String apiExportSelect = tableExport.getExportSelect();
        JsonNode selectDTO = JacksonUtil.stringToNode(apiExportSelect);

        List<ManageSourceParamEntity> paramFields = manageSourceParamService.listParamFields(manageSource.getSourceCode());
        // 替换查询条件
        if (HttpMethod.GET.name().toLowerCase().equals(manageSource.getMethod())) {
            String apiUrl = manageSource.getApiUrl();
            String[] split = apiUrl.split("\\?");
            if (split.length > 1) {
                for (ManageSourceParamEntity paramField : paramFields) {
                    String paramCode = paramField.getParamCode();
                    String paramType = paramField.getParamType();
                    if (TableFieldTypeEnum.DATETIME.getType().equals(paramType) || TableFieldTypeEnum.DATE.getType().equals(paramType)) {
                        // 日期筛选
                        String paramStartTimeField = paramField.getParamStartTimeField();
                        String paramEndTimeField = paramField.getParamEndTimeField();
                        // 日期筛选
                        JsonNode startTime = selectDTO.get(paramStartTimeField);
                        JsonNode endTime = selectDTO.get(paramEndTimeField);
                        if (Objects.nonNull(startTime) && Objects.nonNull(endTime)) {
                            apiUrl = replaceUrlParamValue(apiUrl, paramCode, JacksonUtil.parseObject(startTime.toString(), String.class));
                            apiUrl = replaceUrlParamValue(apiUrl, paramCode, JacksonUtil.parseObject(endTime.toString(), String.class));
                        }
                    } else {
                        JsonNode value = selectDTO.get(paramCode);
                        if (Objects.nonNull(value)) {
                            apiUrl = replaceUrlParamValue(apiUrl, paramCode, JacksonUtil.parseObject(value.toString(), String.class));
                        }
                    }
                }
            }
            manageSource.setApiUrl(apiUrl);
        } else if (HttpMethod.POST.name().toLowerCase().equals(manageSource.getMethod())) {
            String requestBody = manageSource.getBody();
            JsonNode requestBodyJsonNode = JacksonUtil.stringToNode(requestBody);
            for (ManageSourceParamEntity paramField : paramFields) {
                String paramCode = paramField.getParamCode();
                String paramType = paramField.getParamType();
                if (TableFieldTypeEnum.DATETIME.getType().equals(paramType) || TableFieldTypeEnum.DATE.getType().equals(paramType)) {
                    String paramStartTimeField = paramField.getParamStartTimeField();
                    String paramEndTimeField = paramField.getParamEndTimeField();
                    // 日期筛选
                    JsonNode startTime = selectDTO.get(paramStartTimeField);
                    JsonNode endTime = selectDTO.get(paramEndTimeField);
                    if (Objects.nonNull(startTime) && Objects.nonNull(endTime)) {
                        // 替换值
                        String startTimeStr = JacksonUtil.parseObject(startTime.toString(), String.class), endTimeStr = JacksonUtil.parseObject(endTime.toString(), String.class);
                        replaceNodeValue(requestBodyJsonNode, paramStartTimeField, startTimeStr);
                        replaceNodeValue(requestBodyJsonNode, paramEndTimeField, endTimeStr);
                    }
                } else {
                    JsonNode value = selectDTO.get(paramCode);
                    if (Objects.nonNull(value)) {
                        // 替换值
                        String valueStr = JacksonUtil.parseObject(value.toString(), String.class);
                        replaceNodeValue(requestBodyJsonNode, paramCode, valueStr);
                    }
                }
            }
            manageSource.setBody(requestBodyJsonNode.toString());
        }
        // header添加token
        Map headerMap = JacksonUtil.parseObject(manageSource.getHeader(), Map.class);
        headerMap.put("Authorization", tableExport.getAuthorization());
        manageSource.setHeader(JacksonUtil.toJSONString(headerMap));
        // 请求接口响应数据、脚本装换数据
        List<JsonNode> records = manageSourceService.testTransform(manageSource);

        List<ManageSourceFieldEntity> fields = manageSourceFieldService.listTableFields(manageSource.getSourceCode());
        List<List<Object>> dataList = new ArrayList<>();
        for (JsonNode record : records) {
            List<Object> data = ListUtils.newArrayList();
            for (ManageSourceFieldEntity fieldConfig : fields) {
                String fieldCode = fieldConfig.getFieldCode();
                JsonNode fieldValue = record.get(fieldCode);
                String fieldValueStr = null;
                Object fieldValueObj = null;
                if (Objects.nonNull(fieldValue)) {
                    fieldValueStr = JacksonUtil.parseObject(fieldValue.toString(), String.class);
                    if (Objects.nonNull(fieldValueStr)) {
                        if (TableFieldTypeEnum.INT.getType().equals(fieldConfig.getFieldType())) {
                            fieldValueObj = Integer.valueOf(fieldValueStr);
                        } else if (TableFieldTypeEnum.DOUBLE.getType().equals(fieldConfig.getFieldType())) {
                            fieldValueObj = Double.valueOf(fieldValueStr);
                        }
                    }
                }
                data.add(fieldValueObj != null ? fieldValueObj : fieldValueStr);
            }
            dataList.add(data);
        }

        ExportPage<List<Object>> result = new ExportPage<>();
        result.setTotal(Math.min(records.size(), EXPORT_MAX_ROWS));
        result.setCurrent((long) startPage);
        result.setSize((long) limit);
        result.setRecords(dataList);
        return result;
    }

    /**
     * 替换url参数值
     * 比如：xxx?aa=1&bb=2&cc= 替换aa=1为aa=10
     */
    private static String replaceUrlParamValue(String apiUrl, String paramCode, String valueStr) {
        String[] split = apiUrl.split("\\?");
        if (split.length > 1) {
            // current=1&size=10&sourceType=
            String[] paramValues = split[1].split("&");
            for (String paramValue : paramValues) {
                String[] splits = paramValue.split("=");
                if (paramCode.equals(splits[0])) {
                    apiUrl = apiUrl.replaceFirst(paramValue, paramCode + "=" + valueStr);
                }
            }
        }
        return apiUrl;
    }


    /**
     * 替换对应节点的值
     * 比如：{"orderNumber":"001","materialFields":{"code":"test"}} 替换orderNumber中的001或者materialFields.code中的test
     */
    public static void replaceNodeValue(JsonNode jsonNode, String paramCode, String value) {
        String[] paramCodes = paramCode.split("\\.");
        JsonNode tempJsonNode = jsonNode;
        for (int i = 0; i < paramCodes.length; i++) {
            if (i == paramCodes.length-1) {
                if (Objects.nonNull(tempJsonNode)) {
                    ((ObjectNode) tempJsonNode).put(paramCodes[paramCodes.length-1], value);
                }
            } else {
                tempJsonNode = tempJsonNode.get(paramCodes[i]);
            }
        }
    }

    @Override
    public void beforePerPage(ExportContext ctx, DataExportParam param) {
        log.info("开始查询第{}页",Math.ceil(ctx.getSuccessCount() + ctx.getFailCount())/ctx.getLimit());
    }

    @Override
    public void afterPerPage(List<List<Object>> list, ExportContext ctx, DataExportParam param) {
        log.info("已完成数量：{}",ctx.getSuccessCount());
    }

    @Override
    public void callBack(ExcelContext ctx, DataParam param) {
        ExportContext context = (ExportContext) ctx;
        log.info("导出完成：{}",context.getFailMessage());
    }
}

package com.yelink.dfs.service.statement.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.yelink.dfs.common.UserAuthenService;
import com.yelink.dfs.constant.statement.ScriptTypeEnum;
import com.yelink.dfs.constant.statement.SourceTypeEnum;
import com.yelink.dfs.constant.sys.TableFieldTypeEnum;
import com.yelink.dfs.entity.common.TableEntity;
import com.yelink.dfs.entity.common.TargetGroupModelDTO;
import com.yelink.dfs.entity.statement.ManageReportEntity;
import com.yelink.dfs.entity.statement.ManageSourceEntity;
import com.yelink.dfs.entity.statement.ManageSourceFieldEntity;
import com.yelink.dfs.entity.statement.ManageSourceParamEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.TargetModelTableRelatedEntity;
import com.yelink.dfs.mapper.statement.ManageSourceMapper;
import com.yelink.dfs.service.model.ModelService;
import com.yelink.dfs.service.statement.ManageReportService;
import com.yelink.dfs.service.statement.ManageSourceFieldService;
import com.yelink.dfs.service.statement.ManageSourceParamService;
import com.yelink.dfs.service.statement.ManageSourceService;
import com.yelink.dfs.service.sys.TableService;
import com.yelink.dfs.service.target.TargetModelService;
import com.yelink.dfs.service.target.TargetModelTableRelatedService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.Constant;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.utils.JacksonUtil;
import org.openjdk.nashorn.api.scripting.ScriptObjectMirror;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.annotation.Resource;
import javax.script.Invocable;
import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import javax.script.ScriptException;
import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 报表数据源(DfsManageSource)表服务实现类
 *
 * @author makejava
 * @since 2024-06-26 10:32:10
 */
@Service
public class ManageSourceServiceImpl extends ServiceImpl<ManageSourceMapper, ManageSourceEntity> implements ManageSourceService {
    @Resource
    private RestTemplate restTemplate;
    @Resource
    private UserAuthenService userAuthenService;
    @Resource
    private SysUserService userService;
    @Resource
    private ModelService modelService;
    @Resource
    private TargetModelService targetModelService;
    @Resource
    private TableService tableService;
    @Resource
    private TargetModelTableRelatedService targetModelTableRelatedService;
    @Lazy
    @Resource
    private ManageReportService manageReportService;
    @Resource
    private ManageSourceFieldService manageSourceFieldService;
    @Resource
    private ManageSourceParamService manageSourceParamService;

    @Override
    public List<JSONObject> listTarget(String sourceType) {
        //List<TargetModelEntity> targets = targetModelService.getThirdPartTargetGroup();
        // 查询所有指标组
        List<Integer> ids = new ArrayList<>();
        List<TargetGroupModelDTO> targetGroupModels = modelService.getTargetGroupTreeByPid(-1, false);
        for (TargetGroupModelDTO targetGroupModel : targetGroupModels) {
            if (!CollectionUtils.isEmpty(targetGroupModel.getChildren())) {
                ids.addAll(targetGroupModel.getChildren().stream().map(target -> Integer.valueOf(target.getCode())).collect(Collectors.toList()));
            }
        }
        if (CollectionUtils.isEmpty(ids)) {
            return new ArrayList<>();
        }
        List<TargetModelEntity> targets = targetModelService.listByIds(ids);

        List<String> existSourceCodes = this.lambdaQuery()
                .select(ManageSourceEntity::getSourceCode)
                .eq(!StringUtils.isEmpty(sourceType), ManageSourceEntity::getSourceType, sourceType)
                .list().stream().map(ManageSourceEntity::getSourceCode).collect(Collectors.toList());
        targets = targets.stream().filter(res -> !existSourceCodes.contains(res.getTargetName())).collect(Collectors.toList());
        Map<Integer, TargetModelEntity> idMap = targets.stream().collect(Collectors.toMap(TargetModelEntity::getId, v -> v));

        List<JSONObject> list = new ArrayList<>();
        for (Integer id : ids) {
            TargetModelEntity target = idMap.get(id);
            if (Objects.nonNull(target)) {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("targetName", target.getTargetName());
                jsonObject.put("targetCname", target.getTargetCnname());
                jsonObject.put("enable", target.getEnable());
                list.add(jsonObject);
            }
        }
        return list;
    }

    /**
     * 注意：这个方法后续不用管,注意是给3.18版本之前的Java脚本执行的
     */
    @Deprecated
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void addDataSource(List<ManageSourceEntity> sources) {
        if (CollectionUtils.isEmpty(sources)) {
            return;
        }
        List<String> sourceCodes = sources.stream().map(ManageSourceEntity::getSourceCode).collect(Collectors.toList());
        List<String> existSourceCodes = this.lambdaQuery()
                .select(ManageSourceEntity::getSourceCode)
                .in(ManageSourceEntity::getSourceCode, sourceCodes)
                .list().stream().map(ManageSourceEntity::getSourceCode).collect(Collectors.toList());
        String username = userAuthenService.getUsername();
        if (StringUtils.isEmpty(username)) {
            username = Constant.ADMIN;
        }
        Date nowDate = new Date();
        List<ManageSourceEntity> saves = new ArrayList<>();
        List<ManageSourceFieldEntity> saveSourceFields = new ArrayList<>();
        List<ManageSourceParamEntity> saveParams = new ArrayList<>();
        for (ManageSourceEntity source : sources) {
            if (existSourceCodes.contains(source.getSourceCode())) {
                continue;
            }
            if (SourceTypeEnum.DFS.getCode().equals(source.getSourceType())) {
                List<ManageSourceFieldEntity> relateSourceFields = getRelateSourceField(source.getSourceCode());
                source.setTableSchema(relateSourceFields.get(0).getTableSchema());
                source.setTableName(relateSourceFields.get(0).getTableName());
                saveSourceFields.addAll(relateSourceFields);
            } else if (SourceTypeEnum.API.getCode().equals(source.getSourceType()) || SourceTypeEnum.API_BASE.getCode().equals(source.getSourceType())) {
                if (StringUtils.isEmpty(source.getMethod()) || StringUtils.isEmpty(source.getApiUrl())) {
                    throw new ResponseException("请求路径不能为空");
                }
                List<ManageSourceFieldEntity> respFields = getRespFields(source);
                saveSourceFields.addAll(respFields);
                // 请求参数
                List<ManageSourceParamEntity> paramFields = getParamFields(source);
                saveParams.addAll(paramFields);
            } else {
                throw new ResponseException("不支持" + source.getSourceType() + "数据源类型");
            }
            source.setCreateBy(username);
            source.setCreateTime(nowDate);
            saves.add(source);
        }
        ManageSourceMapper manageSourceMapper = this.getBaseMapper();
        for (ManageSourceEntity manageSource : saves) {
            manageSourceMapper.insertManageSource(manageSource);
        }
        for (ManageSourceFieldEntity saveSourceField : saveSourceFields) {
            manageSourceMapper.insertManageSourceField(saveSourceField);
        }
        // api数据源类型的请求参数
        for (ManageSourceParamEntity saveSourceParam : saveParams) {
            manageSourceMapper.insertManageSourceParam(saveSourceParam);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void addDataSource2(List<ManageSourceEntity> sources) {
        if (CollectionUtils.isEmpty(sources)) {
            return;
        }
        List<String> sourceCodes = sources.stream().map(ManageSourceEntity::getSourceCode).collect(Collectors.toList());
        List<String> existSourceCodes = this.lambdaQuery()
                .in(ManageSourceEntity::getSourceCode, sourceCodes)
                .list().stream().map(ManageSourceEntity::getSourceCode).collect(Collectors.toList());
        String username = userAuthenService.getUsername();
        if (StringUtils.isEmpty(username)) {
            username = Constant.ADMIN;
        }
        Date nowDate = new Date();
        List<ManageSourceEntity> saves = new ArrayList<>();
        List<ManageSourceFieldEntity> saveSourceFields = new ArrayList<>();
        List<ManageSourceParamEntity> saveParams = new ArrayList<>();
        for (ManageSourceEntity source : sources) {
            if (existSourceCodes.contains(source.getSourceCode())) {
                continue;
            }
            if (SourceTypeEnum.DFS.getCode().equals(source.getSourceType())) {
                List<ManageSourceFieldEntity> relateSourceFields = getRelateSourceField(source.getSourceCode());
                source.setTableSchema(relateSourceFields.get(0).getTableSchema());
                source.setTableName(relateSourceFields.get(0).getTableName());
                saveSourceFields.addAll(relateSourceFields);
            } else if (SourceTypeEnum.API.getCode().equals(source.getSourceType()) || SourceTypeEnum.API_BASE.getCode().equals(source.getSourceType())) {
                if (StringUtils.isEmpty(source.getMethod()) || StringUtils.isEmpty(source.getApiUrl())) {
                    throw new ResponseException("请求路径不能为空");
                }
                List<ManageSourceFieldEntity> respFields = getRespFields(source);
                saveSourceFields.addAll(respFields);
                // 请求参数
                List<ManageSourceParamEntity> paramFields = getParamFields(source);
                saveParams.addAll(paramFields);
            } else {
                throw new ResponseException("不支持" + source.getSourceType() + "数据源类型");
            }
            source.setCreateBy(username);
            source.setCreateTime(nowDate);
            saves.add(source);
        }
        this.saveBatch(saves);
        manageSourceFieldService.saveBatch(saveSourceFields);
        // api数据源类型的请求参数
        manageSourceParamService.saveBatch(saveParams);
    }

    private List<ManageSourceParamEntity> getParamFields(ManageSourceEntity source) {
        List<ManageSourceParamEntity> saveParamFields = new ArrayList<>();
        List<ManageSourceParamEntity> params = source.getParams();
        if (CollectionUtils.isEmpty(params)) {
            return new ArrayList<>();
        }
        for (ManageSourceParamEntity param : params) {
            if (TableFieldTypeEnum.DATE.getType().equals(param.getParamType()) || TableFieldTypeEnum.DATETIME.getType().equals(param.getParamType())) {
                if (StringUtils.isEmpty(param.getParamStartTimeField()) || StringUtils.isEmpty(param.getParamEndTimeField())) {
                    throw new ResponseException(param.getParamCode() + "参数为日期类型,必须配置查询开始时间和结束时间字段");
                }
            }
            param.setSourceCode(source.getSourceCode());
            saveParamFields.add(param);
        }
        return saveParamFields;
    }

    private List<ManageSourceFieldEntity> getRespFields(ManageSourceEntity source) {
        List<ManageSourceFieldEntity> saveFields = new ArrayList<>();
        List<ManageSourceFieldEntity> respFields = source.getRespFields();
        if (CollectionUtils.isEmpty(respFields)) {
            throw new ResponseException("字段列表不能为空");
        }
        for (ManageSourceFieldEntity respField : respFields) {
            respField.setSourceCode(source.getSourceCode());
            saveFields.add(respField);
        }
        return saveFields;
    }

    private List<ManageSourceFieldEntity> getRelateSourceField(String sourceCode) {
        TargetModelTableRelatedEntity one = targetModelTableRelatedService.lambdaQuery()
                .select(TargetModelTableRelatedEntity::getTableSchema, TargetModelTableRelatedEntity::getTableName)
                .eq(TargetModelTableRelatedEntity::getTargetName, sourceCode)
                .last("limit 1").one();
        if (Objects.isNull(one)) {
            throw new ResponseException(sourceCode + "指标关联表不存在");
        }
        // 数据源对应的字段
        List<TableEntity> tableFieldConfigs = tableService.lambdaQuery()
                .select(TableEntity::getId, TableEntity::getFieldCode, TableEntity::getFieldName, TableEntity::getFieldType, TableEntity::getFieldLength, TableEntity::getFieldPoint, TableEntity::getFieldDefaultValue, TableEntity::getFieldRemark, TableEntity::getInputType, TableEntity::getOptionValuesType, TableEntity::getAllOption)
                .eq(TableEntity::getTableSchema, one.getTableSchema())
                .eq(TableEntity::getTableName, one.getTableName())
                .orderByAsc(TableEntity::getId)
                .list();
        if (CollectionUtils.isEmpty(tableFieldConfigs)) {
            throw new ResponseException("指标关联字段不存在");
        }
        List<ManageSourceFieldEntity> saveSourceFields = new ArrayList<>();
        for (TableEntity tableFieldConfig : tableFieldConfigs) {
            saveSourceFields.add(ManageSourceFieldEntity.builder()
                    .sourceCode(sourceCode)
                    .tableSchema(one.getTableSchema())
                    .tableName(one.getTableName())
                    .fieldCode(tableFieldConfig.getFieldCode())
                    .fieldName(tableFieldConfig.getFieldName())
                    .fieldType(tableFieldConfig.getFieldType())
                    .fieldLength(tableFieldConfig.getFieldLength())
                    .fieldPoint(tableFieldConfig.getFieldPoint())
                    .fieldDefaultValue(tableFieldConfig.getFieldDefaultValue())
                    .fieldRemark(tableFieldConfig.getFieldRemark())
                    .inputType(tableFieldConfig.getInputType())
                    .optionValuesType(tableFieldConfig.getOptionValuesType())
                    .allOption(tableFieldConfig.getAllOption())
                    .build());
        }
        return saveSourceFields;
    }

    @Override
    public Page<ManageSourceEntity> listBySourceType(Integer current, Integer size, String sourceType) {
        List<String> sourceTypeList = null;
        if (!StringUtils.isEmpty(sourceType)) {
            sourceTypeList = Arrays.stream(sourceType.split(Constants.SEP)).collect(Collectors.toList());
        }
        Page<ManageSourceEntity> pageData = this.lambdaQuery()
                .in(!CollectionUtils.isEmpty(sourceTypeList), ManageSourceEntity::getSourceType, sourceTypeList)
                .orderByDesc(ManageSourceEntity::getSourceId)
                .page(new Page<>(current, size));
        List<ManageSourceEntity> sources = pageData.getRecords();
        if (!CollectionUtils.isEmpty(sources)) {
            Set<String> createBys = sources.stream().map(ManageSourceEntity::getCreateBy).collect(Collectors.toSet());
            createBys.addAll(sources.stream().map(ManageSourceEntity::getUpdateBy).collect(Collectors.toSet()));
            Map<String, String> userNameNickMap = userService.getUserNameNickMap(createBys);
            for (ManageSourceEntity source : sources) {
                source.setCreateByName(userNameNickMap.get(source.getCreateBy()));
                source.setUpdateByName(userNameNickMap.get(source.getUpdateBy()));
            }
        }
        return pageData;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateDataSource(ManageSourceEntity manageSource) {
        String sourceCode = manageSource.getSourceCode();
        ManageSourceEntity preSource = this.lambdaQuery()
                .eq(ManageSourceEntity::getSourceCode, sourceCode)
                .one();
        if (Objects.isNull(preSource)) {
            throw new ResponseException(sourceCode + "数据源不存在");
        }
        String username = userAuthenService.getUsername();
        Date nowDate = new Date();
        manageSource.setUpdateBy(username);
        manageSource.setUpdateTime(nowDate);

        List<ManageSourceFieldEntity> saveSourceFields = new ArrayList<>();
        List<ManageSourceParamEntity> saveParams = new ArrayList<>();
        if (SourceTypeEnum.DFS.getCode().equals(manageSource.getSourceType())) {
            saveSourceFields = getRelateSourceField(manageSource.getSourceCode());
            manageSource.setTableSchema(saveSourceFields.get(0).getTableSchema());
            manageSource.setTableName(saveSourceFields.get(0).getTableName());
            // 删除之前的关联字段
            manageSourceFieldService.lambdaUpdate()
                    .eq(ManageSourceFieldEntity::getSourceCode, sourceCode)
                    .remove();
        } else if (SourceTypeEnum.API.getCode().equals(manageSource.getSourceType()) || SourceTypeEnum.API_BASE.getCode().equals(manageSource.getSourceType())) {
            if (StringUtils.isEmpty(manageSource.getMethod()) || StringUtils.isEmpty(manageSource.getApiUrl())) {
                throw new ResponseException("请求路径不能为空");
            }
            List<ManageSourceFieldEntity> respFields = getRespFields(manageSource);
            saveSourceFields.addAll(respFields);
            // 请求参数
            List<ManageSourceParamEntity> paramFields = getParamFields(manageSource);
            saveParams.addAll(paramFields);

            // 删除之前
            manageSourceFieldService.lambdaUpdate()
                    .eq(ManageSourceFieldEntity::getSourceCode, sourceCode)
                    .remove();
            manageSourceParamService.lambdaUpdate()
                    .eq(ManageSourceParamEntity::getSourceCode, sourceCode)
                    .remove();
        } else {
            throw new ResponseException("不支持" + manageSource.getSourceType() + "数据源类型");
        }
        // 更新
        this.updateById(manageSource);
        manageSourceFieldService.saveBatch(saveSourceFields);
        // api数据源类型的请求参数
        manageSourceParamService.saveBatch(saveParams);
    }

    @Override
    public ManageSourceEntity dataSourceDetail(String sourceCode) {
        ManageSourceEntity source = this.lambdaQuery()
                .eq(ManageSourceEntity::getSourceCode, sourceCode)
                .one();
        if (Objects.nonNull(source)) {
            List<ManageSourceFieldEntity> list = manageSourceFieldService.lambdaQuery()
                    .eq(ManageSourceFieldEntity::getSourceCode, sourceCode)
                    .orderByAsc(ManageSourceFieldEntity::getId)
                    .list();
            source.setRespFields(list);

            if (SourceTypeEnum.API.getCode().equals(source.getSourceType()) || SourceTypeEnum.API_BASE.getCode().equals(source.getSourceType())) {
                List<ManageSourceParamEntity> params = manageSourceParamService.lambdaQuery()
                        .eq(ManageSourceParamEntity::getSourceCode, sourceCode)
                        .orderByAsc(ManageSourceParamEntity::getId)
                        .list();
                source.setParams(params);
            }
        }
        return source;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void deleteDataSource(List<String> sourceCodes) {
        if (CollectionUtils.isEmpty(sourceCodes)) {
            return;
        }
        this.lambdaUpdate()
                .in(ManageSourceEntity::getSourceCode, sourceCodes)
                .remove();
        manageSourceFieldService.lambdaUpdate()
                .in(ManageSourceFieldEntity::getSourceCode, sourceCodes)
                .remove();
        manageSourceParamService.lambdaUpdate()
                .in(ManageSourceParamEntity::getSourceCode, sourceCodes)
                .remove();
        // 移除报表管理中对应的数据源
        List<ManageReportEntity> reports = manageReportService.lambdaQuery()
                .select(ManageReportEntity::getReportId, ManageReportEntity::getDataSourceConfig)
                .list();
        for (String sourceCode : sourceCodes) {
            for (ManageReportEntity report : reports) {
                // 移除报表管理中已经关联过该数据源的数据源配置
                removeReportDataSource(sourceCode, report);
            }
        }
    }

    private void removeReportDataSource(String removeDataSource, ManageReportEntity manageReport) {
        JsonNode dataSourceNode = JacksonUtil.stringToNode(manageReport.getDataSourceConfig());
        boolean flag = false;
        for (int i = 0; i < dataSourceNode.size(); i++) {
            JsonNode jsonNode = dataSourceNode.get(i);
            if (removeDataSource.equals(jsonNode.get("code").textValue())) {
                ((ArrayNode) dataSourceNode).remove(i);
                flag = true;
                break;
            }
        }
        if (flag) {
            manageReport.setDataSourceConfig(dataSourceNode.toString());
            manageReportService.updateById(manageReport);
        }
    }


    @Override
    public List<JsonNode> testTransform(ManageSourceEntity source) {
        Map headerMap = JacksonUtil.parseObject(source.getHeader(), Map.class);
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            //添加token
            HttpServletRequest request = attributes.getRequest();
            String authorization = request.getHeader("Authorization");
            if (!StringUtils.isEmpty(authorization)) {
                headerMap.put("Authorization", authorization);
            }
        }
        Object respBody = http(source.getApiUrl(), source.getMethod(), headerMap, source.getBody());
        JsonNode respBodyJsonNode = JacksonUtil.valueToNode(respBody);
        List<JsonNode> jsonNodes = new ArrayList<>();
        jsonNodes.add(respBodyJsonNode);
        // 脚本装换
        String type = source.getScriptType();
        if (ScriptTypeEnum.JS.getCode().equals(type)) {
            return jsScriptDataTransform(source.getTransScript(), jsonNodes);
        } else if (ScriptTypeEnum.JAVA.getCode().equals(type)) {
            throw new ResponseException("不支持java脚本");
            // java脚本 TODO
        }
        return jsonNodes;
    }

    public List<JsonNode> jsScriptDataTransform(String script, List<JsonNode> jsonNodesData) {
        try {
            ScriptEngineManager sem = new ScriptEngineManager();
            ScriptEngine engine = sem.getEngineByName("nashorn");
            engine.eval(script);
            Invocable jsInvoke = (Invocable) engine;
            //java中调用js
            Object result = jsInvoke.invokeFunction("dataTransform", jsonNodesData);
            List<JsonNode> resultJsonNodes = new ArrayList<>();
            if (result instanceof ScriptObjectMirror) {
                //前端js自定义的数组[{"aa":"bb"}]解析后变成{"0":{"aa":"bb"}}
                ScriptObjectMirror scriptObjectMirror = (ScriptObjectMirror) result;
                for (Map.Entry<String, Object> entry : scriptObjectMirror.entrySet()) {
                    ScriptObjectMirror valueObject = (ScriptObjectMirror) entry.getValue();
                    JsonNode jsonNode = JacksonUtil.valueToNode(valueObject);
                    resultJsonNodes.add(jsonNode);
                }
            } else {
                JsonNode jsonNode = JacksonUtil.valueToNode(result);
                if (jsonNode.isArray()) {
                    for (JsonNode node : jsonNode) {
                        resultJsonNodes.add(node);
                    }
                } else {
                    resultJsonNodes.add(jsonNode);
                }
            }
            return resultJsonNodes;
        } catch (ScriptException | NoSuchMethodException e) {
            throw new ResponseException("执行js脚本出错," + e.getMessage());
        }
    }

    /**
     * 请求apiUrl, 返回响应数据
     */
    public Object http(String apiUrl, String method, Map<String, String> headerMap, String body) {
        HttpHeaders headers = new HttpHeaders();
        if (!CollectionUtils.isEmpty(headerMap)) {
            headers.setAll(headerMap);
        }
        HttpMethod httpMethod;
        if (HttpMethod.GET.name().toLowerCase().equals(method)) {
            httpMethod = HttpMethod.GET;
        } else if (HttpMethod.POST.name().toLowerCase().equals(method)) {
            httpMethod = HttpMethod.POST;
        } else {
            throw new ResponseException("只支持get、post请求");
        }
        HttpEntity<String> entity = new HttpEntity<>(body, headers);
        ResponseEntity<Object> exchange;
        try {
            exchange = restTemplate.exchange(apiUrl, httpMethod, entity, Object.class);
        } catch (RestClientException e) {
            throw new ResponseException("请求url出错," + e.getMessage());
        }
        if (exchange.getStatusCode().isError()) {
            throw new ResponseException("请求url出错," + exchange.getBody());
        }
        return exchange.getBody();
    }


}


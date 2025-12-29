package com.yelink.dfs.service.impl.approve.config;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.entity.approve.config.ApproveDockingConfigEntity;
import com.yelink.dfs.entity.approve.config.ApproveNodeConfigEntity;
import com.yelink.dfs.entity.approve.config.ApproveNodeModuleEntity;
import com.yelink.dfs.entity.approve.config.ApproveRecordEntity;
import com.yelink.dfs.entity.approve.config.ApproveRecordUserEntity;
import com.yelink.dfs.entity.approve.config.ApproveTemplateControlEntity;
import com.yelink.dfs.entity.approve.config.ApproveTemplateEntity;
import com.yelink.dfs.entity.approve.config.dto.ApproveControlOptionDTO;
import com.yelink.dfs.entity.approve.config.dto.ApproveFullPathCodeDTO;
import com.yelink.dfs.entity.approve.config.dto.ApproveOuterTemplateDTO;
import com.yelink.dfs.mapper.approve.config.ApproveTemplateMapper;
import com.yelink.dfs.open.v1.approve.dto.SubmitApproveDTO;
import com.yelink.dfs.provider.FastDfsClientService;
import com.yelink.dfs.service.approve.config.ApproveDockingConfigService;
import com.yelink.dfs.service.approve.config.ApproveNodeConfigService;
import com.yelink.dfs.service.approve.config.ApproveNodeModuleService;
import com.yelink.dfs.service.approve.config.ApproveRecordService;
import com.yelink.dfs.service.approve.config.ApproveRecordUserService;
import com.yelink.dfs.service.approve.config.ApproveTemplateControlService;
import com.yelink.dfs.service.approve.config.ApproveTemplateService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.approve.config.ApproveControlEnum;
import com.yelink.dfscommon.constant.approve.config.IsApproveEnum;
import com.yelink.dfscommon.constant.approve.config.WechatApprovalStatusEnum;
import com.yelink.dfscommon.entity.AppendixEntity;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.dfscommon.utils.PathUtils;
import com.yelink.wechat.client.exception.ClientException;
import com.yelink.wechat.client.manager.WeChatApproveManager;
import com.yelink.wechat.core.constant.ControlEnum;
import com.yelink.wechat.core.constant.UploadTypeEnum;
import com.yelink.wechat.core.entity.ApplyData;
import com.yelink.wechat.core.entity.ChildrenValue;
import com.yelink.wechat.core.entity.CommitApprovalApplyParam;
import com.yelink.wechat.core.entity.Content;
import com.yelink.wechat.core.entity.Summary;
import com.yelink.wechat.core.entity.SummaryInfo;
import com.yelink.wechat.core.entity.Value;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-11-16 15:49
 */
@Slf4j
@Service
public class ApproveTemplateServiceImpl extends ServiceImpl<ApproveTemplateMapper, ApproveTemplateEntity> implements ApproveTemplateService {

    @Resource
    private ApproveTemplateControlService approveTemplateControlService;
    @Resource
    private WeChatApproveManager weChatApproveManager;
    @Resource
    private SysUserService userService;
    @Resource
    private ApproveRecordService approveRecordService;
    @Resource
    private ApproveNodeModuleService approveNodeModuleService;
    @Resource
    private ApproveDockingConfigService approveDockingConfigService;
    @Resource
    private FastDfsClientService fastDfsClientService;
    @Lazy
    @Resource
    private ApproveNodeConfigService approveNodeConfigService;
    @Resource
    private ApproveRecordUserService approveRecordUserService;

    // 摘要最多3行
    private static final Integer SUMMARY_COUNT = 3;

    @Override
    public ApproveTemplateEntity getTemplateDetail(String fullPathCode) {
        ApproveTemplateEntity templateEntity = this.lambdaQuery().eq(ApproveTemplateEntity::getFullPathCode, fullPathCode).one();
        if (templateEntity == null) {
            return null;
        }
        // 查询控件信息
        List<ApproveTemplateControlEntity> controlList = approveTemplateControlService.getControlList(templateEntity.getId());
        templateEntity.setControlList(controlList);
        return templateEntity;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(ApproveNodeConfigEntity entity) {
        // 1、不审批和系统审批不关联模板
        if (IsApproveEnum.NO.getCode().equals(entity.getIsApprove()) || IsApproveEnum.SYSTEM.getCode().equals(entity.getIsApprove())) {
            return;
        }
        ApproveTemplateEntity templateEntity = entity.getTemplateEntity();
        // 2、校验名称
        Long count = this.lambdaQuery().eq(ApproveTemplateEntity::getName, templateEntity.getName())
                .ne(templateEntity.getId() != null, ApproveTemplateEntity::getId, templateEntity.getId())
                .count();
        if (count > 0) {
            throw new ResponseException(RespCodeEnum.TEMPLATE_NAME_DUPLICATE);
        }
        // 3、保存模板
        templateEntity.setFullPathCode(entity.getFullPathCode());
        if (templateEntity.getId() == null) {
            templateEntity.setCreateBy(entity.getUpdateBy());
            templateEntity.setCreateTime(entity.getUpdateTime());
        }
        templateEntity.setUpdateBy(entity.getUpdateBy());
        templateEntity.setUpdateTime(entity.getUpdateTime());
        this.saveOrUpdate(templateEntity);
        // 4、保存控件
        approveTemplateControlService.add(templateEntity);
        // 5、同步模板到企微
        syncTemplateToWeChat(templateEntity);
    }

    /**
     * 同步模板到企微
     *
     * @param templateEntity
     */
    private void syncTemplateToWeChat(ApproveTemplateEntity templateEntity) {
        // 将系统模板转成企微模板对象
        JSONObject param = getWeChatTemplateParam(templateEntity);
        try {
            String outerTemplateId = templateEntity.getOuterTemplateId();
            if (StringUtils.isBlank(outerTemplateId)) {
                // 创建企微模板
                JSONObject result = weChatApproveManager.createTemplate(param);
                // 更新外部系统模板ID
                templateEntity.setOuterTemplateId(result.get("template_id").toString());
                this.updateById(templateEntity);
            } else {
                // 更新企微模板
                weChatApproveManager.updateTemplate(param);
            }
        } catch (ClientException e) {
            log.error("同步模板到企微入参：" + param);
            throw new ResponseException(e.getMessage());
        }
    }

    /**
     * 将系统模板转成企微模板对象
     * https://developer.work.weixin.qq.com/document/path/97437
     *
     * @param templateEntity
     * @return
     */
    private JSONObject getWeChatTemplateParam(ApproveTemplateEntity templateEntity) {
        JSONObject param = new JSONObject();
        if (templateEntity.getOuterTemplateId() != null) {
            param.put("template_id", templateEntity.getOuterTemplateId());
        }
        param.put("template_name", getLangArray(templateEntity.getName()));
        // 将系统控件转成企微控件
        JSONArray controls = getControls(templateEntity.getControlList());
        param.put("template_content", new JSONObject().fluentPut("controls", controls));
        return param;
    }

    /**
     * 获取语言对象
     *
     * @param value
     * @return
     */
    private JSONObject getLangObject(String value) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("text", value);
        jsonObject.put("lang", "zh_CN");
        return jsonObject;
    }

    /**
     * 获取语言数组
     *
     * @param value
     * @return
     */
    private JSONArray getLangArray(String value) {
        JSONArray jsonArray = new JSONArray();
        jsonArray.add(getLangObject(value));
        return jsonArray;
    }

    /**
     * 将系统控件转成企微控件
     *
     * @param controlList
     * @return
     */
    private JSONArray getControls(List<ApproveTemplateControlEntity> controlList) {
        JSONArray controls = new JSONArray();
        for (ApproveTemplateControlEntity entity : controlList) {
            JSONObject controlObject = new JSONObject();
            // 1、property属性
            JSONObject property = new JSONObject()
                    .fluentPut("control", entity.getControl())
                    .fluentPut("id", entity.getOuterControlId())
                    .fluentPut("title", getLangArray(entity.getName()))
                    .fluentPut("placeholder", getLangArray(entity.getDescription()))
                    .fluentPut("require", entity.getIsRequire())
                    .fluentPut("un_print", entity.getIsPrint());
            controlObject.put("property", property);
            // 2、config属性
            JSONObject configObject = new JSONObject();
            String control = entity.getControl();
            // 2.1、日期/日期+时间控件
            if (ControlEnum.DATE.getCode().equals(control)) {
                configObject.put("date", new JSONObject().fluentPut("type", entity.getControlTwo()));
            } else if (ControlEnum.SELECTOR.getCode().equals(control)) {
                // 2.2、单选/多选控件
                JSONObject selector = new JSONObject();
                selector.put("type", entity.getControlTwo());
                JSONArray options = new JSONArray();
                List<ApproveControlOptionDTO> optionList = entity.getOptions();
                for (ApproveControlOptionDTO dto : optionList) {
                    options.add(new JSONObject().fluentPut("key", dto.getKey()).fluentPut("value", getLangObject(dto.getValue())));
                }
                selector.put("options", options);
                configObject.put("selector", selector);
            } else if (ControlEnum.TIPS.getCode().equals(control)) {
                // 2.3、说明文字控件
                String s = "{\"tips\":{\"tips_content\":[{\"text\":{\"sub_text\":[{\"type\":1,\"content\":{\"plain_text\":{\"content\":\" "
                        + entity.getDescription() + "\"}}}]},\"lang\":\"zh_CN\"}]}}";
                configObject = JSONObject.parseObject(s);
            } else if (ControlEnum.FILE.getCode().equals(control)) {
                // 2.4、附件控件
                configObject.put("file", new JSONObject().fluentPut("is_only_photo", 0));
            } else if (ControlEnum.TABLE.getCode().equals(control)) {
                // 2.5、明细控件
                JSONObject table = new JSONObject();
                table.put("print_format", entity.getIsPrint());
                table.put("children", getControls(entity.getChildren()));
                configObject.put("table", table);
            }
            controlObject.put("config", configObject);
            controls.add(controlObject);
        }
        return controls;
    }

    /**
     * 同步企微模板到系统
     * https://developer.work.weixin.qq.com/document/path/97437
     *
     * @param dto
     * @throws ClientException
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void syncTemplateFromWeChat(ApproveOuterTemplateDTO dto) throws ClientException {
        String outerTemplateId = dto.getOuterTemplateId();
        if (StringUtils.isBlank(outerTemplateId)) {
            throw new ResponseException("外部系统模板ID不能为空");
        }
        // 1、查询企微模板信息
        JSONObject jsonObject = weChatApproveManager.getTemplateDetail(outerTemplateId);
        String name = getLangValue(jsonObject.getJSONArray("template_names"));
        // 2、更新模板
        ApproveTemplateEntity entity = this.lambdaQuery().eq(ApproveTemplateEntity::getOuterTemplateId, outerTemplateId).one();
        entity.setName(name);
        entity.setUpdateBy(dto.getUserName());
        entity.setUpdateTime(new Date());
        this.updateById(entity);
        // 3、更新控件
        JSONArray controls = jsonObject.getJSONObject("template_content").getJSONArray("controls");
        List<ApproveTemplateControlEntity> controlList = getControlList(controls, entity.getId());
        entity.setControlList(controlList);
        approveTemplateControlService.add(entity);
    }

    /**
     * 获取语言数组里的值
     *
     * @param jsonArray
     * @return
     */
    private String getLangValue(JSONArray jsonArray) {
        if (jsonArray == null || jsonArray.isEmpty()) {
            return null;
        }
        JSONObject jsonObject = jsonArray.getJSONObject(0);
        if (jsonObject == null) {
            return null;
        }
        return jsonObject.getString("text");
    }

    /**
     * 将企微控件转成系统控件
     *
     * @param controls
     * @param templateId
     * @return
     */
    private List<ApproveTemplateControlEntity> getControlList(JSONArray controls, Integer templateId) {
        List<ApproveTemplateControlEntity> controlList = new ArrayList<>();
        for (int i = 0; i < controls.size(); i++) {
            JSONObject controlObject = controls.getJSONObject(i);
            // 1、property属性
            JSONObject property = controlObject.getJSONObject("property");
            String outerControlId = property.getString("id");
            ApproveTemplateControlEntity controlEntity = approveTemplateControlService.lambdaQuery()
                    .eq(ApproveTemplateControlEntity::getTemplateId, templateId)
                    .eq(ApproveTemplateControlEntity::getOuterControlId, outerControlId)
                    .one();
            if (controlEntity == null) {
                controlEntity = new ApproveTemplateControlEntity();
                controlEntity.setIsOuterAdd(Boolean.TRUE);
            }
            controlEntity.setControl(property.getString("control"));
            controlEntity.setOuterControlId(outerControlId);
            controlEntity.setName(getLangValue(property.getJSONArray("title")));
            controlEntity.setDescription(getLangValue(property.getJSONArray("placeholder")));
            controlEntity.setIsRequire(property.getInteger("require"));
            controlEntity.setIsPrint(property.getInteger("un_print"));
            // 2、config属性
            JSONObject config = controlObject.getJSONObject("config");
            String control = controlEntity.getControl();
            // 2.1、日期/日期+时间控件
            if (ControlEnum.DATE.getCode().equals(control)) {
                String controlTwo = config.getJSONObject("date").getString("type");
                controlEntity.setControlTwo(controlTwo);
            } else if (ControlEnum.SELECTOR.getCode().equals(control)) {
                // 2.2、单选/多选控件
                String controlTwo = config.getJSONObject("selector").getString("type");
                controlEntity.setControlTwo(controlTwo);
                JSONArray options = config.getJSONObject("selector").getJSONArray("options");
                List<ApproveControlOptionDTO> optionList = new ArrayList<>();
                for (int j = 0; j < options.size(); j++) {
                    JSONObject option = options.getJSONObject(j);
                    String key = option.getString("key");
                    String value = getLangValue(option.getJSONArray("value"));
                    optionList.add(ApproveControlOptionDTO.builder().key(key).value(value).build());
                }
                controlEntity.setOptions(optionList);
            } else if (ControlEnum.TIPS.getCode().equals(control)) {
                // 2.3、说明文字控件
                String description = config.getJSONObject("tips").getJSONArray("tips_content").getJSONObject(0)
                        .getJSONObject("text").getJSONArray("sub_text").getJSONObject(0)
                        .getJSONObject("content").getJSONObject("plain_text").getString("content");
                controlEntity.setDescription(description);
            } else if (ControlEnum.TABLE.getCode().equals(control)) {
                // 2.4、明细控件
                Integer isPrint = config.getJSONObject("table").getInteger("print_format");
                controlEntity.setIsPrint(isPrint);
                JSONArray children = config.getJSONObject("table").getJSONArray("children");
                // 获取子控件
                List<ApproveTemplateControlEntity> childrenList = getControlList(children, templateId);
                controlEntity.setChildren(childrenList);
            }
            controlList.add(controlEntity);
        }
        return controlList;
    }

    /**
     * 提交企微审批
     * <a href="https://developer.work.weixin.qq.com/document/path/91853">...</a>
     *
     * @param dto
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public String wechatApprove(SubmitApproveDTO dto) {
        ApproveTemplateEntity templateEntity = this.getTemplateDetail(dto.getFullPathCode());
        if (templateEntity == null) {
            throw new ResponseException("该节点不存在审批模板");
        }
        ApproveDockingConfigEntity entity = approveDockingConfigService.getDockingConfig(IsApproveEnum.WECHAT.getCodeStr());
        if (StringUtils.isBlank(entity.getSubmitApproveUser())) {
            throw new ResponseException("未配置提交审批申请人账号");
        }
        // 1、构造审批对象
        CommitApprovalApplyParam commitApprovalApplyParam = new CommitApprovalApplyParam();
        commitApprovalApplyParam.setTemplate_id(templateEntity.getOuterTemplateId());
        commitApprovalApplyParam.setCreator_userid(entity.getSubmitApproveUser());
        commitApprovalApplyParam.setUse_template_approver(1);

        ApplyData applyData = new ApplyData();
        JsonNode jsonNode = JacksonUtil.convertObject(dto.getOrderObject(), JsonNode.class);
        String sp_no;
        List<Summary> summaryList = new ArrayList<>(SUMMARY_COUNT);

        // 2、设置控件内容
        List<Content> contentList = getContentList(templateEntity.getControlList(), jsonNode, summaryList);
        applyData.setContents(contentList);
        commitApprovalApplyParam.setApply_data(applyData);
        commitApprovalApplyParam.setSummary_list(summaryList);
        try {
            // 3、提交企微审批
            sp_no = weChatApproveManager.commitApprovalApply(commitApprovalApplyParam).getString("sp_no");
            if (StringUtils.isEmpty(sp_no)) {
                throw new ResponseException("提交系统外部的审批单失败");
            }
            // 4、添加审批记录
            this.addWeChatApproveRecord(dto, sp_no);
        } catch (Exception e) {
            log.error("提交审批入参：" + JacksonUtil.toJSONString(commitApprovalApplyParam));
            log.error("提交系统外部的审批单失败：", e);
            throw new ResponseException("提交系统外部的审批单失败");
        }
        return sp_no;
    }

    /**
     * 设置控件内容
     *
     * @param controlList
     * @param jsonNode
     * @return
     */
    private List<Content> getContentList(List<ApproveTemplateControlEntity> controlList, JsonNode jsonNode, List<Summary> summaryList) {
        List<Content> contentList = new ArrayList<>();
        // 明细控件之间的序号
        Integer tableSeq = 1;
        ApproveFullPathCodeDTO pathCodeDTO = ApproveFullPathCodeDTO.builder().fullPathCode(controlList.get(0).getFullPathCode()).build();
        List<ApproveNodeModuleEntity> nodeModule = approveNodeModuleService.getNodeModule(pathCodeDTO);
        for (ApproveTemplateControlEntity controlEntity : controlList) {
            String control = controlEntity.getControl();
            String controlTwo = controlEntity.getControlTwo();
            String controlName = controlEntity.getName();
            // 1、审批申请详情
            Content content = new Content();
            content.setId(controlEntity.getOuterControlId());
            content.setControl(control);

            // 2、控件值
            Value value = new Value();
            String controlValue = null;
            List<Value.File> files = null;
            // 2.1、明细控件
            if (ControlEnum.TABLE.getCode().equals(control)) {
                // 第一个明细控件对应第二个模块
                ApproveNodeModuleEntity moduleEntity = nodeModule.get(tableSeq);
                String valueSource = Objects.isNull(moduleEntity) ? null : moduleEntity.getValueSource();
                // 获取明细控件值
                value = getTableValue(jsonNode, controlEntity, valueSource, summaryList);
                content.setValue(value);
                contentList.add(content);
                tableSeq++;
                continue;
            } else if (ControlEnum.FILE.getCode().equals(control)) {
                // 附件上传企微并获取值
                files = getAppendixValue(jsonNode, controlEntity.getFieldCode());
            } else {
                // 从json对象中获取实际值
                controlValue = JacksonUtil.getStringValue(jsonNode, controlEntity.getFieldCode());
            }
            // 2.2其他控件
            // 必填校验
            if (Integer.valueOf(1).equals(controlEntity.getIsRequire())) {
                if (StringUtils.isBlank(controlEntity.getFieldCode())) {
                    throw new ResponseException(controlName + "控件必填，未与业务字段关联");
                }
                // 附件
                if (ControlEnum.FILE.getCode().equals(control)) {
                    if (CollectionUtils.isEmpty(files)) {
                        throw new ResponseException(controlName + "控件必填，对应单据的" + controlEntity.getFieldName() + "字段值为空");
                    }
                } else {
                    if (StringUtils.isBlank(controlValue)) {
                        throw new ResponseException(controlName + "控件必填，对应单据的" + controlEntity.getFieldName() + "字段值为空");
                    }
                }
            }
            // 附件
            if (ControlEnum.FILE.getCode().equals(control)) {
                if (CollectionUtils.isEmpty(files)) {
                    continue;
                }
                value.setFiles(files);
                content.setValue(value);
                contentList.add(content);
                continue;
            }
            if (StringUtils.isBlank(controlValue)) {
                //contentList.add(content);
                continue;
            }
            String controlShowValue = controlValue;
            if (ControlEnum.TEXT.getCode().equals(control) || ControlEnum.TEXTAREA.getCode().equals(control)) {
                value.setText(controlValue);
            } else if (ControlEnum.NUMBER.getCode().equals(control)) {
                value.setNew_number(controlValue);
            } else if (ControlEnum.MONEY.getCode().equals(control)) {
                value.setNew_money(controlValue);
            } else if (ControlEnum.DATE.getCode().equals(control)) {
                Value.Date date = new Value.Date();
                date.setType(controlTwo);
                Date s_timestamp;
                if (ApproveControlEnum.DATE_DAY.getCodeTwo().equals(controlTwo)) {
                    s_timestamp = DateUtil.parseDate(controlValue);
                    controlShowValue = DateUtil.dateStr(s_timestamp);
                } else {
                    s_timestamp = DateUtil.parseDateTime(controlValue);
                    controlShowValue = DateUtil.dateTimeStr(s_timestamp);
                }
                if (s_timestamp == null) {
                    throw new ResponseException(controlName + "控件设值错误，未取到时间");
                }
                long timestamp = s_timestamp.getTime() / 1000;
                date.setS_timestamp(timestamp + "");
                value.setDate(date);
            } else if (ControlEnum.SELECTOR.getCode().equals(control)) {
                Value.Selector selector = new Value.Selector();
                selector.setType(controlTwo);
                List<ApproveControlOptionDTO> allOptions = controlEntity.getOptions();
                List<Value.Option> options = new ArrayList<>();
                // 单选
                if (ApproveControlEnum.SELECTOR_SINGLE.getCodeTwo().equals(controlTwo)) {
                    for (ApproveControlOptionDTO optionDto : allOptions) {
                        if (controlValue.equals(optionDto.getValue())) {
                            Value.Option option = new Value.Option();
                            option.setKey(optionDto.getKey());
                            options.add(option);
                            break;
                        }
                    }
                } else {
                    // 多选
                    Set<String> collect = Arrays.stream(controlValue.split(Constants.SEP)).collect(Collectors.toSet());
                    for (ApproveControlOptionDTO optionDto : allOptions) {
                        if (collect.contains(optionDto.getValue())) {
                            Value.Option option = new Value.Option();
                            option.setKey(optionDto.getKey());
                            options.add(option);
                        }
                    }
                }
                selector.setOptions(options);
                value.setSelector(selector);
            }
            content.setValue(value);
            contentList.add(content);
            if (summaryList.size() < SUMMARY_COUNT) {
                Summary summary = new Summary();
                List<SummaryInfo> summaryInfos = new ArrayList<>();
                SummaryInfo summaryInfo = new SummaryInfo();
                summaryInfo.setText(controlEntity.getName() + "：" + controlShowValue);
                summaryInfo.setLang("zh_CN");
                summaryInfos.add(summaryInfo);
                summary.setSummary_info(summaryInfos);
                summaryList.add(summary);
            }
        }
        return contentList;
    }

    /**
     * 附件上传企微并获取值
     *
     * @param jsonNode
     * @param propertyPath
     * @return
     */
    public List<Value.File> getAppendixValue(JsonNode jsonNode, String propertyPath) {
        List<Value.File> files = new ArrayList<>();
        List<AppendixEntity> appendixEntities = new ArrayList<>();
        // 1、获取附件值
        JsonNode currentValue = JacksonUtil.getValue(jsonNode, propertyPath);
        if (currentValue == null) {
            return files;
        }
        if (currentValue.isObject()) {
            appendixEntities.add(JacksonUtil.nodeToValue(currentValue, AppendixEntity.class));
        } else if (currentValue.isArray()) {
            ArrayNode arrayNode = (ArrayNode) currentValue;
            for (JsonNode node : arrayNode) {
                appendixEntities.add(JacksonUtil.nodeToValue(node, AppendixEntity.class));
            }
        }
        // 2、校验
        if (appendixEntities.size() > 6) {
            throw new ResponseException(RespCodeEnum.DFS_APPROVE_APPENDIX_NUM_ERROR);
        }
        for (AppendixEntity appendixEntity : appendixEntities) {
            String filePath = appendixEntity.getFilePath();
            String fileName = appendixEntity.getFileName();
            if (StringUtils.isBlank(filePath)) {
                throw new ResponseException(RespCodeEnum.DFS_APPROVE_APPENDIX_PATH_ERROR);
            }
            if (StringUtils.isBlank(fileName)) {
                throw new ResponseException(RespCodeEnum.DFS_APPROVE_APPENDIX_NAME_ERROR);
            }
            byte[] bytes;
            try {
                // 3、下载附件
                bytes = fastDfsClientService.getFileStream(filePath);
            } catch (Exception e) {
                log.error("文件下载失败: ", e);
                throw new ResponseException(RespCodeEnum.DFS_APPROVE_APPENDIX_NOT_EXISTS.fmtDes(fileName));
            }
            File tempFile = null;
            try {
                String temFilePath = PathUtils.getAbsolutePath(this.getClass()) + File.separator + "temp" + File.separator + fileName;
                tempFile = new File(temFilePath);
                File parentFile = tempFile.getParentFile();
                if (!tempFile.getParentFile().exists()) {
                    parentFile.mkdirs();
                }
                FileUtils.writeByteArrayToFile(tempFile, bytes);
                // 4、上传文件到企微
                JSONObject uploadFile = weChatApproveManager.uploadFile(tempFile, UploadTypeEnum.FILE.getCode(), fileName);
                Value.File file = new Value.File();
                file.setFile_id(uploadFile.getString("media_id"));
                files.add(file);
            } catch (ClientException e) {
                log.error("文件上传企微失败: ", e);
                throw new ResponseException(e.getMessage());
            } catch (Exception e) {
                log.error("文件上传企微失败: ", e);
                throw new ResponseException(RespCodeEnum.DFS_APPROVE_APPENDIX_UPLOAD_WECHAT_ERROR);
            } finally {
                // 删除临时文件
                if (tempFile != null && tempFile.exists()) {
                    tempFile.delete();
                }
            }
        }
        return files;
    }

    /**
     * 获取明细控件值
     *
     * @param jsonNode
     * @param controlEntity
     * @return
     */
    private Value getTableValue(JsonNode jsonNode, ApproveTemplateControlEntity controlEntity, String valueSource, List<Summary> summaryList) {
        Value value = new Value();
        // 从json对象中获取实际值，若明细控件对应的模块未配置取值来源，则从整个单据对象中取值
        JsonNode controlValue;
        if (StringUtils.isNotBlank(valueSource)) {
            controlValue = JacksonUtil.getValue(jsonNode, valueSource);
        } else {
            controlValue = jsonNode;
        }
        if (controlValue == null) {
            return value;
        }
        List<ChildrenValue> children = new ArrayList<>();
        ArrayNode arrayNode = JacksonUtil.newArrayNode();
        if (controlValue.isObject()) {
            arrayNode.add(controlValue);
        } else {
            arrayNode = (ArrayNode) controlValue;
        }
        for (JsonNode node : arrayNode) {
            // 获取子控件值
            List<Content> list = getContentList(controlEntity.getChildren(), node, summaryList);
            ChildrenValue childrenValue = new ChildrenValue();
            childrenValue.setList(list);
            children.add(childrenValue);
            value.setChildren(children);
        }
        return value;
    }

    /**
     * 添加企微审批记录
     *
     * @param dto
     * @param spNo
     */
    private void addWeChatApproveRecord(SubmitApproveDTO dto, String spNo) {
        // 1、去除上一轮未审批数据
        approveRecordService.lambdaUpdate().eq(ApproveRecordEntity::getOuterApproveNumber, spNo)
                .eq(ApproveRecordEntity::getApproveType, IsApproveEnum.WECHAT.getCode())
                .eq(ApproveRecordEntity::getApprovalStatus, WechatApprovalStatusEnum.TO_BE_APPROVAL.getCode())
                .remove();
        // 2、提交记录
        ApproveRecordEntity submitEntity = getSubmitRecordEntity(dto);
        submitEntity.setOuterApproveNumber(spNo);
        approveRecordService.save(submitEntity);
        List<ApproveRecordUserEntity> recordUserEntities = approveRecordUserService.buildRecordUsers(Collections.singletonList(submitEntity));
        approveRecordUserService.saveBatch(recordUserEntities);
        // 3、同步企微审批记录
        approveRecordService.syncWeChatApproveRecord(spNo);
    }

    @Override
    public String wechatUpload(MultipartFile multipartFile, String type) {
        File file = null;
        try {
            file = new File(Objects.requireNonNull(multipartFile.getOriginalFilename()));
            FileUtils.copyInputStreamToFile(multipartFile.getInputStream(), file);
            JSONObject uploadFile = weChatApproveManager.uploadFile(file, type, multipartFile.getOriginalFilename());
            return uploadFile.getString("media_id");
        } catch (Exception e) {
            throw new ResponseException(e.getMessage());
        } finally {
            // 删除临时文件
            if (file != null) {
                file.delete();
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public String submitApprove(SubmitApproveDTO dto) {
        Integer approveType = dto.getApproveType();
        // 若未指定，则取审批配置的值
        if (approveType == null) {
            approveType = approveNodeConfigService.getApproveConfig(dto.getFullPathCode());
            dto.setApproveType(approveType);
        }
        if (IsApproveEnum.SYSTEM.getCode().equals(approveType)) {
            // 系统审批
            return this.systemApprove(dto);
        } else if (IsApproveEnum.WECHAT.getCode().equals(approveType)) {
            // 企微审批
            return this.wechatApprove(dto);
            //this.addWeChatApproveRecord(dto, dto.getApproverId());
        }
        return "";
    }

    /**
     * 系统审批
     *
     * @param dto
     * @return
     */
    private String systemApprove(SubmitApproveDTO dto) {
        String approver = userService.getNicknameByUsername(dto.getApproverId());
        if (StringUtils.isBlank(approver)) {
            throw new ResponseException(RespCodeEnum.DFS_APPROVE_USER_NOT_EXISTS);
        }
        // 添加审批记录
        List<ApproveRecordEntity> list = new ArrayList<>();
        ApproveRecordEntity submitEntity = getSubmitRecordEntity(dto);
        list.add(submitEntity);
        // 下节点审批中记录
        ApproveRecordEntity underApproval = JacksonUtil.convertObject(submitEntity, ApproveRecordEntity.class);
        underApproval.setApproverId(dto.getApproverId());
        underApproval.setApprover(approver);
        underApproval.setApprovalStatus(WechatApprovalStatusEnum.UNDER_APPROVAL.getCode());
        underApproval.setApprovalTime(null);
        underApproval.setProcessNode(Constant.APPROVE_NODE_APPROVE);
        underApproval.setNodeApproveType(null);
        list.add(underApproval);
        approveRecordService.saveBatch(list);
        List<ApproveRecordUserEntity> recordUserEntities = approveRecordUserService.buildRecordUsers(list);
        approveRecordUserService.saveBatch(recordUserEntities);
        return "";
    }

    /**
     * 获取提交审批记录实体
     *
     * @param dto
     * @return
     */
    private ApproveRecordEntity getSubmitRecordEntity(SubmitApproveDTO dto) {
        String userName = dto.getUserName();
        String nickname = userService.getNicknameByUsername(userName);
        Date now = new Date();
        UUID uuid = UUID.randomUUID();
        ApproveNodeConfigEntity entity = approveNodeConfigService.getEntity(dto.getFullPathCode());
        if (entity == null) {
            throw new ResponseException(RespCodeEnum.DFS_APPROVE_NODE_NOT_EXISTS);
        }
        // 添加审批记录
        return ApproveRecordEntity.builder()
                .fullPathCode(dto.getFullPathCode())
                .orderNumber(dto.getOrderNumber())
                .approveType(dto.getApproveType())
                .approverId(userName)
                .approver(nickname)
                .approvalStatus(WechatApprovalStatusEnum.SUBMITTED.getCode())
                .approvalTime(now)
                .processNode(entity.getName() + Constant.APPROVE_NODE_SUBMIT)
                .uuid(uuid.toString())
                .createBy(userName)
                .createTime(now)
                .updateBy(userName)
                .updateTime(now)
                .build();
    }

}

package com.yelink.dfs.service.impl.barcode;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfscommon.constant.dfs.barcode.BarCodeRuleStateEnum;
import com.yelink.dfs.entity.common.ExtApiConfig;
import com.yelink.dfs.entity.common.ExtRequestReq;
import com.yelink.dfs.open.v2.common.config.vo.MaterialExtendUsingFieldVO;
import com.yelink.dfs.mapper.barcode.LabelMapper;
import com.yelink.dfs.open.v1.barcode.dto.LabelTypeByAppDTO;
import com.yelink.dfs.open.v2.label.dto.LabelPrintSelectDTO;
import com.yelink.dfs.open.v2.label.dto.LabelQueryDTO;
import com.yelink.dfs.open.v2.label.vo.LabelPrintDTO;
import com.yelink.dfs.service.barcode.LabelInfoConfigService;
import com.yelink.dfs.service.barcode.LabelModuleConfigService;
import com.yelink.dfs.service.barcode.LabelService;
import com.yelink.dfs.service.barcode.LabelTypeConfigService;
import com.yelink.dfs.service.barcode.LabelTypeInfoRelateConfigService;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.common.config.FormFieldConfigService;
import com.yelink.dfs.service.common.config.FormFieldRuleConfigService;
import com.yelink.dfs.service.product.MaterialTypeConfigFieldService;
import com.yelink.dfs.utils.ExtApiUtil;
import com.yelink.dfs.utils.SpringUtil;
import com.yelink.dfs.utils.SqlUtil;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.DictConstant;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.barcode.LabelTypeEnum;
import com.yelink.dfscommon.dto.common.config.FullRouteCodeDTO;
import com.yelink.dfscommon.dto.dfs.RuleInfoDTO;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import com.yelink.dfscommon.entity.dfs.FormFieldConfigEntity;
import com.yelink.dfscommon.entity.dfs.FormFieldRuleConfigEntity;
import com.yelink.dfscommon.entity.dfs.barcode.LabelEntity;
import com.yelink.dfscommon.entity.dfs.barcode.LabelInfoAddDTO;
import com.yelink.dfscommon.entity.dfs.barcode.LabelInfoConfigEntity;
import com.yelink.dfscommon.entity.dfs.barcode.LabelModuleConfigEntity;
import com.yelink.dfscommon.entity.dfs.barcode.LabelTypeConfigEntity;
import com.yelink.dfscommon.entity.dfs.barcode.LabelTypeInfoRelateConfigEntity;
import com.yelink.dfscommon.entity.dfs.barcode.PrintDTO;
import com.yelink.dfscommon.entity.dfs.barcode.PrintOptionDTO;
import com.yelink.dfscommon.pojo.Result;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-08-04 17:44
 */
@Slf4j
@Service
public class LabelServiceImpl extends ServiceImpl<LabelMapper, LabelEntity> implements LabelService {

    @Resource
    private LabelTypeInfoRelateConfigService labelTypeInfoRelateConfigService;
    @Resource
    private LabelInfoConfigService labelInfoConfigService;
    @Resource
    private LabelTypeConfigService labelTypeConfigService;
    @Resource
    private LabelModuleConfigService labelModuleConfigService;
    @Resource
    private FormFieldConfigService formFieldConfigService;
    @Lazy
    @Resource
    private FormFieldRuleConfigService formFieldRuleConfigService;
    @Resource
    private MaterialTypeConfigFieldService materialTypeConfigFieldService;

    @Override
    public Page<LabelEntity> getList(Integer current, Integer size, String codeType, String ruleName) {

        QueryWrapper<LabelEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda()
                .eq(StringUtils.isNotBlank(codeType), LabelEntity::getCodeType, codeType)
                .like(StringUtils.isNotBlank(ruleName), LabelEntity::getRuleName, ruleName)
                .orderByAsc(LabelEntity::getSort)
                .orderByDesc(LabelEntity::getCreateTime)
                .orderByDesc(LabelEntity::getRuleId);
        Page<LabelEntity> page = new Page<>();
        if (current == null || size == null) {
            List<LabelEntity> list = this.list(wrapper);
            page.setRecords(list).setTotal(list.size()).setCurrent(1).setSize(list.size());
        } else {
            page = this.page(new Page<>(current, size), wrapper);
        }
        page.getRecords().stream()
                .forEach(o -> {
                    // 为防止前端下载html资源过大，这里需清空html
                    o.setHtml(null);
                    o.setCodeTypeName(LabelTypeEnum.getNameByCode(o.getCodeType()));
                });
        return page;
    }

    @Override
    public void addTemplate(LabelEntity entity) {
        uniquenessCheck(entity);
        entity.setRuleId(null);
        entity.setState(BarCodeRuleStateEnum.CREATED.getCode());
        this.save(entity);
    }

    @Override
    public List<RuleInfoDTO> getMaterialConfigField() {
        List<RuleInfoDTO> list = new ArrayList<>();
        List<MaterialExtendUsingFieldVO> fieldEntities = materialTypeConfigFieldService.listUsing();
        for (MaterialExtendUsingFieldVO fieldEntity : fieldEntities) {
            String field = "${" + fieldEntity.getFieldCode() + "}";
            String testData = fieldEntity.getFieldName();
            PrintOptionDTO optionDTO = PrintOptionDTO.builder().field(field).testData(testData).moduleCode(Constants.LABEL_MATERIAL_EXTEND_FIELD).build();
            RuleInfoDTO ruleInfoDTO = RuleInfoDTO.builder().tid("provider1Module." + fieldEntity.getFieldCode()).title(fieldEntity.getFieldCode()).data(fieldEntity.getFieldName()).type("text").options(optionDTO).build();
            list.add(ruleInfoDTO);
        }
        return list;
    }

    @Override
    public List<RuleInfoDTO> getLabelCodeInfoList(String codeType) {
        List<String> infoList = labelTypeInfoRelateConfigService.lambdaQuery()
                .eq(LabelTypeInfoRelateConfigEntity::getLabelTypeCode, codeType)
                .eq(LabelTypeInfoRelateConfigEntity::getModuleCode, Constants.LABEL_BASE)
                .list().stream()
                .map(LabelTypeInfoRelateConfigEntity::getLabelInfoCode)
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(infoList)) {
            return new ArrayList<>();
        }
        List<LabelInfoConfigEntity> relateConfigEntities = labelInfoConfigService.lambdaQuery().in(LabelInfoConfigEntity::getCode, infoList)
                .eq(LabelInfoConfigEntity::getModuleCode, Constants.LABEL_BASE).list();
        List<RuleInfoDTO> list = new ArrayList<>();
        for (LabelInfoConfigEntity infoConfigEntity : relateConfigEntities) {
            String testData = infoConfigEntity.getName();
            PrintOptionDTO optionDTO = PrintOptionDTO.builder().field(infoConfigEntity.getPlaceholder()).testData(testData).build();
            RuleInfoDTO ruleInfoDTO = RuleInfoDTO.builder().tid("provider1Module." + infoConfigEntity.getCode()).title(infoConfigEntity.getCode()).data(testData).type("text").options(optionDTO).build();
            list.add(ruleInfoDTO);
        }
        return list;
    }

    @Override
    public void addLabelType(LabelTypeConfigEntity entity) {
        // 类型和名称不能重复
        Long codeCount = labelTypeConfigService.lambdaQuery().eq(LabelTypeConfigEntity::getTypeCode, entity.getTypeCode()).count();
        Long nameCount = labelTypeConfigService.lambdaQuery().eq(LabelTypeConfigEntity::getTypeName, entity.getTypeName()).count();
        if (codeCount > 0 || nameCount > 0) {
            throw new ResponseException(RespCodeEnum.LABEL_TYPE_CODE_OR_NAME_IS_REPEAT);
        }
        labelTypeConfigService.save(entity);
    }

    @Override
    public void updateLabelType(LabelTypeConfigEntity entity) {
        // 类型和名称不能重复
        Long codeCount = labelTypeConfigService.lambdaQuery().eq(LabelTypeConfigEntity::getTypeCode, entity.getTypeCode()).count();
        Long nameCount = labelTypeConfigService.lambdaQuery().eq(LabelTypeConfigEntity::getTypeName, entity.getTypeName()).count();
        if (codeCount > 1 || nameCount > 1) {
            throw new ResponseException(RespCodeEnum.LABEL_TYPE_CODE_OR_NAME_IS_REPEAT);
        }
        labelTypeConfigService.lambdaUpdate()
                .eq(LabelTypeConfigEntity::getTypeCode, entity.getTypeCode())
                .set(LabelTypeConfigEntity::getTypeCode, entity.getTypeCode())
                .set(LabelTypeConfigEntity::getTypeName, entity.getTypeName())
                .set(LabelTypeConfigEntity::getOpenUrl, entity.getOpenUrl())
                .set(LabelTypeConfigEntity::getRelateType, entity.getRelateType())
                .update();
    }

    @Override
    public void removeLabelType(String typeCode) {
        // 删除标签类型
        labelTypeConfigService.lambdaUpdate().eq(LabelTypeConfigEntity::getTypeCode, typeCode).remove();
        // 删除标签类型和组成信息的绑定关系
        labelTypeInfoRelateConfigService.lambdaUpdate().eq(LabelTypeInfoRelateConfigEntity::getLabelTypeCode, typeCode).remove();
    }

    @Override
    public void addLabelInfo(LabelInfoConfigEntity entity) {
        // 类型、名称、替换符不能重复
        Long codeCount = labelInfoConfigService.lambdaQuery().eq(LabelInfoConfigEntity::getCode, entity.getCode()).count();
        //Long nameCount = labelInfoConfigService.lambdaQuery().eq(LabelInfoConfigEntity::getName, entity.getName()).count();
        Long placeholderCount = labelInfoConfigService.lambdaQuery().eq(LabelInfoConfigEntity::getPlaceholder, entity.getPlaceholder()).count();
        if (codeCount > 0 || placeholderCount > 0) {
            throw new ResponseException(RespCodeEnum.LABEL_INFO_CODE_OR_NAME_OR_PLACEHOLDER_IS_REPEAT);
        }
        labelInfoConfigService.save(entity);
    }

    @Override
    public void updateLabelInfo(LabelInfoConfigEntity entity) {
        // 类型、名称、替换符不能重复
        Long codeCount = labelInfoConfigService.lambdaQuery().eq(LabelInfoConfigEntity::getCode, entity.getCode()).count();
        //Long nameCount = labelInfoConfigService.lambdaQuery().eq(LabelInfoConfigEntity::getName, entity.getName()).count();
        Long placeholderCount = labelInfoConfigService.lambdaQuery().eq(LabelInfoConfigEntity::getPlaceholder, entity.getPlaceholder()).count();
        if (codeCount > 1 || placeholderCount > 1) {
            throw new ResponseException(RespCodeEnum.LABEL_INFO_CODE_OR_NAME_OR_PLACEHOLDER_IS_REPEAT);
        }
        labelInfoConfigService.lambdaUpdate()
                .eq(LabelInfoConfigEntity::getCode, entity.getCode())
                .set(LabelInfoConfigEntity::getCode, entity.getCode())
                .set(LabelInfoConfigEntity::getName, entity.getName())
                .set(LabelInfoConfigEntity::getPlaceholder, entity.getPlaceholder())
                .set(LabelInfoConfigEntity::getModuleCode, entity.getModuleCode())
                .set(LabelInfoConfigEntity::getFormFieldCode, entity.getFormFieldCode())
                .update();
    }

    @Override
    public void removeLabelInfo(String infoCode) {
        // 删除标签组成信息
        labelInfoConfigService.lambdaUpdate().eq(LabelInfoConfigEntity::getCode, infoCode).remove();
        // 删除标签类型和组成信息的绑定关系
        labelTypeInfoRelateConfigService.lambdaUpdate().eq(LabelTypeInfoRelateConfigEntity::getLabelInfoCode, infoCode).remove();
    }

    @Override
    public void bindLabelTypeInfo(List<LabelTypeInfoRelateConfigEntity> list) {
        // 删除原绑定关系(系统字段不能删除绑定关系)
        List<String> labelInfoList = list.stream().map(LabelTypeInfoRelateConfigEntity::getLabelInfoCode).distinct().collect(Collectors.toList());
        Long count = labelInfoConfigService.lambdaQuery().in(LabelInfoConfigEntity::getCode, labelInfoList).eq(LabelInfoConfigEntity::getIsSysField, true).count();
        if (count > 0) {
            throw new ResponseException(RespCodeEnum.DONT_DELETE_LABEL_SYS_FIELD);
        }
        List<String> labelCodeList = list.stream().map(LabelTypeInfoRelateConfigEntity::getLabelTypeCode).distinct().collect(Collectors.toList());
        labelTypeInfoRelateConfigService.lambdaUpdate().in(LabelTypeInfoRelateConfigEntity::getLabelTypeCode, labelCodeList).remove();
        // 保存绑定关系
        labelTypeInfoRelateConfigService.saveBatch(list);
    }

    @Override
    public PrintDTO getPrintDtoByOpenApi(PrintDTO printDTO) {
        // 调用对外接口
        String outUrl = labelTypeConfigService.getOutUrlByTypeCode(printDTO.getRuleType());
        if (StringUtils.isBlank(outUrl)) {
            return printDTO;
        }
        try {
            ExtApiConfig extApiConfig = new ExtApiConfig();
            extApiConfig.setPath(outUrl);
            ExtRequestReq req = ExtRequestReq.builder().extApiConfig(extApiConfig).body(printDTO).build();
            JSONObject res = ExtApiUtil.call(req);
            if (res == null) {
                throw new ResponseException("调用第三方接口失败");
            }
            return ExtApiUtil.generateResult(JSONArray.parseObject(res.toJSONString(), new TypeReference<Result<PrintDTO>>() {
            }));
        } catch (Exception e) {
            log.error("调用第三方接口失败");
            return printDTO;
        }
    }

    @Override
    public void addAndBindLabelInfo(LabelInfoAddDTO dto) {
        // 新增标签组成信息
        addLabelInfo(dto.getInfoConfigEntity());
        // 绑定标签类型和组成信息的对应关系
        LabelTypeInfoRelateConfigEntity relateConfigEntity = LabelTypeInfoRelateConfigEntity.builder()
                .labelTypeCode(dto.getLabelTypeCode())
                .labelInfoCode(dto.getInfoConfigEntity().getCode())
                .build();
        bindLabelTypeInfo(Stream.of(relateConfigEntity).collect(Collectors.toList()));
    }

    @Override
    public void addAppLabelType(LabelTypeByAppDTO appDTO) {
        DictEntity build = DictEntity.builder()
                .code(appDTO.getTypeCode())
                .name(appDTO.getTypeName())
                .type(appDTO.getParentTypeCode())
                .des(DictConstant.BAR_CODE_PRINT_TYPE)
                .build();
        DictService dictService = SpringUtil.getBean(DictService.class);
        Long count = dictService.lambdaQuery().eq(DictEntity::getDes, DictConstant.BAR_CODE_PRINT_TYPE)
                .eq(DictEntity::getCode, appDTO.getTypeCode())
                .eq(DictEntity::getName, appDTO.getTypeName())
                .eq(DictEntity::getType, appDTO.getParentTypeCode())
                .count();
        if (count > 0) {
            throw new ResponseException(RespCodeEnum.EXIST_LABEL_BY_APP.fmtDes(appDTO.getParentTypeCode(), appDTO.getTypeName()));
        }
        dictService.save(build);
    }

    /**
     * 唯一性校验(名称,编号不能重复)
     */
    private void uniquenessCheck(LabelEntity entity) {
        if (StringUtils.isAnyBlank(entity.getRuleCode(), entity.getRuleName())) {
            throw new ResponseException(RespCodeEnum.BAR_CODE_RULE_CODE_OR_NAME_IS_NOT_NULL);
        }
        // 编码不能重复
        LabelEntity ruleEntity = this.lambdaQuery().eq(LabelEntity::getRuleCode, entity.getRuleCode()).one();
        if (ruleEntity != null) {
            throw new ResponseException(RespCodeEnum.BAR_CODE_RULE_CODE_IS_EXIST);
        }
        // 同个类型下的名称不能重复
        Long count = this.lambdaQuery().eq(LabelEntity::getRuleName, entity.getRuleName()).eq(LabelEntity::getCodeType, entity.getCodeType()).count();
        if (count > 0) {
            throw new ResponseException(RespCodeEnum.BAR_CODE_RULE_NAME_IS_EXIST);
        }
    }

    @Override
    public List<LabelModuleConfigEntity> getLabelCodeInfoTree(String codeType) {
        List<LabelModuleConfigEntity> list = labelModuleConfigService.lambdaQuery().eq(LabelModuleConfigEntity::getTypeCode, codeType).list();
        for (LabelModuleConfigEntity moduleConfig : list) {
            String moduleCode = moduleConfig.getModuleCode();
            // 1、物料扩展字段
            if (Constants.LABEL_MATERIAL_EXTEND_FIELD.equals(moduleCode)) {
                moduleConfig.setRuleInfoDtos(this.getMaterialConfigField());
                continue;
            } else if (Constants.LABEL_BATCH_EXTEND_FIELD.equals(moduleCode)) {
                // 2、批次扩展字段
                this.getBatchExtendFields(moduleConfig);
                continue;
            }
            // 3、其他模块
            // 3.1、查询模块下的字段
            List<LabelInfoConfigEntity> infoConfigList;
            if (Boolean.FALSE.equals(moduleConfig.getHaveAllField())) {
                List<String> infoCodes = labelTypeInfoRelateConfigService.lambdaQuery()
                        .eq(LabelTypeInfoRelateConfigEntity::getLabelTypeCode, codeType)
                        .eq(LabelTypeInfoRelateConfigEntity::getModuleCode, moduleCode)
                        .list().stream()
                        .map(LabelTypeInfoRelateConfigEntity::getLabelInfoCode)
                        .collect(Collectors.toList());
                if (CollectionUtils.isEmpty(infoCodes)) {
                    moduleConfig.setRuleInfoDtos(new ArrayList<>());
                    continue;
                }
                infoConfigList = labelInfoConfigService.lambdaQuery().in(LabelInfoConfigEntity::getCode, infoCodes)
                        .eq(LabelInfoConfigEntity::getModuleCode, moduleCode).list();
            } else {
                infoConfigList = labelInfoConfigService.lambdaQuery().eq(LabelInfoConfigEntity::getModuleCode, moduleCode).list();
            }
            // 3.2、查询表单自定义名称
            Map<String, String> customFieldMap = new HashMap<>();
            if (StringUtils.isNotBlank(moduleConfig.getFormFullPathCode())) {
                customFieldMap = formFieldConfigService.lambdaQuery()
                        .eq(FormFieldConfigEntity::getFullPathCode, moduleConfig.getFormFullPathCode())
                        .eq(FormFieldConfigEntity::getTypeCode, DictConstant.CUSTOM_FIELD)
                        .eq(FormFieldConfigEntity::getModuleCode, Constants.BASE_FIELD)
                        .list()
                        .stream().collect(Collectors.toMap(FormFieldConfigEntity::getFieldCode, FormFieldConfigEntity::getFieldName));
            }
            // 3.3、构造标签打印对象
            List<RuleInfoDTO> ruleInfoDtos = new ArrayList<>();
            for (LabelInfoConfigEntity infoConfigEntity : infoConfigList) {
                String testData = infoConfigEntity.getName();
                String fieldCustomName = customFieldMap.get(infoConfigEntity.getFormFieldCode());
                if (StringUtils.isNotBlank(fieldCustomName)) {
                    // 展示自定义名称
                    testData = fieldCustomName;
                }
                PrintOptionDTO optionDTO = PrintOptionDTO.builder().field(infoConfigEntity.getPlaceholder()).testData(testData).moduleCode(infoConfigEntity.getModuleCode()).build();
                RuleInfoDTO ruleInfoDTO = RuleInfoDTO.builder().tid("provider1Module." + infoConfigEntity.getCode()).title(infoConfigEntity.getCode()).data(testData).type("text").options(optionDTO).build();
                ruleInfoDtos.add(ruleInfoDTO);
            }
            moduleConfig.setRuleInfoDtos(ruleInfoDtos);
        }
        return list;
    }

    /**
     * 设置批次扩展字段
     *
     * @param moduleConfig
     */
    private void getBatchExtendFields(LabelModuleConfigEntity moduleConfig) {
        // 查询表单配置
        FullRouteCodeDTO dto = FullRouteCodeDTO.builder().fullPathCode(moduleConfig.getFormFullPathCode()).build();
        List<FormFieldRuleConfigEntity> configEntities = formFieldRuleConfigService.detailRuleByFullPathCode(dto);
        // 批次扩展字段
        List<FormFieldRuleConfigEntity> batchExtendFields = configEntities.stream()
                .filter(o -> Constants.BATCH_FIELD.equals(o.getModuleCode()) && Boolean.TRUE.equals(o.getIsDynamicAdd()))
                .collect(Collectors.toList());
        List<RuleInfoDTO> ruleInfoDtos = new ArrayList<>();
        for (FormFieldRuleConfigEntity configEntity : batchExtendFields) {
            String fieldCode = "barCodeEntity.extendMap." + configEntity.getFieldCode();
            String field = "${" + fieldCode + "}";
            String testData = StringUtils.isNotBlank(configEntity.getFieldCustomName()) ? configEntity.getFieldCustomName() : configEntity.getFieldDefaultName();
            PrintOptionDTO optionDTO = PrintOptionDTO.builder().field(field).testData(testData).moduleCode(Constants.LABEL_BATCH_EXTEND_FIELD).build();
            RuleInfoDTO ruleInfoDTO = RuleInfoDTO.builder().tid("provider1Module." + fieldCode).title(fieldCode).data(testData).type("text").options(optionDTO).build();
            ruleInfoDtos.add(ruleInfoDTO);
        }
        moduleConfig.setRuleInfoDtos(ruleInfoDtos);
    }

    @Override
    public Page<LabelEntity> getList(LabelQueryDTO dto) {
        String sql = SqlUtil.getSql(dto);
        Page<LabelEntity> page = this.baseMapper.getList(sql, dto.getPage());
        return page;
    }

    @Override
    public LabelPrintDTO convertPrinterTemplate(LabelPrintSelectDTO dto) {
        LabelEntity labelEntity = this.lambdaQuery().eq(LabelEntity::getRuleCode, dto.getRuleCode()).one();
        if (labelEntity == null) {
            throw new ResponseException(RespCodeEnum.NOT_FIND_BAR_CODE_RULE);
        }
        // 获取打印模板, 替换打印模板里${ }的数据
        LabelPrintDTO printDTO = JSON.parseObject(labelEntity.getContent(), LabelPrintDTO.class);
        List<LabelPrintDTO.ParamDto.Content> printElements = printDTO.getPanels().get(0).getPrintElements();
        for (LabelPrintDTO.ParamDto.Content content : printElements) {
            String data = content.getOptions().getTitle();
            if (StringUtils.isBlank(data)) {
                continue;
            }
            content.getOptions().setTitle(data);
            // 字体大小如果为空,则设置默认值
            if (content.getOptions().getFontSize() == null) {
                content.getOptions().setFontSize(9.0);
            }
        }
        return LabelPrintDTO.builder()
                .ruleType(labelEntity.getCodeType())
                .ruleCode(labelEntity.getRuleCode())
                .panels(printDTO.getPanels())
                .build();
    }

}

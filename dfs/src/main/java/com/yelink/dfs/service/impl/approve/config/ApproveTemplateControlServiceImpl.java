package com.yelink.dfs.service.impl.approve.config;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.approve.config.ApproveNodeFieldEntity;
import com.yelink.dfs.entity.approve.config.ApproveTemplateControlEntity;
import com.yelink.dfs.entity.approve.config.ApproveTemplateEntity;
import com.yelink.dfs.entity.approve.config.dto.ApproveControlOptionDTO;
import com.yelink.dfs.mapper.approve.config.ApproveTemplateControlMapper;
import com.yelink.dfs.service.approve.config.ApproveNodeFieldService;
import com.yelink.dfs.service.approve.config.ApproveTemplateControlService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.approve.config.ApproveControlEnum;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.wechat.core.constant.ControlEnum;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-11-16 15:49
 */
@Service
public class ApproveTemplateControlServiceImpl extends ServiceImpl<ApproveTemplateControlMapper, ApproveTemplateControlEntity> implements ApproveTemplateControlService {

    @Resource
    private ApproveNodeFieldService approveNodeFieldService;

    @Override
    public List<ApproveTemplateControlEntity> getControlList(Integer templateId) {
        List<ApproveTemplateControlEntity> allList = this.lambdaQuery().eq(ApproveTemplateControlEntity::getTemplateId, templateId).list();
        // 展示名称
        showName(allList);
        Map<String, List<ApproveTemplateControlEntity>> childrenMap = allList.stream().collect(Collectors.groupingBy(ApproveTemplateControlEntity::getParentOuterControlId));
        // 获取第一级控件
        List<ApproveTemplateControlEntity> firstList = childrenMap.get("");
        firstList.sort(Comparator.comparing(ApproveTemplateControlEntity::getSeq));
        for (ApproveTemplateControlEntity entity : firstList) {
            // 设置明细子控件
            if (ControlEnum.TABLE.getCode().equals(entity.getControl())) {
                List<ApproveTemplateControlEntity> children = childrenMap.get(entity.getOuterControlId());
                children.sort(Comparator.comparing(ApproveTemplateControlEntity::getSeq));
                entity.setChildren(children);
            }
        }
        return firstList;
    }

    /**
     * 展示名称
     *
     * @param list
     */
    private void showName(List<ApproveTemplateControlEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        List<String> fullPathCodes = list.stream().map(ApproveTemplateControlEntity::getFullPathCode).distinct().collect(Collectors.toList());
        Map<String, String> fieldNameMap = approveNodeFieldService.lambdaQuery().in(ApproveNodeFieldEntity::getFullPathCode, fullPathCodes).list()
                .stream().collect(Collectors.toMap(ApproveNodeFieldEntity::getKey, ApproveNodeFieldEntity::getFieldName));
        for (ApproveTemplateControlEntity entity : list) {
            entity.setControlTypeName(ApproveControlEnum.getNameByCode(entity.getControl(), entity.getControlTwo()));
            entity.setFieldName(fieldNameMap.getOrDefault(entity.getKey(), entity.getFieldCode()));
            // 设置可选值列表
            if (ControlEnum.SELECTOR.getCode().equals(entity.getControl())) {
                entity.setOptions(JacksonUtil.parseArray(entity.getOptionValues(), ApproveControlOptionDTO.class));
            }
        }
    }

    @Override
    public void add(ApproveTemplateEntity templateEntity) {
        List<ApproveTemplateControlEntity> controlList = templateEntity.getControlList();
        if (CollectionUtils.isEmpty(controlList)) {
            throw new ResponseException(RespCodeEnum.TEMPLATE_CONTROL_IS_BLANK);
        }
        List<ApproveTemplateControlEntity> allList = new ArrayList<>();
        int seq = 1;
        Set<String> nameSet = new HashSet<>();
        // 1、第一级控件处理
        for (ApproveTemplateControlEntity entity : controlList) {
            // 1.1、通用处理
            this.process(nameSet, entity, templateEntity);
            entity.setSeq(seq++);
            // 1.2、设置外部系统控件ID，Text-001
            if (Boolean.FALSE.equals(entity.getIsOuterAdd())) {
                entity.setOuterControlId(getOuterControlId(entity.getControl(), entity.getSeq()));
            }
            allList.add(entity);

            // 2、明细子控件处理
            if (ControlEnum.TABLE.getCode().equals(entity.getControl())) {
                List<ApproveTemplateControlEntity> children = entity.getChildren();
                if (CollectionUtils.isEmpty(children)) {
                    throw new ResponseException(RespCodeEnum.TABLE_CHILD_CONTROL_IS_BLANK);
                }
                int childrenSeq = 1;
                for (ApproveTemplateControlEntity childrenEntity : children) {
                    // 2.1、通用处理
                    this.process(nameSet, childrenEntity, templateEntity);
                    childrenEntity.setParentOuterControlId(entity.getOuterControlId());
                    childrenEntity.setSeq(childrenSeq++);
                    // 2.2、设置外部系统控件ID，Text-001001
                    if (Boolean.FALSE.equals(entity.getIsOuterAdd())) {
                        childrenEntity.setOuterControlId(getOuterControlId(childrenEntity.getControl(), entity.getSeq(), childrenEntity.getSeq()));
                    }
                }
                allList.addAll(children);
            }
        }
        // 3、删除控件
        List<Integer> updateIds = allList.stream().filter(o -> o.getId() != null).map(ApproveTemplateControlEntity::getId).collect(Collectors.toList());
        this.lambdaUpdate().eq(ApproveTemplateControlEntity::getTemplateId, templateEntity.getId())
                .notIn(CollectionUtils.isNotEmpty(updateIds), ApproveTemplateControlEntity::getId, updateIds)
                .remove();
        // 4、保存或更新控件
        this.saveOrUpdateBatch(allList);
    }

    /**
     * 控件通用处理
     *
     * @param nameSet
     * @param entity
     * @param templateEntity
     */
    private void process(Set<String> nameSet, ApproveTemplateControlEntity entity, ApproveTemplateEntity templateEntity) {
        // 校验名称
        String controlName = entity.getName();
        if (StringUtils.isBlank(controlName)) {
            throw new ResponseException(RespCodeEnum.CONTROL_NAME_IS_BLANK);
        }
        if (nameSet.contains(controlName)) {
            throw new ResponseException(RespCodeEnum.CONTROL_NAME_DUPLICATE.fmtDes(controlName));
        } else {
            nameSet.add(controlName);
        }
        entity.setFullPathCode(templateEntity.getFullPathCode());
        entity.setTemplateId(templateEntity.getId());
        // 设置可选值
        if (ControlEnum.SELECTOR.getCode().equals(entity.getControl())) {
            List<ApproveControlOptionDTO> options = entity.getOptions();
            if (CollectionUtils.isEmpty(options)) {
                throw new ResponseException(RespCodeEnum.OPTION_NAME_IS_BLANK);
            }
            for (int i = 0; i < options.size(); i++) {
                ApproveControlOptionDTO dto = options.get(i);
                if (StringUtils.isBlank(dto.getValue())) {
                    throw new ResponseException(RespCodeEnum.OPTION_NAME_IS_BLANK);
                }
                // option-001
                dto.setKey(getOuterControlId("option", i + 1));
            }
            entity.setOptionValues(JacksonUtil.toJSONString(options));
        }
    }

    /**
     * 获取外部系统控件ID，Text-001001
     *
     * @param control
     * @param seqs
     * @return
     */
    private String getOuterControlId(String control, Integer... seqs) {
        StringBuilder builder = new StringBuilder();
        builder.append(control).append(Constants.CROSSBAR);
        for (Integer seq : seqs) {
            builder.append(String.format("%03d", seq));
        }
        return builder.toString();
    }

}

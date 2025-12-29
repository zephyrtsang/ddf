package com.yelink.dfs.service.impl.approve.config;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.approve.config.ApproveNodeConfigEntity;
import com.yelink.dfs.entity.approve.config.ApproveNodeModuleEntity;
import com.yelink.dfs.entity.approve.config.ApproveTemplateControlEntity;
import com.yelink.dfs.entity.approve.config.ApproveTemplateEntity;
import com.yelink.dfs.entity.approve.config.dto.ApproveFullPathCodeDTO;
import com.yelink.dfs.entity.approve.config.dto.ApproveNodeSelectDTO;
import com.yelink.dfs.mapper.approve.config.ApproveNodeConfigMapper;
import com.yelink.dfs.service.approve.config.ApproveNodeConfigService;
import com.yelink.dfs.service.approve.config.ApproveNodeModuleService;
import com.yelink.dfs.service.approve.config.ApproveTemplateService;
import com.yelink.dfs.utils.NacosUtil;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.approve.config.IsApproveEnum;
import com.yelink.wechat.core.constant.ControlEnum;
import jakarta.annotation.Resource;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-11-16 15:49
 */
@Service
public class ApproveNodeConfigServiceImpl extends ServiceImpl<ApproveNodeConfigMapper, ApproveNodeConfigEntity> implements ApproveNodeConfigService {

    @Resource
    private ApproveTemplateService approveTemplateService;
    @Resource
    private ApproveNodeModuleService approveNodeModuleService;

    @Override
    public List<ApproveNodeConfigEntity> getNodeTree(ApproveFullPathCodeDTO dto) {
        String fullPathCode = dto.getFullPathCode();
        // 查询nacos中已注册的服务，展示对应服务的菜单
        List<String> serviceNames = NacosUtil.getServiceNames();
        List<ApproveNodeConfigEntity> list = this.lambdaQuery()
                .likeRight(StringUtils.isNotBlank(fullPathCode), ApproveNodeConfigEntity::getFullPathCode, fullPathCode)
                .in(CollectionUtils.isNotEmpty(serviceNames), ApproveNodeConfigEntity::getServiceName, serviceNames)
                .list();
        // 根据父级配置的全路径编码进行分组
        Map<String, List<ApproveNodeConfigEntity>> childrenMap = list.stream().collect(Collectors.groupingBy(ApproveNodeConfigEntity::getParentFullPathCode));
        List<ApproveNodeConfigEntity> resultList;
        if (StringUtils.isBlank(fullPathCode)) {
            fullPathCode = "";
            // 从最顶层开始查，将该节点的子节点作为根节点添加到 resultList 中
            resultList = childrenMap.get(fullPathCode);
        } else {
            // 从中间某一节点往下查，将该节点作为根节点添加到 resultList 中
            String finalFullPathCode = fullPathCode;
            resultList = list.stream().filter(o -> finalFullPathCode.equals(o.getFullPathCode())).collect(Collectors.toList());
        }
        if (CollectionUtils.isEmpty(resultList)) {
            return resultList;
        }
        for (ApproveNodeConfigEntity configEntity : resultList) {
            // 递归查找该节点的子节点并添加到当前节点的 children 中
            setChildren(configEntity, childrenMap);
        }
        return resultList;
    }

    /**
     * 设置子节点
     *
     * @param configEntity
     * @param childrenMap
     */
    private void setChildren(ApproveNodeConfigEntity configEntity, Map<String, List<ApproveNodeConfigEntity>> childrenMap) {
        if (configEntity == null) {
            return;
        }
        List<ApproveNodeConfigEntity> children = childrenMap.get(configEntity.getFullPathCode());
        configEntity.setChildren(children);
        if (CollectionUtils.isEmpty(children)) {
            return;
        }
        for (ApproveNodeConfigEntity childrenConfig : children) {
            setChildren(childrenConfig, childrenMap);
        }
    }

    @Override
    public ApproveNodeConfigEntity getNodeDetail(ApproveFullPathCodeDTO dto) {
        ApproveNodeConfigEntity entity = this.lambdaQuery().eq(ApproveNodeConfigEntity::getFullPathCode, dto.getFullPathCode()).one();
        if (entity == null) {
            return null;
        }
        entity.setFullPathName(getFullPathName(entity));
        // 查询模板信息
        ApproveTemplateEntity templateEntity = approveTemplateService.getTemplateDetail(dto.getFullPathCode());
        entity.setTemplateEntity(templateEntity);
        return entity;
    }

    /**
     * 获取节点的全路径名称
     *
     * @param entity
     * @return
     */
    private String getFullPathName(ApproveNodeConfigEntity entity) {
        String parentFullPathCode = entity.getParentFullPathCode();
        if (StringUtils.isBlank(parentFullPathCode)) {
            return entity.getName();
        }
        ApproveNodeConfigEntity parentEntity = this.lambdaQuery().eq(ApproveNodeConfigEntity::getFullPathCode, parentFullPathCode).one();
        return getFullPathName(parentEntity) + Constants.CROSSBAR + entity.getName();
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void saveEntity(ApproveNodeConfigEntity entity) {
        this.saveOrUpdate(entity);
        // 保存模板
        approveTemplateService.add(entity);
    }

    @Override
    public Map<String, List<ApproveTemplateControlEntity>> getControlFieldRelation(ApproveFullPathCodeDTO dto) {
        Map<String, List<ApproveTemplateControlEntity>> map = new HashMap<>();
        ApproveTemplateEntity templateEntity = approveTemplateService.getTemplateDetail(dto.getFullPathCode());
        if (templateEntity == null) {
            return map;
        }
        // 第一级控件，不包含明细控件
        List<ApproveTemplateControlEntity> firstList = new ArrayList<>();
        // 明细控件
        List<ApproveTemplateControlEntity> tableList = new ArrayList<>();
        for (ApproveTemplateControlEntity controlEntity : templateEntity.getControlList()) {
            if (ControlEnum.TABLE.getCode().equals(controlEntity.getControl())) {
                tableList.add(controlEntity);
            } else {
                firstList.add(controlEntity);
            }
        }
        // 查询审批节点模块信息
        List<ApproveNodeModuleEntity> moduleEntities = approveNodeModuleService.getNodeModule(dto);
        for (ApproveNodeModuleEntity moduleEntity : moduleEntities) {
            if (moduleEntity.getSeq() == 1) {
                map.put(moduleEntity.getModuleCode(), firstList);
            } else {
                // 序号2的模块对应模板的第一个明细控件，seq2 -> tableList.get(0)
                int i = moduleEntity.getSeq() - 2;
                if (i >= tableList.size()) {
                    continue;
                }
                ApproveTemplateControlEntity controlEntity = tableList.get(i);
                map.put(moduleEntity.getModuleCode(), controlEntity.getChildren());
            }
        }
        return map;
    }

    @Override
    public Integer getApproveConfig(String fullPathCode) {
        ApproveNodeConfigEntity nodeEntity = this.lambdaQuery().eq(ApproveNodeConfigEntity::getFullPathCode, fullPathCode).one();
        if (nodeEntity == null || nodeEntity.getIsApprove() == null) {
            return IsApproveEnum.NO.getCode();
        }
        return nodeEntity.getIsApprove();
    }

    @Override
    public List<ApproveNodeConfigEntity> getNodeList(ApproveNodeSelectDTO dto) {
        List<String> parentFullPathCodes = new ArrayList<>();
        if (StringUtils.isNotBlank(dto.getParentName())) {
            // 根据父级名称查询父级全路径编码
            parentFullPathCodes = this.lambdaQuery().select(ApproveNodeConfigEntity::getFullPathCode)
                    .like(ApproveNodeConfigEntity::getName, dto.getParentName())
                    .eq(ApproveNodeConfigEntity::getParentFullPathCode, "")
                    .list()
                    .stream().map(ApproveNodeConfigEntity::getFullPathCode).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(parentFullPathCodes)) {
                return new ArrayList<>();
            }
        }
        List<ApproveNodeConfigEntity> list = this.lambdaQuery()
                .like(StringUtils.isNotBlank(dto.getNodeName()), ApproveNodeConfigEntity::getName, dto.getNodeName())
                .ne(ApproveNodeConfigEntity::getParentFullPathCode, "")
                .in(CollectionUtils.isNotEmpty(parentFullPathCodes), ApproveNodeConfigEntity::getParentFullPathCode, parentFullPathCodes)
                .list();
        if (CollectionUtils.isEmpty(list)) {
            return list;
        }
        // 查询父级名称
        List<String> collect = list.stream().map(ApproveNodeConfigEntity::getParentFullPathCode).distinct().collect(Collectors.toList());
        Map<String, ApproveNodeConfigEntity> parentMap = this.lambdaQuery().in(ApproveNodeConfigEntity::getFullPathCode, collect).list()
                .stream().collect(Collectors.toMap(ApproveNodeConfigEntity::getFullPathCode, v -> v));
        for (ApproveNodeConfigEntity entity : list) {
            ApproveNodeConfigEntity parentEntity = parentMap.get(entity.getParentFullPathCode());
            if (parentEntity != null) {
                entity.setParentId(parentEntity.getId());
                entity.setParentName(parentEntity.getName());
            }
        }
        list.sort(Comparator.comparing(ApproveNodeConfigEntity::getParentId));
        return list;
    }

    @Override
    public List<ApproveNodeConfigEntity> getWeChatNodeTree() {
        List<ApproveNodeConfigEntity> list = this.list();
        List<ApproveNodeConfigEntity> wechatList = list.stream().filter(o -> IsApproveEnum.WECHAT.getCode().equals(o.getIsApprove()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(wechatList)) {
            return wechatList;
        }
        // 根据父级配置的全路径编码进行分组
        Map<String, List<ApproveNodeConfigEntity>> childrenMap = wechatList.stream().collect(Collectors.groupingBy(ApproveNodeConfigEntity::getParentFullPathCode));
        Map<String, ApproveNodeConfigEntity> entityMap = list.stream().collect(Collectors.toMap(ApproveNodeConfigEntity::getFullPathCode, v -> v));
        List<ApproveNodeConfigEntity> resultList = new ArrayList<>();
        childrenMap.forEach((k, v) -> {
            ApproveNodeConfigEntity parentEntity = entityMap.get(k);
            if (parentEntity != null) {
                v.sort(Comparator.comparing(ApproveNodeConfigEntity::getId));
                parentEntity.setChildren(v);
                resultList.add(parentEntity);
            }
        });
        resultList.sort(Comparator.comparing(ApproveNodeConfigEntity::getId));
        return resultList;
    }

    @Override
    public ApproveNodeConfigEntity getEntity(String fullPathCode) {
        return this.lambdaQuery().eq(ApproveNodeConfigEntity::getFullPathCode, fullPathCode).one();
    }

}

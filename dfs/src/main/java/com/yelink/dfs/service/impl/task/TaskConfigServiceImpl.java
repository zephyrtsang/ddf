package com.yelink.dfs.service.impl.task;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.common.UserAuthenService;
import com.yelink.dfs.mapper.task.TaskConfigMapper;
import com.yelink.dfs.service.common.config.FormFieldRuleConfigService;
import com.yelink.dfs.service.impl.task.handler.TaskGroupHandler;
import com.yelink.dfs.service.task.TaskConfigGroupService;
import com.yelink.dfs.service.task.TaskConfigService;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfs.service.impl.task.dto.OrderCategoryColumnEnum;
import com.yelink.dfscommon.dto.common.config.FullRouteCodeDTO;
import com.yelink.dfscommon.entity.dfs.FormFieldRuleConfigEntity;
import com.yelink.dfs.entity.task.TaskConfigEntity;
import com.yelink.dfs.entity.task.TaskConfigGroupEntity;
import com.yelink.dfs.entity.task.dto.TaskConfigGroupDTO;
import com.yelink.dfs.entity.task.dto.TaskConfigSelectDTO;
import com.yelink.dfs.entity.task.dto.TaskConfigUpdateDTO;
import com.yelink.dfs.entity.task.vo.TaskConfigVO;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.sdk.task.constant.OrderCategoryEnum;
import com.yelink.sdk.task.constant.TaskGroupTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;


/**
 * @author idea
 */
@Slf4j
@Service
public class TaskConfigServiceImpl extends ServiceImpl<TaskConfigMapper, TaskConfigEntity> implements TaskConfigService {

    private Map<TaskGroupTypeEnum, TaskGroupHandler> groupHandlerMap;
    @Resource
    private UserAuthenService userAuthenService;
    @Resource
    private TaskConfigGroupService taskConfigGroupService;
    @Resource
    private FormFieldRuleConfigService formFieldRuleConfigService;
    @PostConstruct
    public void init() {
        Map<String, TaskGroupHandler> originMap = SpringUtil.getBeansOfType(TaskGroupHandler.class);
        groupHandlerMap = originMap.values().stream().collect(Collectors.toMap(TaskGroupHandler::groupEnum, Function.identity()));
    }
    private TaskGroupHandler getHandler(TaskGroupTypeEnum e) {
        if(e == null) {
            throw new ResponseException("任务组类型为空");
        }
        return groupHandlerMap.get(e);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateConfig(TaskConfigUpdateDTO dto) {
        TaskGroupTypeEnum taskGroupTypeEnum = TaskGroupTypeEnum.getByCode(dto.getTaskGroupType());
        OrderCategoryEnum orderCategoryEnum = OrderCategoryEnum.getByCode(dto.getOrderCategory());
        if(taskGroupTypeEnum == null) {
            throw new ResponseException("输入的任务组类型不存在");
        }
        if(orderCategoryEnum == null) {
            throw new ResponseException("输入的单据类型不存在");
        }
        TaskConfigEntity taskConfig = lambdaQuery()
                .eq(TaskConfigEntity::getOrderCategory, dto.getOrderCategory())
                .one();
        if(taskConfig == null) {
            throw new ResponseException("未找到该单据类型配置, 请联系管理员");
        }
        Date now = new Date();
        String username = userAuthenService.getUsername();
        // 要更新的字段
        taskConfig.setTargetQuantityColumn(dto.getTargetQuantityColumn());
        taskConfig.setProgressQuantityColumn(dto.getProgressQuantityColumn());
        taskConfig.setTaskGroupType(dto.getTaskGroupType());
        taskConfig.setUpdateBy(username);
        taskConfig.setUpdateTime(now);
        this.updateById(taskConfig);
        // 校验任务组人
        Map<String, List<String>> groups = getHandler(taskGroupTypeEnum).formatGroup(dto.getGroups());

        // 任务组配置用户
        saveGroup(groups, taskConfig);
    }

    private void saveGroup(Map<String, List<String>> groups, TaskConfigEntity taskConfig) {
        taskConfigGroupService.lambdaUpdate().eq(TaskConfigGroupEntity::getTaskConfigId, taskConfig.getId()).remove();
        List<TaskConfigGroupEntity> taskConfigGroups = groups.entrySet().stream().map(group -> group.getValue()
                .stream().map(username -> TaskConfigGroupEntity.builder()
                    .taskConfigId(taskConfig.getId())
                    .taskGroup(group.getKey())
                    .taskSuperintendent(username)
                    .build()
                ).collect(Collectors.toList())
        ).flatMap(Collection::stream).collect(Collectors.toList());
        taskConfigGroupService.saveBatch(taskConfigGroups);
    }

    @Override
    public Page<TaskConfigVO> pageConfig(TaskConfigSelectDTO dto) {
        Page<TaskConfigEntity> page = dto.buildPage();
        this.page(page, Wrappers.lambdaQuery(TaskConfigEntity.class)
                .eq(dto.getOrderCategory() != null, TaskConfigEntity::getOrderCategory, dto.getOrderCategory())
                .eq(dto.getTaskGroupType() != null, TaskConfigEntity::getTaskGroupType, dto.getTaskGroupType())
                .orderByDesc(TaskConfigEntity::getId)
        );
        Page<TaskConfigVO> result = JacksonUtil.convertPage(page, TaskConfigVO.class);
        showGroup(result.getRecords());
        return result;
    }

    private void showGroup(List<TaskConfigVO> vos) {
        if(CollUtil.isEmpty(vos)) {
            return;
        }
        List<Integer> configIds = vos.stream().map(TaskConfigVO::getId).collect(Collectors.toList());
        List<TaskConfigGroupEntity> allGroups = taskConfigGroupService.lambdaQuery().in(TaskConfigGroupEntity::getTaskConfigId, configIds).list();
        Map<Integer, List<TaskConfigGroupEntity>> configIdGroups = allGroups.stream().collect(Collectors.groupingBy(TaskConfigGroupEntity::getTaskConfigId));
        for (TaskConfigVO vo : vos) {
            List<TaskConfigGroupEntity> configIdGroup = configIdGroups.get(vo.getId());
            // 按任务组分
            Map<String, List<TaskConfigGroupEntity>> taskGroups = configIdGroup.stream().collect(Collectors.groupingBy(TaskConfigGroupEntity::getTaskGroup));
            List<TaskConfigGroupDTO> voGroups = taskGroups.entrySet().stream().map(entry -> {
                List<String> taskSuperintendents = entry.getValue().stream().map(TaskConfigGroupEntity::getTaskSuperintendent).collect(Collectors.toList());
                return TaskConfigGroupDTO.builder()
                        .taskGroup(entry.getKey())
                        .taskSuperintendents(taskSuperintendents)
                        .build();
            }).collect(Collectors.toList());
            vo.setGroups(voGroups);
        }
    }

    @Override
    public TaskConfigVO detail(String orderCategory) {
        TaskConfigEntity taskConfig = this.lambdaQuery().eq(TaskConfigEntity::getOrderCategory, orderCategory).one();
        if(taskConfig == null) {
            throw new ResponseException("未找到该单据类型配置, 请联系管理员");
        }
        TaskConfigVO vo = JacksonUtil.convertObject(taskConfig, TaskConfigVO.class);
        showGroup(Collections.singletonList(vo));
        return vo;
    }
    @Override
    public Map<TaskGroupTypeEnum, List<String>> userVisibleRang(String inputUsername) {
        String username = StringUtils.isBlank(inputUsername)? userAuthenService.getUsername() : inputUsername;
        if(StringUtils.isBlank(username)) {
            return new HashMap<>(0);
        }
        return groupHandlerMap.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, entry -> entry.getValue().visibleRang(username)));
    }
    @Override
    public List<FormFieldRuleConfigEntity> orderCategoryColumn(String orderCategory) {
        OrderCategoryEnum categoryEnum = OrderCategoryEnum.getByCode(orderCategory);
        if(categoryEnum == null) {
            throw new ResponseException("输入的单据类型不存在");
        }
        OrderCategoryColumnEnum columnEnum = OrderCategoryColumnEnum.getByCategory(categoryEnum);
        if(columnEnum == null) {
            throw new ResponseException(String.format("单据类型:%s 未配置列", categoryEnum.getCode()));
        }
        if(columnEnum.getCode() == null) {
            return Collections.emptyList();
        }
        return formFieldRuleConfigService.detailRuleByFullPathCode(FullRouteCodeDTO.builder().fullPathCode(columnEnum.getCode()).build());
    }
}


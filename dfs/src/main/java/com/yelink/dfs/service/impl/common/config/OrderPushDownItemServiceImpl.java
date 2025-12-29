package com.yelink.dfs.service.impl.common.config;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.common.UserAuthenService;
import com.yelink.dfs.mapper.common.config.OrderPushDownItemMapper;
import com.yelink.dfs.pushdown.handler.ItemHandler;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.common.config.OrderPushDownConfigService;
import com.yelink.dfs.service.common.config.OrderPushDownItemService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.pushdown.PushDownItemTypeEnum;
import com.yelink.dfscommon.constant.dfs.pushdown.PushDownItemWriteBackEnum;
import com.yelink.dfscommon.dto.pushdown.item.AbstractPushDownItemAddDTO;
import com.yelink.dfscommon.dto.pushdown.item.AbstractPushDownItemEditDTO;
import com.yelink.dfscommon.dto.pushdown.item.PushDownItemSelectDTO;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import com.yelink.dfscommon.entity.dfs.OrderPushDownConfigEntity;
import com.yelink.dfscommon.entity.dfs.OrderPushDownItemEntity;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.dfscommon.vo.pushdown.AbstractOrderPushDownItemVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author shiqidi
 */
@Slf4j
@Service
public class OrderPushDownItemServiceImpl extends ServiceImpl<OrderPushDownItemMapper, OrderPushDownItemEntity> implements OrderPushDownItemService {

    private Map<PushDownItemTypeEnum, ItemHandler> itemHandlerMap;
    @Resource
    private SysUserService userService;
    @Resource
    private UserAuthenService authService;
    @Resource
    private OrderPushDownConfigService configService;
    @Resource
    private DictService dictService;

    @PostConstruct
    public void init() {
        Map<String, ItemHandler> originMap = SpringUtil.getBeansOfType(ItemHandler.class);
        itemHandlerMap = originMap.values().stream().collect(Collectors.toMap(ItemHandler::itemEnum, Function.identity()));
    }

    @Override
    public OrderPushDownItemEntity getInnerItem(PushDownItemWriteBackEnum itemEnum) {
        return lambdaQuery()
                .eq(OrderPushDownItemEntity::getConfigPath, itemEnum.getConfigPath())
                .eq(OrderPushDownItemEntity::getCode, itemEnum.getCode())
                .one();
    }

    @Override
    public Page<AbstractOrderPushDownItemVO> getPage(PushDownItemSelectDTO selectDTO) {
        LambdaQueryWrapper<OrderPushDownItemEntity> w = Wrappers.lambdaQuery(OrderPushDownItemEntity.class)
                .eq(OrderPushDownItemEntity::getConfigPath, selectDTO.getConfigPath())
                .eq(OrderPushDownItemEntity::getType, selectDTO.getType())
                .eq(Objects.nonNull(selectDTO.getEnable()), OrderPushDownItemEntity::getEnable, selectDTO.getEnable())
                .eq(Objects.nonNull(selectDTO.getInstanceType()), OrderPushDownItemEntity::getInstanceType, selectDTO.getInstanceType())
                .eq(Objects.nonNull(selectDTO.getIsShow()), OrderPushDownItemEntity::getIsShow, selectDTO.getIsShow());
        Page<OrderPushDownItemEntity> page = this.page(selectDTO.buildPage(), w);
        // 转换成分页的
        Page<AbstractOrderPushDownItemVO> result = JacksonUtil.convertPage(page, AbstractOrderPushDownItemVO.class);
        if(CollUtil.isNotEmpty(page.getRecords())) {
            // 获取内部信息, 有数据说明getType 不为空
            List<AbstractOrderPushDownItemVO> vos = itemHandlerMap.get(selectDTO.getType()).parseVoList(page.getRecords());
            showName(vos);
            result.setRecords(vos);
        }
        return result;
    }

    private void showName(List<AbstractOrderPushDownItemVO> result) {
        List<String> usernames = Stream.concat(
                result.stream().map(AbstractOrderPushDownItemVO::getCreateBy),
                result.stream().map(AbstractOrderPushDownItemVO::getUpdateBy)
        ).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<String, String> userNameNickMap = userService.getUserNameNickMap(usernames);
        // 获取下推规则实例类型
        Map<String, String> ruleTypeMap = new HashMap<>();
        List<String> configPaths = result.stream().map(AbstractOrderPushDownItemVO::getConfigPath).distinct().collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(configPaths)) {
            ruleTypeMap = dictService.lambdaQuery().in(DictEntity::getType, configPaths)
                    .list().stream()
                    .collect(Collectors.toMap(DictEntity::getCode, DictEntity::getName, (v1, v2) -> v1));
        }
        for (AbstractOrderPushDownItemVO e : result) {
            e.setCreateByName(userNameNickMap.get(e.getCreateBy()));
            e.setUpdateByName(userNameNickMap.get(e.getUpdateBy()));
            if (e.getType().equals(PushDownItemTypeEnum.RULE)) {
                String instanceTypeName = ruleTypeMap.get(e.getInstanceType());
                e.setInstanceTypeName(StringUtils.isBlank(instanceTypeName) ? "自定义" : instanceTypeName);
            }
        }
    }

    @Override
    public AbstractOrderPushDownItemVO getDetail(Integer id) {
        OrderPushDownItemEntity item = this.getById(id);
        if (item == null) {
            throw new ResponseException("找不到该明细");
        }
        AbstractOrderPushDownItemVO result = itemHandlerMap.get(item.getType()).parseVo(item);
        showName(Collections.singletonList(result));
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(AbstractPushDownItemAddDTO addDTO) {
        boolean exists = configService.lambdaQuery().eq(OrderPushDownConfigEntity::getFullPathCode, addDTO.getConfigPath()).exists();
        if (!exists) {
            throw new ResponseException("该路径不存在");
        }
        OrderPushDownItemEntity item = JacksonUtil.convertObject(addDTO, OrderPushDownItemEntity.class);
        item.setEnable(true);
        String username = authService.getUsername();
        Date date = new Date();
        item.setCreateBy(username);
        item.setUpdateBy(username);
        item.setCreateTime(date);
        item.setUpdateTime(date);
        item.setUrl(addDTO.getUrl());
        this.save(item);
        addDTO.setItem(item);
        itemHandlerMap.get(item.getType()).add(addDTO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void edit(AbstractPushDownItemEditDTO editDTO) {
        OrderPushDownItemEntity item = getById(editDTO.getId());
        if (item == null) {
            throw new ResponseException("找不到该配置项");
        }
        if (item.getType() != editDTO.getType()) {
            throw new ResponseException("该配置项不属于" + editDTO.getType().getName());
        }
        this.lambdaUpdate()
                .eq(OrderPushDownItemEntity::getId, editDTO.getId())
                .set(OrderPushDownItemEntity::getName, editDTO.getName())
                .set(OrderPushDownItemEntity::getEnable, editDTO.getEnable())
                .set(OrderPushDownItemEntity::getDescription, editDTO.getDescription())
                .set(OrderPushDownItemEntity::getUpdateBy, authService.getUsername())
                .set(OrderPushDownItemEntity::getUrl, editDTO.getUrl())
                .set(OrderPushDownItemEntity::getUpdateTime, new Date())
                .update();
        editDTO.setItem(item);
        itemHandlerMap.get(item.getType()).edit(editDTO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Integer id) {
        OrderPushDownItemEntity item = getById(id);
        if (item == null) {
            throw new ResponseException("找不到该配置项");
        }
        if (item.getIsInner()) {
            throw new ResponseException("内置项无法删除");
        }
        removeById(id);
        itemHandlerMap.get(item.getType()).delete(item);
    }
}


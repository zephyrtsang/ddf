package com.yelink.dfs.service.impl.common.config;

import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.beust.ah.A;
import com.yelink.dfs.common.UserAuthenService;
import com.yelink.dfs.mapper.common.config.OrderTypeConfigMapper;
import com.yelink.dfs.service.common.config.OrderTypeConfigService;
import com.yelink.dfs.service.common.config.OrderTypeItemService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.OrderTypeShowTypeEnum;
import com.yelink.dfscommon.dto.OrderTypeItemSelectDTO;
import com.yelink.dfscommon.dto.common.config.BusinessTypeListVO;
import com.yelink.dfscommon.dto.common.config.OrderTypeInfoVO;
import com.yelink.dfscommon.dto.common.config.OrderTypeFullPathCodeDTO;
import com.yelink.dfscommon.dto.common.config.OrderTypeItemAddDTO;
import com.yelink.dfscommon.dto.common.config.OrderTypeItemInsertDTO;
import com.yelink.dfscommon.dto.common.config.OrderTypeItemUpdateDTO;
import com.yelink.dfscommon.dto.common.config.OrderTypeSelectDTO;
import com.yelink.dfscommon.dto.common.config.OrderTypeTreeInsertDTO;
import com.yelink.dfscommon.entity.dfs.OrderTypeConfigEntity;
import com.yelink.dfscommon.entity.dfs.OrderTypeItemEntity;
import com.yelink.dfscommon.utils.JacksonUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author zhenghengqiu
 * @since 2023-04-19 10:48:30
 */
@Slf4j
@Service
public class OrderTypeConfigServiceImpl extends ServiceImpl<OrderTypeConfigMapper, OrderTypeConfigEntity> implements OrderTypeConfigService {

    @Resource
    private OrderTypeItemService orderTypeItemService;
    @Resource
    private SysUserService userService;
    @Resource
    private UserAuthenService authService;


    @Override
    public List<OrderTypeConfigEntity> getTreeByFullPathCode(OrderTypeFullPathCodeDTO dto) {
        List<OrderTypeConfigEntity> list = this.list();
        Map<String, List<OrderTypeConfigEntity>> childrenMap = list.stream().collect(Collectors.groupingBy(OrderTypeConfigEntity::getRelatedCategoryCode));
        // 查询根节点
        List<OrderTypeConfigEntity> resultList = childrenMap.get("");
        for (OrderTypeConfigEntity configEntity : resultList) {
            // 查找该节点的子节点
            setChildren(configEntity, childrenMap);
        }
        return resultList;
    }

    /**
     * 查找该节点的子节点
     */
    private void setChildren(OrderTypeConfigEntity configEntity, Map<String, List<OrderTypeConfigEntity>> childrenMap) {
        if (configEntity == null) {
            return;
        }
        List<OrderTypeConfigEntity> children = childrenMap.get(configEntity.getCode());
        configEntity.setChildren(children);
        if (CollectionUtils.isEmpty(children)) {
            return;
        }
        for (OrderTypeConfigEntity childrenConfig : children) {
            setChildren(childrenConfig, childrenMap);
        }
    }

    @Override
    public Page<OrderTypeItemEntity> getPage(OrderTypeItemSelectDTO selectDTO) {
        LambdaQueryWrapper<OrderTypeItemEntity> w = Wrappers.lambdaQuery(OrderTypeItemEntity.class)
                .eq(OrderTypeItemEntity::getBusinessTypeCode, selectDTO.getBusinessTypeCode())
                .eq(Objects.nonNull(selectDTO.getEnable()), OrderTypeItemEntity::getEnable, selectDTO.getEnable());
        Page<OrderTypeItemEntity> page = orderTypeItemService.page(selectDTO.buildPage(), w);
        if (CollectionUtils.isNotEmpty(page.getRecords())) {
            showName(page.getRecords());
        }
        return page;
    }

    @Override
    public OrderTypeItemEntity getOrderTypeDetail(Integer id) {
        OrderTypeItemEntity orderTypeItemEntity = orderTypeItemService.getById(id);
        showName(Collections.singletonList(orderTypeItemEntity));
        return orderTypeItemEntity;
    }

    @Override
    public void add(OrderTypeItemAddDTO addDTO) {
        OrderTypeItemEntity orderTypeItemEntity = JacksonUtil.convertObject(addDTO, OrderTypeItemEntity.class);
        getOrderTypeItemEntity(addDTO, orderTypeItemEntity);
        // 至少要有一个默认和启用
        judgeAtLeastOneDefaultAndEnable(addDTO.getBusinessTypeCode(), addDTO.getIsDefault(), addDTO.getEnable());
        // 如果设置为默认，则将之前的默认数据取消
        setDefault(addDTO.getIsDefault(), addDTO.getBusinessTypeCode());
        orderTypeItemService.save(orderTypeItemEntity);
    }

    private void getOrderTypeItemEntity(OrderTypeItemAddDTO addDTO, OrderTypeItemEntity orderTypeItemEntity) {
        // 判断业务类型是否存在
        boolean exists = this.lambdaQuery().eq(OrderTypeConfigEntity::getCode, addDTO.getBusinessTypeCode()).exists();
        if (!exists) {
            throw new ResponseException(RespCodeEnum.BUSINESS_TYPE_NOT_EXIST.fmtDes(addDTO.getBusinessTypeCode()));
        }
        // 同个单据大类下的名称、编码都不能重复
        repeatCheck(addDTO);
        String username = authService.getUsername();
        Date date = new Date();
        // 编码不是必填项，如果为空，默认随机生成数据
        orderTypeItemEntity.setCode(StringUtils.isBlank(addDTO.getCode()) ? RandomUtil.randomString(10) : addDTO.getCode());
        orderTypeItemEntity.setCreateBy(username);
        orderTypeItemEntity.setUpdateBy(username);
        orderTypeItemEntity.setCreateTime(date);
        orderTypeItemEntity.setUpdateTime(date);
    }

    private void setDefault(Boolean isDefault, String businessTypeCode) {
        if (Objects.nonNull(isDefault) && isDefault) {
            orderTypeItemService.lambdaUpdate()
                    .eq(OrderTypeItemEntity::getBusinessTypeCode, businessTypeCode)
                    .set(OrderTypeItemEntity::getIsDefault, false)
                    .update();
        }
    }

    /**
     * 至少要有一个默认和启用
     */
    private void judgeAtLeastOneDefaultAndEnable(String businessTypeCode, boolean isDefault, boolean enable) {
        // 查询数据库中默认数据
        boolean defaultExist = orderTypeItemService.lambdaQuery()
                .eq(OrderTypeItemEntity::getBusinessTypeCode, businessTypeCode)
                .eq(OrderTypeItemEntity::getIsDefault, true).exists();
        if (!defaultExist && !isDefault) {
            throw new ResponseException(RespCodeEnum.AT_LEAST_ONE_DEFAULT_IS_REQUIRED);
        }
        boolean enableExist = orderTypeItemService.lambdaQuery()
                .eq(OrderTypeItemEntity::getBusinessTypeCode, businessTypeCode)
                .eq(OrderTypeItemEntity::getEnable, true).exists();
        if (!enableExist && !enable) {
            throw new ResponseException(RespCodeEnum.AT_LEAST_ONE_DEFAULT_IS_ENABLE);
        }
    }

    /**
     * 同个单据大类下的名称、编码都不能重复
     */
    private void repeatCheck(OrderTypeItemAddDTO addDTO) {
        OrderTypeConfigEntity typeConfigEntity = this.lambdaQuery().eq(OrderTypeConfigEntity::getCode, addDTO.getBusinessTypeCode()).one();
        List<String> businessTypeCodes = this.lambdaQuery().eq(OrderTypeConfigEntity::getRelatedCategoryCode, typeConfigEntity.getRelatedCategoryCode())
                .list().stream()
                .map(OrderTypeConfigEntity::getCode)
                .collect(Collectors.toList());
        Long nameCount = orderTypeItemService.lambdaQuery()
                .in(OrderTypeItemEntity::getBusinessTypeCode, businessTypeCodes)
                .eq(OrderTypeItemEntity::getName, addDTO.getName())
                .count();
        if (nameCount > 0) {
            throw new ResponseException(RespCodeEnum.ORDER_TYPE_NAME_IS_DUPLICATE);
        }
        Long codeCount = orderTypeItemService.lambdaQuery()
                .in(OrderTypeItemEntity::getBusinessTypeCode, businessTypeCodes)
                .eq(OrderTypeItemEntity::getCode, addDTO.getCode())
                .count();
        if (codeCount > 0) {
            throw new ResponseException(RespCodeEnum.ORDER_TYPE_CODE_IS_DUPLICATE);
        }
    }

    @Override
    public void update(OrderTypeItemUpdateDTO updateDTO) {
        OrderTypeItemEntity orderTypeItemEntity = JacksonUtil.convertObject(updateDTO, OrderTypeItemEntity.class);
        OrderTypeItemEntity oldEntity = orderTypeItemService.getById(orderTypeItemEntity.getId());
        // 内置数据不能修改
//        if (oldEntity.getIsInner()) {
//            throw new ResponseException(RespCodeEnum.INNER_DATA_NOT_MODIFY);
//        }
        String username = authService.getUsername();
        orderTypeItemEntity.setUpdateBy(username);
        orderTypeItemEntity.setUpdateTime(new Date());
        // 至少要有一个默认和启用
        // 查询数据库中默认数据
        boolean defaultExist = orderTypeItemService.lambdaQuery()
                .eq(OrderTypeItemEntity::getBusinessTypeCode, oldEntity.getBusinessTypeCode())
                .ne(OrderTypeItemEntity::getId, oldEntity.getId())
                .eq(OrderTypeItemEntity::getIsDefault, true).exists();
        if (!defaultExist && !updateDTO.getIsDefault()) {
            throw new ResponseException(RespCodeEnum.AT_LEAST_ONE_DEFAULT_IS_REQUIRED);
        }
        boolean enableExist = orderTypeItemService.lambdaQuery()
                .eq(OrderTypeItemEntity::getBusinessTypeCode, oldEntity.getBusinessTypeCode())
                .ne(OrderTypeItemEntity::getId, oldEntity.getId())
                .eq(OrderTypeItemEntity::getEnable, true).exists();
        if (!enableExist && !updateDTO.getEnable()) {
            throw new ResponseException(RespCodeEnum.AT_LEAST_ONE_DEFAULT_IS_ENABLE);
        }
//        judgeAtLeastOneDefaultAndEnable(oldEntity.getBusinessTypeCode(), updateDTO.getIsDefault(), updateDTO.getEnable());
        // 如果设置为默认，则将之前的默认数据取消
        setDefault(updateDTO.getIsDefault(), oldEntity.getBusinessTypeCode());
        orderTypeItemService.updateById(orderTypeItemEntity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addTreeNode(List<OrderTypeTreeInsertDTO> insertDTOs) {
        if (CollectionUtils.isEmpty(insertDTOs)) {
            return;
        }
        String username = authService.getUsername();
        Date date = new Date();
        // 添加单据大类、业务类型
        List<OrderTypeConfigEntity> configEntities = insertDTOs.stream().map(insertDTO -> OrderTypeConfigEntity.builder()
                .code(insertDTO.getCode())
                .name(insertDTO.getName())
                .relatedCategoryCode(insertDTO.getRelatedCategoryCode())
                .description(insertDTO.getDescription())
                .createBy(username)
                .updateBy(username)
                .createTime(date)
                .updateTime(date)
                .isInner(false)
                .build()).collect(Collectors.toList());
        // full_path_code不能重复
        List<String> codes = configEntities.stream().map(OrderTypeConfigEntity::getCode).collect(Collectors.toList());
        Long count = this.lambdaQuery().in(OrderTypeConfigEntity::getCode, codes).count();
        if (count > 0) {
            throw new ResponseException(RespCodeEnum.ORDER_TYPE_EXIST);
        }
        this.saveBatch(configEntities);
        // 添加单据类型
        for (OrderTypeTreeInsertDTO insertDTO : insertDTOs) {
            if (CollectionUtils.isEmpty(insertDTO.getOrderTypeItems())) {
                continue;
            }
            // 如果不添加业务类型，系统会默认添加和单据大类名称相同的业务类型数据，将单据类型自动放置到业务类型下
            String businessTypeCode = null;
            String name = null;
            boolean notExistBusinessType = StringUtils.isBlank(insertDTO.getRelatedCategoryCode()) && CollectionUtils.isNotEmpty(insertDTO.getOrderTypeItems());
            if (notExistBusinessType) {
                businessTypeCode = "standard." + insertDTO.getCode();
                name = "标准" + insertDTO.getName();
                this.save(OrderTypeConfigEntity.builder()
                        .code(businessTypeCode)
                        .name(name)
                        .relatedCategoryCode(insertDTO.getCode())
                        .createBy(username)
                        .updateBy(username)
                        .createTime(date)
                        .updateTime(date)
                        .isInner(false)
                        .build());
            }
            List<OrderTypeItemAddDTO> itemAddDTOS = new ArrayList<>();
            for (OrderTypeItemInsertDTO item : insertDTO.getOrderTypeItems()) {
                itemAddDTOS.add(OrderTypeItemAddDTO.builder()
                        .businessTypeCode(notExistBusinessType ? businessTypeCode : insertDTO.getCode())
                        .code(item.getCode())
                        .name(notExistBusinessType ? name : item.getName())
                        .description(item.getDescription())
                        .isDefault(item.getIsDefault())
                        .enable(item.getEnable())
                        .sort(item.getSort())
                        .build());
            }
            itemAddDTOS.forEach(this::add);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchAdd(List<OrderTypeItemAddDTO> insertDTOs) {
        // 批量新增时只要要有个默认和启用的，否则会报错
        if (CollectionUtils.isEmpty(insertDTOs)) {
            return;
        }
        // 同个业务类型下至少要有一个默认和启用
        Map<String, List<OrderTypeItemAddDTO>> map = insertDTOs.stream().collect(Collectors.groupingBy(OrderTypeItemAddDTO::getBusinessTypeCode));
        for (Map.Entry<String, List<OrderTypeItemAddDTO>> entry : map.entrySet()) {
            List<OrderTypeItemAddDTO> itemAddDTOS = entry.getValue();
            // 查询系统已存在的单据类型列表
            boolean defaultExist = orderTypeItemService.lambdaQuery().eq(OrderTypeItemEntity::getBusinessTypeCode, entry.getKey())
                    .eq(OrderTypeItemEntity::getIsDefault, true).exists();
            boolean isDefault = insertDTOs.stream().anyMatch(OrderTypeItemAddDTO::getIsDefault);
            if (!defaultExist && !isDefault) {
                throw new ResponseException(RespCodeEnum.AT_LEAST_ONE_DEFAULT_IS_REQUIRED);
            }
            boolean enableExist = orderTypeItemService.lambdaQuery()
                    .eq(OrderTypeItemEntity::getBusinessTypeCode, entry.getKey())
                    .eq(OrderTypeItemEntity::getEnable, true).exists();
            boolean enable = insertDTOs.stream().anyMatch(OrderTypeItemAddDTO::getEnable);
            if (!enableExist && !enable) {
                throw new ResponseException(RespCodeEnum.AT_LEAST_ONE_DEFAULT_IS_ENABLE);
            }
            for (OrderTypeItemAddDTO addDTO : itemAddDTOS) {
                OrderTypeItemEntity orderTypeItemEntity = JacksonUtil.convertObject(addDTO, OrderTypeItemEntity.class);
                getOrderTypeItemEntity(addDTO, orderTypeItemEntity);
                // 如果设置为默认，则将之前的默认数据取消
                setDefault(addDTO.getIsDefault(), addDTO.getBusinessTypeCode());
                orderTypeItemService.save(orderTypeItemEntity);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchUpdate(List<OrderTypeItemUpdateDTO> updateDTOS) {
        List<Integer> ids = updateDTOS.stream().map(OrderTypeItemUpdateDTO::getId).collect(Collectors.toList());
        List<OrderTypeItemEntity> itemEntities = orderTypeItemService.listByIds(ids);
        Map<String, List<OrderTypeItemEntity>> map = itemEntities.stream().collect(Collectors.groupingBy(OrderTypeItemEntity::getBusinessTypeCode));
        // 同个业务类型下至少要有一个默认和启用
        for (Map.Entry<String, List<OrderTypeItemEntity>> entry : map.entrySet()) {
            String businessType = entry.getKey();
            List<OrderTypeItemEntity> itemEntityList = entry.getValue();
            List<Integer> itemIds = itemEntityList.stream().map(OrderTypeItemEntity::getId).collect(Collectors.toList());
            List<OrderTypeItemUpdateDTO> itemUpdateDTOS = updateDTOS.stream().filter(updateDTO -> itemIds.contains(updateDTO.getId())).collect(Collectors.toList());
            // 查询系统已存在的单据类型列表
            boolean defaultExist = orderTypeItemService.lambdaQuery().eq(OrderTypeItemEntity::getBusinessTypeCode, businessType)
                    .eq(OrderTypeItemEntity::getIsDefault, true).exists();
            boolean isDefault = itemUpdateDTOS.stream().anyMatch(OrderTypeItemUpdateDTO::getIsDefault);
            if (!defaultExist && !isDefault) {
                throw new ResponseException(RespCodeEnum.AT_LEAST_ONE_DEFAULT_IS_REQUIRED);
            }
            boolean enableExist = orderTypeItemService.lambdaQuery()
                    .eq(OrderTypeItemEntity::getBusinessTypeCode, businessType)
                    .eq(OrderTypeItemEntity::getEnable, true).exists();
            boolean enable = itemUpdateDTOS.stream().anyMatch(OrderTypeItemUpdateDTO::getEnable);
            if (!enableExist && !enable) {
                throw new ResponseException(RespCodeEnum.AT_LEAST_ONE_DEFAULT_IS_ENABLE);
            }
            for (OrderTypeItemUpdateDTO updateDTO : itemUpdateDTOS) {
                OrderTypeItemEntity orderTypeItemEntity = JacksonUtil.convertObject(updateDTO, OrderTypeItemEntity.class);
                String username = authService.getUsername();
                orderTypeItemEntity.setUpdateBy(username);
                orderTypeItemEntity.setUpdateTime(new Date());
                // 如果设置为默认，则将之前的默认数据取消
                setDefault(updateDTO.getIsDefault(), businessType);
                orderTypeItemService.updateById(orderTypeItemEntity);
            }
        }
    }

    @Override
    public List<BusinessTypeListVO> getOrderTypeListByOrderCategory(OrderTypeSelectDTO selectDTO) {
        // 展示类型不传泽默认查询所有
        if (StringUtils.isBlank(selectDTO.getShowType())) {
            selectDTO.setShowType(OrderTypeShowTypeEnum.SHOW_ALL.getCode());
        }
        // 通过单据大类获取业务类型
        List<OrderTypeConfigEntity> businessTypeList = this.lambdaQuery().eq(OrderTypeConfigEntity::getRelatedCategoryCode, selectDTO.getCategoryCode()).list();
        if (CollectionUtils.isEmpty(businessTypeList)) {
            throw new ResponseException(RespCodeEnum.CANNOT_FIND_CATEGORY_CODE_TYPE);
        }
        List<String> businessTypeFullPathCodes = businessTypeList.stream().map(OrderTypeConfigEntity::getCode).collect(Collectors.toList());
        Map<String, List<OrderTypeItemEntity>> map = orderTypeItemService.lambdaQuery()
                .in(OrderTypeItemEntity::getBusinessTypeCode, businessTypeFullPathCodes)
                .eq(OrderTypeShowTypeEnum.SHOW_ENABLE.getCode().equals(selectDTO.getShowType()), OrderTypeItemEntity::getEnable, true)
                .list().stream()
                .collect(Collectors.groupingBy(OrderTypeItemEntity::getBusinessTypeCode));
        return businessTypeList.stream().map(businessTypeEntity -> {
            List<OrderTypeItemEntity> itemEntities = map.getOrDefault(businessTypeEntity.getCode(), new ArrayList<>());
            List<BusinessTypeListVO.OrderTypeListVO> orderTypeListVOS = itemEntities.stream()
                    .map(o -> BusinessTypeListVO.OrderTypeListVO.builder()
                            .orderType(o.getCode())
                            .orderTypeName(o.getName())
                            .isDefault(o.getIsDefault())
                            .build()
                    )
                    .collect(Collectors.toList());
            return BusinessTypeListVO.builder()
                    .businessTypeCode(businessTypeEntity.getCode())
                    .businessTypeName(businessTypeEntity.getName())
                    .isDefault(businessTypeEntity.getIsDefault())
                    .orderTypeListVOList(orderTypeListVOS)
                    .build();
        }).collect(Collectors.toList());
    }

    @Override
    public List<BusinessTypeListVO> getOrderTypeListByBusinessType(OrderTypeSelectDTO selectDTO) {
        OrderTypeConfigEntity businessTypeEntity = this.lambdaQuery().eq(OrderTypeConfigEntity::getCode, selectDTO.getBusinessCode()).one();
        if (Objects.isNull(businessTypeEntity)) {
            throw new ResponseException(RespCodeEnum.CANNOT_FIND_ORDER_TYPE);
        }
        List<OrderTypeItemEntity> orderTypeItemEntities = orderTypeItemService.lambdaQuery()
                .eq(OrderTypeItemEntity::getBusinessTypeCode, selectDTO.getBusinessCode())
                .eq(OrderTypeShowTypeEnum.SHOW_ENABLE.getCode().equals(selectDTO.getShowType()), OrderTypeItemEntity::getEnable, true)
                .list();
        List<BusinessTypeListVO.OrderTypeListVO> orderTypeListVOS = orderTypeItemEntities.stream()
                .map(o -> BusinessTypeListVO.OrderTypeListVO.builder()
                        .orderType(o.getCode())
                        .orderTypeName(o.getName())
                        .isDefault(o.getIsDefault())
                        .build()
                )
                .collect(Collectors.toList());

        return Stream.of(BusinessTypeListVO.builder()
                        .businessTypeCode(businessTypeEntity.getCode())
                        .businessTypeName(businessTypeEntity.getName())
                        .isDefault(businessTypeEntity.getIsDefault())
                        .orderTypeListVOList(orderTypeListVOS)
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public OrderTypeInfoVO getDefaultOrderTypeCodeByCategoryCode(String categoryCode) {
        // 查询启用态数据
        List<BusinessTypeListVO> vos = getOrderTypeListByOrderCategory(OrderTypeSelectDTO.builder().categoryCode(categoryCode).showType(OrderTypeShowTypeEnum.SHOW_ENABLE.getCode()).build());
        // 获取默认业务类型下的默认单据类型
        BusinessTypeListVO businessTypeListVO = vos.stream().filter(BusinessTypeListVO::getIsDefault).findFirst().orElse(null);
        if (Objects.isNull(businessTypeListVO) || CollectionUtils.isEmpty(businessTypeListVO.getOrderTypeListVOList())) {
            throw new ResponseException(RespCodeEnum.CANNOT_FIND_ORDER_TYPE);
        }
        BusinessTypeListVO.OrderTypeListVO orderTypeListVO = businessTypeListVO.getOrderTypeListVOList()
                .stream().filter(BusinessTypeListVO.OrderTypeListVO::getIsDefault)
                .findFirst().orElse(null);
        if (Objects.isNull(orderTypeListVO)) {
            throw new ResponseException(RespCodeEnum.CANNOT_FIND_ORDER_TYPE);
        }
        return OrderTypeInfoVO.builder()
                .businessTypeCode(businessTypeListVO.getBusinessTypeCode())
                .businessTypeName(businessTypeListVO.getBusinessTypeName())
                .orderType(orderTypeListVO.getOrderType())
                .orderTypeName(orderTypeListVO.getOrderTypeName())
                .build();
    }

    @Override
    public OrderTypeInfoVO getDefaultOrderTypeCodeByBusinessCode(String businessCode) {
        List<BusinessTypeListVO> vos = getOrderTypeListByBusinessType(OrderTypeSelectDTO.builder().businessCode(businessCode)
                .showType(OrderTypeShowTypeEnum.SHOW_ENABLE.getCode())
                .build());
        // 获取默认业务类型下的默认单据类型
        if (CollectionUtils.isEmpty(vos)) {
            throw new ResponseException(RespCodeEnum.CANNOT_FIND_ORDER_TYPE);
        }
        BusinessTypeListVO businessTypeListVO = vos.get(0);
        BusinessTypeListVO.OrderTypeListVO orderTypeListVO = businessTypeListVO.getOrderTypeListVOList()
                .stream().filter(BusinessTypeListVO.OrderTypeListVO::getIsDefault)
                .findFirst().orElse(null);
        if (Objects.isNull(orderTypeListVO)) {
            throw new ResponseException(RespCodeEnum.CANNOT_FIND_ORDER_TYPE);
        }
        return OrderTypeInfoVO.builder()
                .businessTypeCode(businessTypeListVO.getBusinessTypeCode())
                .businessTypeName(businessTypeListVO.getBusinessTypeName())
                .orderType(orderTypeListVO.getOrderType())
                .orderTypeName(orderTypeListVO.getOrderTypeName())
                .build();
    }

    @Override
    public OrderTypeInfoVO getOrderTypeByCategoryCodeAndOrderTypeName(String categoryCode, String orderTypeName) {
        List<BusinessTypeListVO> vos = getOrderTypeListByOrderCategory(OrderTypeSelectDTO.builder().categoryCode(categoryCode).build());
        for (BusinessTypeListVO businessTypeListVO : vos) {
            List<BusinessTypeListVO.OrderTypeListVO> orderTypeListVOS = businessTypeListVO.getOrderTypeListVOList();
            for (BusinessTypeListVO.OrderTypeListVO orderTypeListVO : orderTypeListVOS) {
                if (orderTypeListVO.getOrderTypeName().equals(orderTypeName)) {
                    return OrderTypeInfoVO.builder()
                            .businessTypeCode(businessTypeListVO.getBusinessTypeCode())
                            .businessTypeName(businessTypeListVO.getBusinessTypeName())
                            .orderType(orderTypeListVO.getOrderType())
                            .orderTypeName(orderTypeListVO.getOrderTypeName())
                            .build();
                }
            }
        }
        return null;
    }

    @Override
    public OrderTypeInfoVO getBusinessTypeByCategoryCodeAndOrderTypeCode(String categoryCode, String orderTypeCode) {
        List<BusinessTypeListVO> vos = getOrderTypeListByOrderCategory(OrderTypeSelectDTO.builder().categoryCode(categoryCode).build());
        for (BusinessTypeListVO businessTypeListVO : vos) {
            List<BusinessTypeListVO.OrderTypeListVO> orderTypeListVOS = businessTypeListVO.getOrderTypeListVOList();
            for (BusinessTypeListVO.OrderTypeListVO orderTypeListVO : orderTypeListVOS) {
                if (orderTypeListVO.getOrderType().equals(orderTypeCode)) {
                    return OrderTypeInfoVO.builder()
                            .businessTypeCode(businessTypeListVO.getBusinessTypeCode())
                            .businessTypeName(businessTypeListVO.getBusinessTypeName())
                            .orderType(orderTypeListVO.getOrderType())
                            .orderTypeName(orderTypeListVO.getOrderTypeName())
                            .build();
                }
            }
        }
        throw new ResponseException(RespCodeEnum.CANNOT_FIND_ORDER_TYPE);
    }

    @Override
    public List<OrderTypeInfoVO> tileOrderTypeListByOrderCategory(String categoryCode) {
        List<BusinessTypeListVO> list = getOrderTypeListByOrderCategory(OrderTypeSelectDTO.builder().categoryCode(categoryCode).build());
        return list.stream()
                .flatMap(vo -> vo.getOrderTypeListVOList().stream())
                .map(vo -> OrderTypeInfoVO.builder()
                        .orderType(vo.getOrderType())
                        .orderTypeName(vo.getOrderTypeName())
                        .build())
                .collect(Collectors.toList());
    }

    private void showName(List<OrderTypeItemEntity> result) {
        List<String> usernames = Stream.concat(
                result.stream().map(OrderTypeItemEntity::getCreateBy),
                result.stream().map(OrderTypeItemEntity::getUpdateBy)
        ).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<String, String> userNameNickMap = userService.getUserNameNickMap(usernames);
        for (OrderTypeItemEntity e : result) {
            e.setCreateByName(userNameNickMap.get(e.getCreateBy()));
            e.setUpdateByName(userNameNickMap.get(e.getUpdateBy()));
            // 查询关联的业务类型
            OrderTypeConfigEntity businessEntity = this.lambdaQuery().eq(OrderTypeConfigEntity::getCode, e.getBusinessTypeCode()).one();
            e.setBusinessTypName(businessEntity.getName());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefaultBusinessType(String code) {
        // 1. 查询当前业务类型
        OrderTypeConfigEntity currentBusinessType = this.lambdaQuery()
                .eq(OrderTypeConfigEntity::getCode, code)
                .one();

        if (Objects.isNull(currentBusinessType)) {
            throw new ResponseException(RespCodeEnum.CANNOT_FIND_ORDER_TYPE);
        }

        // 2. 取消同一单据大类下其他业务类型的默认状态
        this.lambdaUpdate()
                .eq(OrderTypeConfigEntity::getRelatedCategoryCode, currentBusinessType.getRelatedCategoryCode())
                .set(OrderTypeConfigEntity::getIsDefault, false)
                .update();

        // 3. 设置当前业务类型为默认
        String username = authService.getUsername();
        // 添加空值检查，如果获取不到用户名，使用默认值
        if (StringUtils.isBlank(username)) {
            username = "admin";
        }
        this.lambdaUpdate()
                .eq(OrderTypeConfigEntity::getCode, code)
                .set(OrderTypeConfigEntity::getIsDefault, true)
                .set(OrderTypeConfigEntity::getUpdateBy, username)
                .set(OrderTypeConfigEntity::getUpdateTime, new Date())
                .update();
    }

}


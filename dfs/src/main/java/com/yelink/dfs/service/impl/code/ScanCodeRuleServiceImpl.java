package com.yelink.dfs.service.impl.code;

import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.code.ScanCodeRuleDataFormatEnum;
import com.yelink.dfs.constant.code.ScanCodeRuleResolverTypeEnum;
import com.yelink.dfs.constant.code.ScanCodeRuleStateEnum;
import com.yelink.dfs.constant.code.ScanCodeRuleTypeEnum;
import com.yelink.dfs.entity.code.ScanCodeRuleEntity;
import com.yelink.dfs.entity.code.ScanCodeRuleResolverEntity;
import com.yelink.dfs.entity.code.dto.ScanCodeRuleFieldDTO;
import com.yelink.dfs.entity.common.ApiTransformInvoker;
import com.yelink.dfs.mapper.code.ScanCodeRuleMapper;
import com.yelink.dfs.open.v2.code.dto.ScanCodeRuleQueryDTO;
import com.yelink.dfs.service.code.ScanCodeRuleResolverService;
import com.yelink.dfs.service.code.ScanCodeRuleService;
import com.yelink.dfs.utils.SqlUtil;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.dto.ScanCodeRuleGetDTO;
import com.yelink.dfscommon.dto.ScanCodeRuleResolverDTO;
import com.yelink.dfscommon.dto.ScanCodeRuleSelectDTO;
import com.yelink.dfscommon.utils.WrapperUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2022-04-12 09:31
 */
@Slf4j
@AllArgsConstructor
@Service
public class ScanCodeRuleServiceImpl extends ServiceImpl<ScanCodeRuleMapper, ScanCodeRuleEntity> implements ScanCodeRuleService {

    private ScanCodeRuleResolverService scanCodeRuleResolverService;

    @Override
    public Page<ScanCodeRuleEntity> list(ScanCodeRuleSelectDTO scanCodeRuleSelectDTO) {
        Page<ScanCodeRuleEntity> page = new Page<>();
        LambdaQueryWrapper<ScanCodeRuleEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        WrapperUtil.like(lambdaQueryWrapper, ScanCodeRuleEntity::getCode, scanCodeRuleSelectDTO.getCode());
        WrapperUtil.like(lambdaQueryWrapper, ScanCodeRuleEntity::getName, scanCodeRuleSelectDTO.getName());
        WrapperUtil.like(lambdaQueryWrapper, ScanCodeRuleEntity::getValue, scanCodeRuleSelectDTO.getValue());
        WrapperUtil.like(lambdaQueryWrapper, ScanCodeRuleEntity::getRemark, scanCodeRuleSelectDTO.getRemark());
        WrapperUtil.eq(lambdaQueryWrapper, ScanCodeRuleEntity::getState, scanCodeRuleSelectDTO.getState());
        if (StringUtils.isNotBlank(scanCodeRuleSelectDTO.getFieldCode())) {
            Set<Integer> ids = scanCodeRuleResolverService.lambdaQuery().select(ScanCodeRuleResolverEntity::getCodeRuleId)
                    .like(ScanCodeRuleResolverEntity::getFieldCode, scanCodeRuleSelectDTO.getFieldCode()).list()
                    .stream().map(ScanCodeRuleResolverEntity::getCodeRuleId).collect(Collectors.toSet());
            if (CollectionUtils.isEmpty(ids)) {
                return page;
            }
            lambdaQueryWrapper.in(ScanCodeRuleEntity::getId, ids);
        }
        // 状态过滤
        if (StringUtils.isNotBlank(scanCodeRuleSelectDTO.getStates())) {
            List<Integer> states = Arrays.stream(scanCodeRuleSelectDTO.getStates().split(Constant.SEP)).map(Integer::parseInt).collect(Collectors.toList());
            lambdaQueryWrapper.in(ScanCodeRuleEntity::getState, states);
        }
        lambdaQueryWrapper.orderByDesc(ScanCodeRuleEntity::getId);
        if (scanCodeRuleSelectDTO.getCurrent() == null || scanCodeRuleSelectDTO.getSize() == null) {
            List<ScanCodeRuleEntity> list = this.list(lambdaQueryWrapper);
            page.setRecords(list).setCurrent(1).setSize(list.size()).setTotal(list.size());
        } else {
            page = this.page(new Page<>(scanCodeRuleSelectDTO.getCurrent(), scanCodeRuleSelectDTO.getSize()), lambdaQueryWrapper);
        }
        showName(page.getRecords());
        return page;
    }

    /**
     * 展示名称
     *
     * @param list
     */
    private void showName(List<ScanCodeRuleEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        for (ScanCodeRuleEntity entity : list) {
            // 状态名称
            entity.setStateName(ScanCodeRuleStateEnum.getNameByCode(entity.getState()));
            // 类型名称
            entity.setTypeName(ScanCodeRuleTypeEnum.getNameByCode(entity.getType()));
            // 返回数据格式名称
            entity.setDataFormatName(ScanCodeRuleDataFormatEnum.getNameByCode(entity.getType()));
            if (ScanCodeRuleTypeEnum.SCRIPT.getCode().equals(entity.getType())) {
                continue;
            }
            // 自定义规则列表
            Map<String, List<ScanCodeRuleResolverEntity>> resolverRuleMap = scanCodeRuleResolverService.getResolverRuleMap(entity.getId());
            List<ScanCodeRuleFieldDTO> fieldList = new ArrayList<>();
            for (Map.Entry<String, List<ScanCodeRuleResolverEntity>> entry : resolverRuleMap.entrySet()) {
                ScanCodeRuleFieldDTO build = ScanCodeRuleFieldDTO.builder().fieldCode(entry.getKey()).resolverEntities(entry.getValue()).build();
                if (CollectionUtils.isNotEmpty(build.getResolverEntities())) {
                    build.setSeq(build.getResolverEntities().get(0).getId());
                }
                fieldList.add(build);
            }
            fieldList.sort(Comparator.comparing(ScanCodeRuleFieldDTO::getSeq));
            entity.setFieldList(fieldList);
        }
    }

    /**
     * 获取解码逻辑
     *
     * @param scanCodeRuleGetDTO
     * @return
     */
    @Override
    public ScanCodeRuleEntity getByCode(ScanCodeRuleGetDTO scanCodeRuleGetDTO) {
        LambdaQueryWrapper<ScanCodeRuleEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(ScanCodeRuleEntity::getCode, scanCodeRuleGetDTO.getCode()).eq(ScanCodeRuleEntity::getState, 1);
        ScanCodeRuleEntity entity = this.getOne(lambdaQueryWrapper);
        if (Objects.isNull(entity)) {
            return null;
        }
        showName(Stream.of(entity).collect(Collectors.toList()));
        return entity;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(ScanCodeRuleEntity scanCodeRuleEntity) {
        if (StringUtils.isBlank(scanCodeRuleEntity.getCode())) {
            scanCodeRuleEntity.setCode(RandomUtil.randomString(10));
        }
        Long count = this.lambdaQuery().eq(ScanCodeRuleEntity::getCode, scanCodeRuleEntity.getCode()).count();
        if (count > 0) {
            throw new ResponseException("编码重复");
        }
        Long count2 = this.lambdaQuery().eq(ScanCodeRuleEntity::getCode, scanCodeRuleEntity.getCode()).count();
        if (count2 > 0) {
            throw new ResponseException("名称重复");
        }
        if (ScanCodeRuleTypeEnum.SCRIPT.getCode().equals(scanCodeRuleEntity.getType()) && StringUtils.isBlank(scanCodeRuleEntity.getValue())) {
            throw new ResponseException("转换脚本不能为空");
        }
        this.save(scanCodeRuleEntity);
        scanCodeRuleResolverService.add(scanCodeRuleEntity);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void edit(ScanCodeRuleEntity scanCodeRuleEntity) {
        LambdaQueryWrapper<ScanCodeRuleEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(ScanCodeRuleEntity::getCode, scanCodeRuleEntity.getCode()).ne(ScanCodeRuleEntity::getId, scanCodeRuleEntity.getId());
        long count = this.count(lambdaQueryWrapper);
        if (count > 0) {
            throw new ResponseException("编码重复");
        }
        this.updateById(scanCodeRuleEntity);
        scanCodeRuleResolverService.add(scanCodeRuleEntity);
    }

    @Override
    public Object resolver(ScanCodeRuleResolverDTO dto) {
        ScanCodeRuleEntity entity = this.lambdaQuery().eq(ScanCodeRuleEntity::getCode, dto.getRuleCode()).one();
        if (entity == null) {
            throw new ResponseException("未找到对应的解码规则");
        }
        // 停用时不对条码进行解析
        if (ScanCodeRuleStateEnum.DISABLE.getCode().equals(entity.getState())) {
            return dto.getScanCode();
        }
        // 自定义脚本
        if (ScanCodeRuleTypeEnum.SCRIPT.getCode().equals(entity.getType())) {
            return ApiTransformInvoker.jsTransform(entity.getValue(), dto.getScanCode(), "数据转换");
        } else {
            // 自定义规则
            Map<String, List<ScanCodeRuleResolverEntity>> resolverMap = scanCodeRuleResolverService.getResolverRuleMap(entity.getId());
            Map<String, String> resolver = resolver(resolverMap, dto.getScanCode());
            if (ScanCodeRuleDataFormatEnum.STRING.getCode().equals(entity.getDataFormat())) {
                return resolver.get("result");
            } else {
                return resolver;
            }
        }
    }

    /**
     * 条码解析
     *
     * @param resolverMap
     * @param productFlowCode
     * @return
     */
    private Map<String, String> resolver(Map<String, List<ScanCodeRuleResolverEntity>> resolverMap, String productFlowCode) {
        Map<String, String> result = new HashMap<>();
        for (Map.Entry<String, List<ScanCodeRuleResolverEntity>> entry : resolverMap.entrySet()) {
            String tempCode = productFlowCode;
            List<ScanCodeRuleResolverEntity> list = entry.getValue();
            for (ScanCodeRuleResolverEntity resolverEntity : list) {
                String resolverType = resolverEntity.getResolverType();
                String resolverConfigOne = resolverEntity.getResolverConfigOne();
                String resolverConfigTwo = resolverEntity.getResolverConfigTwo();
                if (ScanCodeRuleResolverTypeEnum.SUBSTRING.getCode().equals(resolverType)) {
                    int beginIndex = Integer.parseInt(resolverConfigOne) - 1;
                    int endIndex = beginIndex + Integer.parseInt(resolverConfigTwo);
                    if (endIndex > tempCode.length()) {
                        endIndex = tempCode.length();
                    }
                    try {
                        tempCode = tempCode.substring(beginIndex, endIndex);
                    } catch (Exception e) {
                        throw new ResponseException("解码失败，无法截取出符合配置的字符");
                    }
                } else if (ScanCodeRuleResolverTypeEnum.REPLACE.getCode().equals(resolverType)) {
                    tempCode = tempCode.replace(resolverConfigOne, resolverConfigTwo);
                } else if (ScanCodeRuleResolverTypeEnum.SPLIT.getCode().equals(resolverType)) {
                    String[] split = StringUtils.split(tempCode, resolverConfigOne);
                    int index = Integer.parseInt(resolverConfigTwo) - 1;
                    if (index >= split.length) {
                        throw new ResponseException("解码失败，无法分割出符合配置的字符");
                    }
                    tempCode = split[index];
                }
            }
            result.put(entry.getKey(), tempCode);
        }
        return result;
    }

    @Override
    public Object resolverTest(ScanCodeRuleEntity entity) {
        // 自定义脚本
        if (ScanCodeRuleTypeEnum.SCRIPT.getCode().equals(entity.getType())) {
            return ApiTransformInvoker.jsTransform(entity.getValue(), entity.getTestCode(), "数据转换");
        } else {
            // 自定义规则
            List<ScanCodeRuleResolverEntity> resolverEntities = scanCodeRuleResolverService.getResolverEntities(entity);
            Map<String, List<ScanCodeRuleResolverEntity>> resolverMap = resolverEntities.stream().collect(Collectors.groupingBy(ScanCodeRuleResolverEntity::getFieldCode));
            Map<String, String> resolver = resolver(resolverMap, entity.getTestCode());
            if (ScanCodeRuleDataFormatEnum.STRING.getCode().equals(entity.getDataFormat())) {
                return resolver.get("result");
            } else {
                return resolver;
            }
        }
    }

    @Override
    public ScanCodeRuleEntity detailById(Integer id) {
        ScanCodeRuleEntity entity = this.getById(id);
        this.showName(Stream.of(entity).collect(Collectors.toList()));
        return entity;
    }

    @Override
    public Page<ScanCodeRuleEntity> list2(ScanCodeRuleQueryDTO dto) {
        String sql = SqlUtil.getSql(dto);
        Page<ScanCodeRuleEntity> page = this.baseMapper.getList(sql, dto.getPage());
        this.showName(page.getRecords());
        return page;
    }

}

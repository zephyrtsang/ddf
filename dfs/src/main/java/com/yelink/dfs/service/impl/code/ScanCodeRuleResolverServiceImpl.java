package com.yelink.dfs.service.impl.code;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.code.ScanCodeRuleDataFormatEnum;
import com.yelink.dfs.constant.code.ScanCodeRuleResolverTypeEnum;
import com.yelink.dfs.constant.code.ScanCodeRuleTypeEnum;
import com.yelink.dfs.entity.code.ScanCodeRuleEntity;
import com.yelink.dfs.entity.code.ScanCodeRuleResolverEntity;
import com.yelink.dfs.entity.code.dto.ScanCodeRuleFieldDTO;
import com.yelink.dfs.mapper.code.ScanCodeRuleResolverMapper;
import com.yelink.dfs.service.code.ScanCodeRuleResolverService;
import com.yelink.dfscommon.constant.ResponseException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2022-04-12 09:31
 */
@Slf4j
@AllArgsConstructor
@Service
public class ScanCodeRuleResolverServiceImpl extends ServiceImpl<ScanCodeRuleResolverMapper, ScanCodeRuleResolverEntity> implements ScanCodeRuleResolverService {

    @Override
    public void add(ScanCodeRuleEntity entity) {
        this.lambdaUpdate().eq(ScanCodeRuleResolverEntity::getCodeRuleId, entity.getId()).remove();
        if (ScanCodeRuleTypeEnum.SCRIPT.getCode().equals(entity.getType())) {
            return;
        }
        List<ScanCodeRuleResolverEntity> resolverEntities = getResolverEntities(entity);
        this.saveBatch(resolverEntities);
    }

    @Override
    public List<ScanCodeRuleResolverEntity> getResolverEntities(ScanCodeRuleEntity entity) {
        List<ScanCodeRuleFieldDTO> fieldList = entity.getFieldList();
        if (CollectionUtils.isEmpty(fieldList)) {
            throw new ResponseException("类型为自定义规则时，自定义解码字段列表不能为空");
        }
        Set<String> fieldCodeSet = fieldList.stream().map(ScanCodeRuleFieldDTO::getFieldCode).collect(Collectors.toSet());
        if (fieldCodeSet.size() != fieldList.size()) {
            throw new ResponseException("存在相同的自定义解码字段");
        }
        List<ScanCodeRuleResolverEntity> resolverEntities = new ArrayList<>();
        for (ScanCodeRuleFieldDTO dto : fieldList) {
            if (ScanCodeRuleDataFormatEnum.JSON.getCode().equals(entity.getDataFormat()) && StringUtils.isBlank(dto.getFieldCode())) {
                throw new ResponseException("自定义字段不能为空");
            }
            List<ScanCodeRuleResolverEntity> list = dto.getResolverEntities();
            if (CollectionUtils.isEmpty(list)) {
                throw new ResponseException("类型为自定义规则时，自定义规则列表不能为空");
            }
            list.forEach(o -> {
                checkRuleResolver(o);
                o.setId(null);
                o.setCodeRuleId(entity.getId());
                o.setFieldCode(dto.getFieldCode());
            });
            resolverEntities.addAll(list);
        }
        return resolverEntities;
    }

    /**
     * 校验规则
     *
     * @param resolverEntity
     */
    private void checkRuleResolver(ScanCodeRuleResolverEntity resolverEntity) {
        String resolverType = resolverEntity.getResolverType();
        String resolverConfigOne = resolverEntity.getResolverConfigOne();
        String resolverConfigTwo = resolverEntity.getResolverConfigTwo();
        if (StringUtils.isBlank(resolverType) || StringUtils.isBlank(resolverConfigOne) || StringUtils.isBlank(resolverConfigTwo)) {
            throw new ResponseException("自定义规则配置错误，配置信息不能为空");
        }
        if (ScanCodeRuleResolverTypeEnum.SUBSTRING.getCode().equals(resolverType)) {
            if (isNotPositiveInteger(resolverConfigOne) || isNotPositiveInteger(resolverConfigTwo)) {
                throw new ResponseException("截取的起始位置和宽度必须为正整数");
            }
        } else if (ScanCodeRuleResolverTypeEnum.SPLIT.getCode().equals(resolverType)) {
            if (isNotPositiveInteger(resolverConfigTwo)) {
                throw new ResponseException("分割的列必须为正整数");
            }
        }
    }

    /**
     * 判断是不是正整数
     *
     * @param str
     * @return
     */
    private boolean isPositiveInteger(String str) {
        return str.matches("^[1-9]\\d*$");
    }

    /**
     * @param str
     * @return
     */
    private boolean isNotPositiveInteger(String str) {
        return !isPositiveInteger(str);
    }

    @Override
    public Map<String, List<ScanCodeRuleResolverEntity>> getResolverRuleMap(Integer codeRuleId) {
        List<ScanCodeRuleResolverEntity> list = this.lambdaQuery().eq(ScanCodeRuleResolverEntity::getCodeRuleId, codeRuleId).list();
        for (ScanCodeRuleResolverEntity resolverEntity : list) {
            resolverEntity.setResolverTypeName(ScanCodeRuleResolverTypeEnum.getNameByCode(resolverEntity.getResolverType()));
        }
        return list.stream().collect(Collectors.groupingBy(ScanCodeRuleResolverEntity::getFieldCode));
    }
}

package com.yelink.dfs.service.impl.code;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.code.CodeResolverTypeEnum;
import com.yelink.dfs.entity.code.CodeResolverRuleEntity;
import com.yelink.dfs.entity.code.CodeResolverRuleLineEntity;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.mapper.code.CodeResolverRuleMapper;
import com.yelink.dfs.open.v2.code.dto.CodeResolverRuleQueryDTO;
import com.yelink.dfs.service.code.CodeResolverRuleLineService;
import com.yelink.dfs.service.code.CodeResolverRuleService;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.utils.SqlUtil;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.utils.WrapperUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.List;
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
public class CodeResolverRuleServiceImpl extends ServiceImpl<CodeResolverRuleMapper, CodeResolverRuleEntity> implements CodeResolverRuleService {
    private CodeResolverRuleLineService codeResolverRuleLineService;
    private ProductionLineService productionLineService;

    /**
     * 获取条码解析规则列表
     *
     * @param code
     * @param name
     * @param codePrefix
     * @param currentPage
     * @param size
     * @return
     */
    @Override
    public Page<CodeResolverRuleEntity> list(String code, String name, String codePrefix, Integer lineId, Integer currentPage, Integer size) {
        Page<CodeResolverRuleEntity> page = new Page<>();
        LambdaQueryWrapper<CodeResolverRuleEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        WrapperUtil.like(lambdaQueryWrapper, CodeResolverRuleEntity::getCode, code);
        WrapperUtil.like(lambdaQueryWrapper, CodeResolverRuleEntity::getName, name);
        WrapperUtil.like(lambdaQueryWrapper, CodeResolverRuleEntity::getCodePrefix, codePrefix);
        //根据产线筛选
        if (lineId != null) {
            LambdaQueryWrapper<CodeResolverRuleLineEntity> lambdaQueryWrapper1 = new LambdaQueryWrapper<>();
            lambdaQueryWrapper1.eq(CodeResolverRuleLineEntity::getLineId, lineId);
            List<CodeResolverRuleLineEntity> codeResolverRuleLineEntityList = codeResolverRuleLineService.list(lambdaQueryWrapper1);
            if (CollectionUtils.isEmpty(codeResolverRuleLineEntityList)) {
                return page;
            }
            List<Integer> ruleIds = codeResolverRuleLineEntityList.stream().map(CodeResolverRuleLineEntity::getRuleId).collect(Collectors.toList());
            lambdaQueryWrapper.in(CodeResolverRuleEntity::getId, ruleIds);
        }
        lambdaQueryWrapper.orderByDesc(CodeResolverRuleEntity::getCode)
                .orderByDesc(CodeResolverRuleEntity::getId);
        if (currentPage == null || size == null) {
            List<CodeResolverRuleEntity> list = this.list(lambdaQueryWrapper);
            page.setRecords(list).setTotal(list.size()).setCurrent(1).setSize(list.size());
        } else {
            page = this.page(new Page<>(currentPage, size), lambdaQueryWrapper);
        }
        if (!CollectionUtils.isEmpty(page.getRecords())) {
            //拿到lineIDs
            for (CodeResolverRuleEntity codeResolverRuleEntity : page.getRecords()) {
                setLineIdAndName(codeResolverRuleEntity);
            }
        }
        return page;
    }

    /**
     * set规则对应lineIds
     *
     * @param codeResolverRuleEntity
     * @return
     */
    private void setLineIdAndName(CodeResolverRuleEntity codeResolverRuleEntity) {
        LambdaQueryWrapper<CodeResolverRuleLineEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(CodeResolverRuleLineEntity::getRuleId, codeResolverRuleEntity.getId());
        List<CodeResolverRuleLineEntity> list = codeResolverRuleLineService.list(lambdaQueryWrapper);
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        List<Integer> ids = list.stream().map(CodeResolverRuleLineEntity::getLineId).collect(Collectors.toList());
        LambdaQueryWrapper<ProductionLineEntity> lineEntityLambdaQueryWrapper = new LambdaQueryWrapper<>();
        lineEntityLambdaQueryWrapper.in(ProductionLineEntity::getProductionLineId, ids);
        List<ProductionLineEntity> lineEntities = productionLineService.list(lineEntityLambdaQueryWrapper);
        List<String> names = lineEntities.stream().map(ProductionLineEntity::getName).collect(Collectors.toList());
        codeResolverRuleEntity.setLineIds(StringUtils.join(ids.toArray(), Constant.SEP));
        codeResolverRuleEntity.setLineNames(StringUtils.join(names.toArray(), Constant.SEP));
    }

    /**
     * 添加条码解析规则
     *
     * @param codeResolverRuleEntity
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(CodeResolverRuleEntity codeResolverRuleEntity) {
        //条码前缀不能重复
        checkRule(codeResolverRuleEntity);
        codeResolverRuleEntity.setName(CodeResolverTypeEnum.getNameByCode(codeResolverRuleEntity.getCode()));
        this.save(codeResolverRuleEntity);
        //增加产线关联
        addRuleLine(codeResolverRuleEntity);
    }

    /**
     * 修改条码解析规则
     *
     * @param codeResolverRuleEntity
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void edit(CodeResolverRuleEntity codeResolverRuleEntity) {
        checkRule(codeResolverRuleEntity);
        this.updateById(codeResolverRuleEntity);
        //删除原先关联
        LambdaUpdateWrapper<CodeResolverRuleLineEntity> lineUpdateWrapper = new LambdaUpdateWrapper<>();
        lineUpdateWrapper.eq(CodeResolverRuleLineEntity::getRuleId, codeResolverRuleEntity.getId());
        codeResolverRuleLineService.remove(lineUpdateWrapper);
        //增加产线关联
        addRuleLine(codeResolverRuleEntity);
    }

    /**
     * 增加规则产线关联
     *
     * @param codeResolverRuleEntity
     */
    private void addRuleLine(CodeResolverRuleEntity codeResolverRuleEntity) {
        if (StringUtils.isNotBlank(codeResolverRuleEntity.getLineIds())) {
            String[] list = codeResolverRuleEntity.getLineIds().split(Constant.SEP);
            for (String s : list) {
                CodeResolverRuleLineEntity codeResolverRuleLineEntity = CodeResolverRuleLineEntity.builder()
                        .ruleId(codeResolverRuleEntity.getId())
                        .lineId(Integer.valueOf(s))
                        .build();
                codeResolverRuleLineService.save(codeResolverRuleLineEntity);
            }
        }
    }

    /**
     * 校验条码重复
     *
     * @param codeResolverRuleEntity
     */
    private void checkRule(CodeResolverRuleEntity codeResolverRuleEntity) {
        //条码前缀不能重复
        LambdaQueryWrapper<CodeResolverRuleEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(CodeResolverRuleEntity::getCodePrefix, codeResolverRuleEntity.getCodePrefix());
        lambdaQueryWrapper.eq(CodeResolverRuleEntity::getCode, codeResolverRuleEntity.getCode());
        WrapperUtil.ne(lambdaQueryWrapper, CodeResolverRuleEntity::getId, codeResolverRuleEntity.getId());
        List<CodeResolverRuleEntity> list = this.list(lambdaQueryWrapper);
        if (!CollectionUtils.isEmpty(list)) {
            throw new ResponseException("同种类型请不要添加相同前缀规则");
        }
    }

    @Override
    public Page<CodeResolverRuleEntity> getList(CodeResolverRuleQueryDTO dto) {
        String sql = SqlUtil.getSql(dto);
        Page<CodeResolverRuleEntity> page = this.baseMapper.getList(sql, dto.getPage());
        page.getRecords().forEach(this::setLineIdAndName);
        return page;
    }

}

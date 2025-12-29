package com.yelink.dfs.service.impl.model;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.common.UserAuthenService;
import com.yelink.dfs.constant.rule.RulePrefixEnum;
import com.yelink.dfs.entity.model.CapacityLabelBasicUnitRelationEntity;
import com.yelink.dfs.entity.model.CapacityLabelEntity;
import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.entity.model.dto.CapacityLabelSelectDTO;
import com.yelink.dfs.entity.model.dto.WorkCenterRelevanceDTO;
import com.yelink.dfs.entity.model.vo.CapacityLabelResourceVO;
import com.yelink.dfs.mapper.model.CapacityLabelMapper;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.model.CapacityLabelBasicUnitRelationService;
import com.yelink.dfs.service.model.CapacityLabelService;
import com.yelink.dfs.service.order.RuleSeqService;
import com.yelink.dfs.service.product.ProcedureDefCapacityLabelRelationService;
import com.yelink.dfs.service.rule.NumberRuleService;
import com.yelink.dfs.service.user.SysTeamService;
import com.yelink.dfs.utils.CodeDuplicateCheckUtil;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.ModelEnum;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.rule.NumberCodeDTO;
import com.yelink.dfscommon.constant.model.WorkCenterTypeEnum;
import com.yelink.dfscommon.dto.dfs.RuleSeqDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 能力标签定义表Service实现类
 */
@Service
public class CapacityLabelServiceImpl extends ServiceImpl<CapacityLabelMapper, CapacityLabelEntity> implements CapacityLabelService {

    @Resource
    private CapacityLabelBasicUnitRelationService basicUnitRelationService;
    @Resource
    private ProcedureDefCapacityLabelRelationService procedureDefCapacityLabelRelationService;
    @Resource
    private UserAuthenService userAuthenService;
    @Resource
    private SysUserService userService;
    @Resource
    private RuleSeqService ruleSeqService;
    @Resource
    private NumberRuleService numberRuleService;
    @Resource
    private ProductionLineService productionLineService;
    @Resource
    private SysTeamService teamService;
    @Resource
    private DeviceService deviceService;

    @Override
    public CapacityLabelEntity getByLabelCode(String labelCode) {
        CapacityLabelEntity one = this.lambdaQuery().eq(CapacityLabelEntity::getLabelCode, labelCode).one();
        if (Objects.isNull(one)) {
            return null;
        }
        // 查询关联的生产资源
        List<CapacityLabelBasicUnitRelationEntity> relationEntities = basicUnitRelationService.getByLabelCode(labelCode);
        one.setBasicUnitRelationEntities(relationEntities);
        return one;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(CapacityLabelEntity entity) {
        // 产能标签编码生成逻辑调整
        if (Objects.nonNull(entity.getNumberRuleId())) {
            // 有numberRuleId时，使用编码规则生成编码
            RuleSeqDTO.RuleSeqDTOBuilder ruleSeqBuilder = RuleSeqDTO.builder().id(entity.getNumberRuleId());

            // 如果传入了编码，将其作为人工输入信息
            if (org.apache.commons.lang3.StringUtils.isNotBlank(entity.getLabelCode())) {
                Map<String, String> numberMap = new HashMap<>();
                numberMap.put(RulePrefixEnum.ARTIFICIAL_TYPE.getCode(), entity.getLabelCode());
                ruleSeqBuilder.numberMap(numberMap);
            }

            // 使用工具类创建重复检查函数并生成唯一编码
            String uniqueCode = CodeDuplicateCheckUtil.generateUniqueCode(ruleSeqBuilder.build(), this, CapacityLabelEntity::getLabelCode);
            entity.setLabelCode(uniqueCode);
        } else {
            // 没有numberRuleId的情况
            if (org.apache.commons.lang3.StringUtils.isBlank(entity.getLabelCode())) {
                // 传入的编码为空且没有numberRuleId，抛出异常
                throw new ResponseException(RespCodeEnum.NEED_NUMBER_RULE);
            } else {
                // 传入的编码有值但没有numberRuleId，直接使用传入的编码作为最终值
                // 编码、名称都不能重复，检查编码重复
                Long codeCount = this.lambdaQuery().eq(CapacityLabelEntity::getLabelCode, entity.getLabelCode()).count();
                if (codeCount > 0) {
                    throw new ResponseException("编码重复");
                }
            }
        }
        // 名称重复检查仍然需要
        Long nameCount = this.lambdaQuery().eq(CapacityLabelEntity::getLabelName, entity.getLabelName()).count();
        if (nameCount > 0) {
            throw new ResponseException("名称重复");
        }
        String username = userAuthenService.getUsername();
        Date date = new Date();
        entity.setCreateTime(date);
        entity.setUpdateTime(date);
        entity.setCreateBy(username);
        entity.setUpdateBy(username);
        if (CollectionUtils.isNotEmpty(entity.getBasicUnitRelationEntities())) {
            for (CapacityLabelBasicUnitRelationEntity relationEntity : entity.getBasicUnitRelationEntities()) {
                relationEntity.setLabelCode(entity.getLabelCode());
            }
        }
        this.save(entity);
        basicUnitRelationService.batchAdd(entity.getBasicUnitRelationEntities());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(CapacityLabelEntity entity) {
        // 编码、名称都不能重复
        Long codeCount = this.lambdaQuery().ne(CapacityLabelEntity::getId, entity.getId()).eq(CapacityLabelEntity::getLabelCode, entity.getLabelCode()).count();
        Long nameCount = this.lambdaQuery().ne(CapacityLabelEntity::getId, entity.getId()).eq(CapacityLabelEntity::getLabelName, entity.getLabelName()).count();
        if (codeCount > 0 || nameCount > 0) {
            throw new ResponseException("编码或名称重复");
        }
        String username = userAuthenService.getUsername();
        entity.setUpdateTime(new Date());
        entity.setUpdateBy(username);
        if (CollectionUtils.isNotEmpty(entity.getBasicUnitRelationEntities())) {
            for (CapacityLabelBasicUnitRelationEntity relationEntity : entity.getBasicUnitRelationEntities()) {
                relationEntity.setLabelCode(entity.getLabelCode());
            }
        }
        this.updateById(entity);
        basicUnitRelationService.deleteByLabelCode(entity.getLabelCode());
        basicUnitRelationService.batchAdd(entity.getBasicUnitRelationEntities());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Integer id) {
        CapacityLabelEntity labelEntity = this.getById(id);
        basicUnitRelationService.deleteByLabelCode(labelEntity.getLabelCode());
        procedureDefCapacityLabelRelationService.deleteByLabelCode(labelEntity.getLabelCode());
        this.removeById(id);
    }

    @Override
    public Page<CapacityLabelEntity> getList(CapacityLabelSelectDTO selectDTO) {
        LambdaQueryWrapper<CapacityLabelEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.isNotBlank(selectDTO.getLabelCode()), CapacityLabelEntity::getLabelCode, selectDTO.getLabelCode());
        wrapper.like(StringUtils.isNotBlank(selectDTO.getLabelName()), CapacityLabelEntity::getLabelName, selectDTO.getLabelName());
        wrapper.orderByDesc(CapacityLabelEntity::getCreateTime);
        Page<CapacityLabelEntity> page = this.page(selectDTO.buildPage(), wrapper);
        if (CollectionUtils.isNotEmpty(page.getRecords())) {
            List<String> usernames = page.getRecords().stream().map(CapacityLabelEntity::getCreateBy).collect(Collectors.toList());
            List<String> updateBys = page.getRecords().stream().map(CapacityLabelEntity::getUpdateBy).collect(Collectors.toList());
            usernames.addAll(updateBys);
            Map<String, String> userNameNickMap = userService.getUserNameNickMap(usernames);
            for (CapacityLabelEntity entity : page.getRecords()) {
                List<CapacityLabelBasicUnitRelationEntity> relationEntities = basicUnitRelationService.getByLabelCode(entity.getLabelCode());
                String basicUnitRelationNames = relationEntities.stream().map(CapacityLabelBasicUnitRelationEntity::getProductionBasicUnitName).collect(Collectors.joining(Constants.SEP));
                entity.setBasicUnitRelationNames(basicUnitRelationNames);
                entity.setBasicUnitRelationEntities(relationEntities);
                entity.setCreateByName(userNameNickMap.get(entity.getCreateBy()));
                entity.setUpdateByName(userNameNickMap.get(entity.getUpdateBy()));
            }
        }
        return page;
    }

    @Override
    public List<CapacityLabelResourceVO> productResourceList() {
        List<CapacityLabelResourceVO> resourceVOS = new ArrayList<>();
        // 制造单元
        List<CapacityLabelResourceVO.ResourceVO> lines = productionLineService.list().stream()
                .map(o -> CapacityLabelResourceVO.ResourceVO.builder()
                        .productionBasicUnitId(o.getProductionLineId())
                        .productionBasicUnitName(o.getName())
                        .build()
                ).collect(Collectors.toList());
        CapacityLabelResourceVO line = CapacityLabelResourceVO.builder()
                .productionBasicUnitType(WorkCenterTypeEnum.LINE.getCode())
                .productionBasicUnitTypeName(WorkCenterTypeEnum.LINE.getName())
                .resourceVOs(lines)
                .build();
        // 设备
        List<CapacityLabelResourceVO.ResourceVO> devices = deviceService.list().stream()
                .map(o -> CapacityLabelResourceVO.ResourceVO.builder()
                        .productionBasicUnitId(o.getDeviceId())
                        .productionBasicUnitName(o.getDeviceName())
                        .build()
                ).collect(Collectors.toList());
        CapacityLabelResourceVO device = CapacityLabelResourceVO.builder()
                .productionBasicUnitType(WorkCenterTypeEnum.DEVICE.getCode())
                .productionBasicUnitTypeName(WorkCenterTypeEnum.DEVICE.getName())
                .resourceVOs(devices)
                .build();
        // 班组
        List<CapacityLabelResourceVO.ResourceVO> teams = teamService.list().stream()
                .map(o -> CapacityLabelResourceVO.ResourceVO.builder()
                        .productionBasicUnitId(o.getId())
                        .productionBasicUnitName(o.getTeamName())
                        .build()
                ).collect(Collectors.toList());
        CapacityLabelResourceVO team = CapacityLabelResourceVO.builder()
                .productionBasicUnitType(WorkCenterTypeEnum.TEAM.getCode())
                .productionBasicUnitTypeName(WorkCenterTypeEnum.TEAM.getName())
                .resourceVOs(teams)
                .build();
        resourceVOS.add(line);
        resourceVOS.add(device);
        resourceVOS.add(team);
        return resourceVOS;
    }
}
package com.yelink.dfs.service.impl.product;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.product.ReplaceBomMaterialEntity;
import com.yelink.dfs.entity.product.ReplaceSchemeMaterialEntity;
import com.yelink.dfs.entity.product.vo.ReplaceSchemeRelateBomVO;
import com.yelink.dfs.mapper.product.ReplaceBomMaterialMapper;
import com.yelink.dfs.service.product.ReplaceBomMaterialService;
import com.yelink.dfs.service.product.ReplaceSchemeMaterialService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author shenzm
 * @Date 2022-09-21 10:40
 */
@Service
@AllArgsConstructor
public class ReplaceBomMaterialServiceImpl extends ServiceImpl<ReplaceBomMaterialMapper, ReplaceBomMaterialEntity> implements ReplaceBomMaterialService {
    private final ReplaceSchemeMaterialService replaceSchemeMaterialService;

    @Override
    public void saveRelateBom(List<ReplaceSchemeRelateBomVO> bomVOS, Set<Integer> ids) {
        List<ReplaceBomMaterialEntity> replaceBomMaterialEntities = this.lambdaQuery().in(ReplaceBomMaterialEntity::getReplaceMaterialId, ids).list();
        Set<Integer> collect1 = replaceBomMaterialEntities.stream().map(ReplaceBomMaterialEntity::getBomMaterialId).collect(Collectors.toSet());
        Set<Integer> collect2 = bomVOS == null ? new HashSet<>() : bomVOS.stream().map(ReplaceSchemeRelateBomVO::getBomMaterialId).collect(Collectors.toSet());
        collect1.removeAll(collect2);
        //取消和BOM关联则要删除对应的数据
        LambdaQueryWrapper<ReplaceBomMaterialEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(!collect1.isEmpty(), ReplaceBomMaterialEntity::getBomMaterialId, collect1);
        wrapper.in(!ids.isEmpty(), ReplaceBomMaterialEntity::getReplaceMaterialId, ids);
        this.remove(wrapper);
        //新增或修改则需要变更关联表
        List<ReplaceBomMaterialEntity> bomMaterialEntities = new ArrayList<>();
        if (null != bomVOS) {
            for (ReplaceSchemeRelateBomVO bomVO : bomVOS) {
                //检验bom已经关联的替代物料数
                List<ReplaceBomMaterialEntity> list = this.lambdaQuery().eq(ReplaceBomMaterialEntity::getBomMaterialId, bomVO.getBomMaterialId())
                        .in(ReplaceBomMaterialEntity::getReplaceMaterialId, ids).list();
                if (list.size() != ids.size()) {
                    //将替代物料没有关联上bom子物料的重新关联上
                    Set<Integer> collect = list.stream().map(ReplaceBomMaterialEntity::getReplaceMaterialId).collect(Collectors.toSet());
                    ids.removeAll(collect);
                    ids.stream().map(integer -> ReplaceBomMaterialEntity.builder()
                            .bomId(bomVO.getId())
                            .bomMaterialId(bomVO.getBomMaterialId())
                            .replaceMaterialId(integer)
                            .extendOne(bomVO.getExtendOne())
                            .build()).forEach(bomMaterialEntities::add);
                }
            }
        }
        this.saveBatch(bomMaterialEntities);
    }

    @Override
    public void removeAllRelateBomAndAgainAdd(List<ReplaceSchemeRelateBomVO> relateBoms, String replaceSchemeCode) {
        List<Integer> replaceMaterialIds = replaceSchemeMaterialService.lambdaQuery()
                .eq(ReplaceSchemeMaterialEntity::getSchemeCode, replaceSchemeCode)
                .list().stream().map(ReplaceSchemeMaterialEntity::getId).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(replaceMaterialIds)) {
            return;
        }
        // 删除关联的所有记录,然后重新添加
        this.lambdaUpdate()
                .in(ReplaceBomMaterialEntity::getReplaceMaterialId, replaceMaterialIds)
                .remove();
        List<ReplaceBomMaterialEntity> saves = new ArrayList<>();
        if (!CollectionUtils.isEmpty(relateBoms)) {
            for (Integer replaceMaterialId : replaceMaterialIds) {
                for (ReplaceSchemeRelateBomVO relateBom : relateBoms) {
                    saves.add(ReplaceBomMaterialEntity.builder()
                            .bomId(relateBom.getId())
                            .bomMaterialId(relateBom.getBomMaterialId())
                            .replaceMaterialId(replaceMaterialId)
                            .extendOne(relateBom.getExtendOne())
                            .build());
                }
            }
            this.saveBatch(saves);
        }
    }

    @Override
    public void addNewRelateBom(List<ReplaceSchemeRelateBomVO> relateBoms, String replaceSchemeCode) {
        List<Integer> replaceMaterialIds = replaceSchemeMaterialService.lambdaQuery()
                .eq(ReplaceSchemeMaterialEntity::getSchemeCode, replaceSchemeCode)
                .list().stream().map(ReplaceSchemeMaterialEntity::getId).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(replaceMaterialIds) || CollectionUtils.isEmpty(relateBoms)) {
            return;
        }
        List<ReplaceBomMaterialEntity> saves = new ArrayList<>();
        for (ReplaceSchemeRelateBomVO relateBom : relateBoms) {
            Integer bomId = relateBom.getId();
            Integer bomMaterialId = relateBom.getBomMaterialId();

            Set<Integer> existReplaceMaterialIds = this.lambdaQuery()
                    .in(ReplaceBomMaterialEntity::getReplaceMaterialId, replaceMaterialIds)
                    .eq(ReplaceBomMaterialEntity::getBomId, bomId)
                    .eq(ReplaceBomMaterialEntity::getBomMaterialId, bomMaterialId)
                    .list().stream().map(ReplaceBomMaterialEntity::getReplaceMaterialId).collect(Collectors.toSet());

            List<Integer> tempReplaceMaterialIds = replaceMaterialIds.stream().filter(id -> !existReplaceMaterialIds.contains(id)).collect(Collectors.toList());
            for (Integer replaceMaterialId : tempReplaceMaterialIds) {
                saves.add(ReplaceBomMaterialEntity.builder()
                        .bomId(bomId)
                        .bomMaterialId(bomMaterialId)
                        .replaceMaterialId(replaceMaterialId)
                        .extendOne(relateBom.getExtendOne())
                        .build());
            }
        }
        this.saveBatch(saves);
    }

    @Override
    public List<ReplaceBomMaterialEntity> listByBomMaterialId(Integer bomMaterialId) {
        return this.lambdaQuery()
                .eq(ReplaceBomMaterialEntity::getBomMaterialId, bomMaterialId)
                .list();
    }
}

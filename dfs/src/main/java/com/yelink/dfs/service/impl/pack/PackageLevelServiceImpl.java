package com.yelink.dfs.service.impl.pack;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.pack.PackageLevelEntity;
import com.yelink.dfs.entity.pack.PackageSchemeEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.mapper.pack.PackageLevelMapper;
import com.yelink.dfs.mapper.product.MaterialMapper;
import com.yelink.dfs.service.pack.PackageLevelService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.utils.MathUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2021-05-21 14:14
 */
@Service
public class PackageLevelServiceImpl extends ServiceImpl<PackageLevelMapper, PackageLevelEntity> implements PackageLevelService {

    @Resource
    private MaterialMapper materialMapper;

    @Override
    public List<PackageLevelEntity> getBySchemeCode(String schemeCode) {
        LambdaQueryWrapper<PackageLevelEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PackageLevelEntity::getSchemeCode, schemeCode)
                .eq(PackageLevelEntity::getSeq, Constants.ONE);
        List<PackageLevelEntity> list = this.list(queryWrapper);
        showName(list);
        return list;
    }

    @Override
    public Boolean deleteBySchemeCode(String schemeCode) {
        LambdaQueryWrapper<PackageLevelEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PackageLevelEntity::getSchemeCode, schemeCode);
        return this.remove(queryWrapper);
    }

    @Override
    public List<PackageLevelEntity> listPackageLevelByPackageLevelId(Integer packageLevelId) {
        PackageLevelEntity byId = this.getById(packageLevelId);
        List<PackageLevelEntity> packageLevels = new ArrayList<>();
        if (Objects.nonNull(byId)) {
            packageLevels = this.lambdaQuery().eq(PackageLevelEntity::getSchemeCode, byId.getSchemeCode())
                    .eq(PackageLevelEntity::getSeq, Constants.ONE).list();
        }
        return packageLevels;
    }

    @Override
    public List<PackageLevelEntity> getLevels(List<String> schemeCodes) {
        List<PackageLevelEntity> list = this.lambdaQuery().in(CollectionUtils.isNotEmpty(schemeCodes), PackageLevelEntity::getSchemeCode, schemeCodes).list();
        showName(list);
        return list;
    }

    @Override
    public void showName(List<PackageLevelEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        Set<String> materialCodes = list.stream().map(PackageLevelEntity::getPackageMaterialCode).filter(StringUtils::isNotBlank).collect(Collectors.toSet());
        materialCodes.addAll(list.stream().map(PackageLevelEntity::getMaterialCode).filter(StringUtils::isNotBlank).collect(Collectors.toSet()));
        QueryWrapper<MaterialEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().in(MaterialEntity::getCode, materialCodes);
        Map<String, MaterialEntity> materialEntityMap = materialMapper.selectList(wrapper)
                .stream().collect(Collectors.toMap(MaterialEntity::getCode, v -> v));
        for (PackageLevelEntity levelEntity : list) {
            MaterialEntity packageMaterialFields = materialEntityMap.get(levelEntity.getPackageMaterialCode());
            levelEntity.setPackageMaterialFields(packageMaterialFields);
            if (packageMaterialFields != null) {
                // 旧数据兼容
                levelEntity.setContainerName(packageMaterialFields.getName());
                levelEntity.setUnit(packageMaterialFields.getUnit());
            }
            MaterialEntity materialFields = materialEntityMap.get(levelEntity.getMaterialCode());
            levelEntity.setMaterialFields(materialEntityMap.get(levelEntity.getMaterialCode()));
            if (materialFields != null) {
                levelEntity.setMaterialName(materialFields.getName());
            }
        }
    }

    @Override
    public void add(List<PackageLevelEntity> packageLevelEntities, PackageSchemeEntity schemeEntity) {
        if (CollectionUtils.isEmpty(packageLevelEntities)) {
            return;
        }
        // 层级序号
        Map<Integer, Integer> seqMap = new HashMap<>();
        for (PackageLevelEntity entity : packageLevelEntities) {
            if (entity.getPackageMaterialCode().equals(entity.getMaterialCode())) {
                throw new ResponseException("包装物料不能和被包装物料相同");
            }
            // 不能设置ID为null，层级ID在包装记录里有关联
            // levelEntity.setId(null);
            entity.setSchemeCode(schemeEntity.getSchemeCode());
            Integer seq = seqMap.getOrDefault(entity.getLevel(), 0);
            seq++;
            entity.setSeq(seq);
            seqMap.put(entity.getLevel(), seq);
        }
        // 按照层级分组
        Map<Integer, List<PackageLevelEntity>> levelMap = packageLevelEntities.stream().collect(Collectors.groupingBy(PackageLevelEntity::getLevel));
        List<Integer> levels = new ArrayList<>(levelMap.keySet());
        // 按照层级排序
        Collections.sort(levels);
        Set<String> allMaterialCodes = new HashSet<>();
        for (Integer level : levels) {
            List<PackageLevelEntity> levelEntities = levelMap.get(level);
            Set<String> materialCodes = levelEntities.stream().map(PackageLevelEntity::getMaterialCode).collect(Collectors.toSet());
            if (materialCodes.size() != levelEntities.size()) {
                throw new ResponseException("同一层存在相同的被包装物料");
            }
            String packageMaterialCode = levelEntities.get(0).getPackageMaterialCode();
            // 循环检查
            if (allMaterialCodes.contains(packageMaterialCode)) {
                throw new ResponseException("包装循环");
            }
            allMaterialCodes.addAll(materialCodes);
        }
        this.saveBatch(packageLevelEntities);
    }

    @Override
    public List<PackageLevelEntity> getSameLevelMaterials(Integer packageLevelId) {
        PackageLevelEntity levelEntity = this.getById(packageLevelId);
        return this.lambdaQuery().eq(PackageLevelEntity::getSchemeCode, levelEntity.getSchemeCode())
                .eq(PackageLevelEntity::getLevel, levelEntity.getLevel())
                .orderByAsc(PackageLevelEntity::getSeq)
                .list();
    }

    @Override
    public Integer getMaxLevel(String schemeCode) {
        QueryWrapper<PackageLevelEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.select("max(level) as level");
        queryWrapper.lambda().eq(PackageLevelEntity::getSchemeCode, schemeCode);
        PackageLevelEntity entity = this.getOne(queryWrapper);
        return entity.getLevel();
    }

    @Override
    public Map<Integer, Double> getLevelTotalPackageFactor(List<String> schemeCodes) {
        Map<Integer, Double> result = new HashMap<>();
        // 查询所有的主被包装物料层
        Map<String, List<PackageLevelEntity>> levelMap = this.lambdaQuery().in(PackageLevelEntity::getSchemeCode, schemeCodes)
                .eq(PackageLevelEntity::getSeq, Constants.ONE)
                .list()
                .stream().collect(Collectors.groupingBy(PackageLevelEntity::getSchemeCode));
        levelMap.forEach((k, v) -> {
            // 按照层级排序
            v.sort(Comparator.comparing(PackageLevelEntity::getLevel));
            Double levelTotalPackageFactor = 0.0d;
            for (PackageLevelEntity entity : v) {
                // 计算本层总包装系数
                levelTotalPackageFactor = MathUtil.add(levelTotalPackageFactor, entity.getPackageFactor());
                result.put(entity.getId(), levelTotalPackageFactor);
            }
        });
        return result;
    }
}

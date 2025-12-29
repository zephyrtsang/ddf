package com.yelink.dfs.service.impl.model;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.model.FacilitiesImgEnum;
import com.yelink.dfs.entity.model.GeneralDictionaryEntity;
import com.yelink.dfs.mapper.model.GeneralDictionaryMapper;
import com.yelink.dfs.service.model.GeneralDictionaryService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


/**
 * @description: 数据字典业务实现
 * @author: shuang
 * @time: 2020/12/7
 */
@Service
@Slf4j
@AllArgsConstructor
public class GeneralDictionaryServiceImpl extends ServiceImpl<GeneralDictionaryMapper, GeneralDictionaryEntity> implements GeneralDictionaryService {

    @Override
    public GeneralDictionaryEntity selectByNumber(String number) {
        QueryWrapper<GeneralDictionaryEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(GeneralDictionaryEntity::getNumber, number);
        return this.getOne(queryWrapper);
    }

    @Override
    public List<GeneralDictionaryEntity> listByParentNumber(String number) {
        QueryWrapper<GeneralDictionaryEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(GeneralDictionaryEntity::getParentNumber, number);
        queryWrapper.lambda().orderByDesc(GeneralDictionaryEntity::getCreateTime);
        return this.list(queryWrapper);
    }

    @Override
    public List<GeneralDictionaryEntity> listAllByParentNumber(String number) {
        QueryWrapper<GeneralDictionaryEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(GeneralDictionaryEntity::getParentNumber, number);
        queryWrapper.lambda().orderByDesc(GeneralDictionaryEntity::getCreateTime);
        List<GeneralDictionaryEntity> list = this.list(queryWrapper);
        if (CollectionUtils.isEmpty(list)) {
            return list;
        }

        //递归查询
        for (GeneralDictionaryEntity li : list) {
            selectGeneralDictionary(li);
        }
        return list;
    }

    @Override
    public List<GeneralDictionaryEntity> facilityImgList() {
        QueryWrapper<GeneralDictionaryEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(GeneralDictionaryEntity::getParentNumber, FacilitiesImgEnum.FACILITIES.getCode());
        queryWrapper.lambda().orderByDesc(GeneralDictionaryEntity::getCreateTime);
        return this.list(queryWrapper);
    }

    @Override
    public List<GeneralDictionaryEntity> connectImgList() {
        QueryWrapper<GeneralDictionaryEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(GeneralDictionaryEntity::getParentNumber, FacilitiesImgEnum.CONNECT.getCode());
        queryWrapper.lambda().orderByDesc(GeneralDictionaryEntity::getCreateTime);
        return this.list(queryWrapper);
    }

    /**
     * 递归查询类型信息
     *
     * @param generalDictionaryEntity
     */
    private void selectGeneralDictionary(GeneralDictionaryEntity generalDictionaryEntity) {
        QueryWrapper<GeneralDictionaryEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(GeneralDictionaryEntity::getParentNumber, generalDictionaryEntity.getNumber());
        queryWrapper.lambda().orderByDesc(GeneralDictionaryEntity::getCreateTime);
        List<GeneralDictionaryEntity> list = this.list(queryWrapper);

        List<GeneralDictionaryEntity> result = Optional.ofNullable(list).orElse(new ArrayList<>());
        generalDictionaryEntity.setChildren(result);
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        for (GeneralDictionaryEntity li : list) {
            selectGeneralDictionary(li);
        }

    }
}

package com.yelink.dfs.service.impl.synchronize;

import com.alibaba.fastjson.JSONArray;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.service.impl.synchronize.common.TableSynService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfscommon.constant.SynTableConstant;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author Huangxiaochneg
 * @description: 物料同步逻辑
 * @time 2021/8/26 11:23
 */
@Slf4j
@AllArgsConstructor
@Service(SynTableConstant.MATERIAL)
public class SynMaterialServiceImpl implements TableSynService {

    private MaterialService materialService;

    @Override
    public void deal(String data) {
        JSONArray jsonArray = JSONArray.parseArray(data);
        if (jsonArray==null) {
            return;
        }
        List<MaterialEntity> list = jsonArray.toJavaList(MaterialEntity.class);
        if (list.size() > 100) {
            materialService.saveOrUpdateBatch(list, 10);
        } else {
            //如果不是初次同步则按code来判断新增还是修改
            for (MaterialEntity materialEntity : list) {
                MaterialEntity materialEntityTemp = materialService.getSimpleMaterialByCode(materialEntity.getCode());
                if (materialEntityTemp == null) {
                    materialService.save(materialEntity);
                } else {
                    materialEntity.setId(materialEntityTemp.getId());
                    materialService.updateById(materialEntity);
                }
            }
        }

    }
}

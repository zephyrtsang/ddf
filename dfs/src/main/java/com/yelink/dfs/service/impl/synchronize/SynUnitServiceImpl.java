package com.yelink.dfs.service.impl.synchronize;

import com.alibaba.fastjson.JSONArray;
import com.yelink.dfs.constant.DictTypeEnum;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.impl.synchronize.common.TableSynService;
import com.yelink.dfscommon.constant.SynTableConstant;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author Huangxiaochneg
 * @description: 单位同步逻辑
 * @time 2021/8/26 11:23
 */
@Slf4j
@AllArgsConstructor
@Service(SynTableConstant.UNIT)
public class SynUnitServiceImpl implements TableSynService {
    private DictService dictService;

    @Override
    public void deal(String data) {
        JSONArray jsonArray = JSONArray.parseArray(data);
        if (jsonArray==null) {
            return;
        }
        List<DictEntity> list = jsonArray.toJavaList(DictEntity.class);
        list.forEach(dictEntity -> {
            dictEntity.setType(DictTypeEnum.UNIT.getType());
        });
        dictService.saveOrUpdateBatch(list, 10);

    }
}

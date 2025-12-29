package com.yelink.dfs.service.impl.barcode;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.mapper.barcode.LabelModuleConfigMapper;
import com.yelink.dfs.service.barcode.LabelModuleConfigService;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.entity.dfs.barcode.LabelModuleConfigEntity;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-08-04 17:44
 */
@Slf4j
@Service
public class LabelModuleConfigServiceImpl extends ServiceImpl<LabelModuleConfigMapper, LabelModuleConfigEntity> implements LabelModuleConfigService {

    @Override
    public void upsertLabelModule(List<LabelModuleConfigEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            throw new ResponseException("列表不能为空");

        }
        Set<String> typeCodes = list.stream().map(LabelModuleConfigEntity::getTypeCode).collect(Collectors.toSet());
        // 删除旧数据
        this.lambdaUpdate().in(LabelModuleConfigEntity::getTypeCode, typeCodes).remove();
        list.forEach(o -> o.setId(null));
        this.saveBatch(list);
    }
}

package com.yelink.dfs.service.impl.stock;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.stock.DeliveryApplicationMaterialEntity;
import com.yelink.dfs.mapper.stock.DeliveryApplicationMaterialMapper;
import com.yelink.dfs.service.stock.DeliveryApplicationMaterialService;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-05-10 10:31
 */
@Service
public class DeliveryApplicationMaterialServiceImpl extends ServiceImpl<DeliveryApplicationMaterialMapper, DeliveryApplicationMaterialEntity> implements DeliveryApplicationMaterialService {
    @Override
    public List<DeliveryApplicationMaterialEntity> getMaterialsByCodes(List<String> singletonList) {
        if (CollectionUtils.isEmpty(singletonList)) {
            return new ArrayList<>();
        }
        return this.lambdaQuery()
                .in(DeliveryApplicationMaterialEntity::getDeliveryApplicationNum, singletonList)
                .list();
    }

}

package com.yelink.dfs.service.impl.order;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.order.BomTileEntity;
import com.yelink.dfs.mapper.order.BomTileMapper;
import com.yelink.dfs.service.order.BomTileService;
import org.springframework.stereotype.Service;

/**
 * Service
 *
 * @author zhuang
 * @Date 2022-01-07 11:20
 */
@Service
public class BomTileServiceImpl extends ServiceImpl<BomTileMapper, BomTileEntity> implements BomTileService {

    @Override
    public void removeByBomMaterialCode(String bomMaterialCode) {
        UpdateWrapper<BomTileEntity> updateWrapper = new UpdateWrapper<>();
        updateWrapper.lambda()
                .eq(BomTileEntity::getBomMaterialCode, bomMaterialCode);
        remove(updateWrapper);
    }
}

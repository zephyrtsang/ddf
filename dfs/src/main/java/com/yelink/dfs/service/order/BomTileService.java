package com.yelink.dfs.service.order;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.BomTileEntity;


/**
 * Service
 *
 * @author zhuang
 * @Date 2022-01-07 11:20
 */
public interface BomTileService extends IService<BomTileEntity> {

    /**
     * 通过bom物料编码删除 bom平铺关系表
     *
     * @param bomMaterialCode bom物料编码
     */
    void removeByBomMaterialCode(String bomMaterialCode);
}

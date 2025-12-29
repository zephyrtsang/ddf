package com.yelink.dfs.service.product;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.product.ProductEntity;
import com.yelink.dfscommon.entity.ams.ProductOrderEntity;
import com.yelink.dfscommon.entity.ams.dto.ProcedureProcessVO;

import java.util.List;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-03-08 09:32
 */
public interface ProductService extends IService<ProductEntity> {
    Page<ProductEntity> list(String name, String code, Integer currentPage, Integer size);

    ProductEntity getOneByCode(String productCode);

    /**
     * 通过产品编号查询产品
     *
     * @param productCode
     * @return
     */
    ProductEntity selectByCode(String productCode);

    /**
     * 保存产品信息
     *
     * @param
     * @return
     */
    boolean saveEntity(ProductEntity product);



    void dealProcedureAlias(List<ProductOrderEntity> productOrders);
}

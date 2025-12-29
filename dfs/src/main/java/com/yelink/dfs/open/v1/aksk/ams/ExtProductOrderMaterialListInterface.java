package com.yelink.dfs.open.v1.aksk.ams;

import com.yelink.dfscommon.dto.ams.open.order.MaterialListCodeDetailDTO;
import com.yelink.dfscommon.dto.ams.open.order.ProductOrderMaterialListSelectOpenDTO;
import com.yelink.dfscommon.entity.ams.ProductOrderMaterialListEntity;
import com.yelink.dfscommon.pojo.PageResult;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author zhuangwq
 * @description: 调用ams对外 生产订单用料清单接口
 * @time 2023/3/3 10:35
 */
public interface ExtProductOrderMaterialListInterface {

    /**
     * 查询生产订单用料清单列表（可分页查询）
     *
     * @param materialListSelectDTO
     * @return
     */
    PageResult<ProductOrderMaterialListEntity> getProductOrderMaterialListList(@RequestBody ProductOrderMaterialListSelectOpenDTO materialListSelectDTO);

    /**
     * 通过编号查询生产订单用料清单详情
     *
     * @param param
     * @return
     */
    ProductOrderMaterialListEntity getProductOrderMaterialListDetailByCode(@RequestBody MaterialListCodeDetailDTO param);


}

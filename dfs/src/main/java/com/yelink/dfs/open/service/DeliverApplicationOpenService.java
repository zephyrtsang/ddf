package com.yelink.dfs.open.service;

import com.yelink.dfs.entity.stock.DeliveryApplicationEntity;
import com.yelink.dfs.open.v2.order.dto.BatchDeleteOrderDTO;
import com.yelink.dfs.open.v2.order.dto.BatchDeleteOrderMaterialDTO;
import com.yelink.dfs.open.v2.order.dto.DeliveryApplicationAddDTO;
import com.yelink.dfs.open.v2.order.dto.DeliveryApplicationAddReturnVO;
import com.yelink.dfs.open.v2.order.dto.DeliveryApplicationMaterialAddDTO;
import com.yelink.dfs.open.v2.order.dto.DeliveryApplicationMaterialUpdateDTO;
import com.yelink.dfs.open.v2.order.dto.DeliveryApplicationMaterialVO;
import com.yelink.dfs.open.v2.order.dto.DeliveryApplicationQueryDTO;
import com.yelink.dfs.open.v2.order.dto.DeliveryApplicationV2SelectDTO;
import com.yelink.dfs.open.v2.order.dto.DeliveryApplicationV2UpdateDTO;
import com.yelink.dfscommon.dto.MyPage;

import java.util.List;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2022-08-22 15:15
 */
public interface DeliverApplicationOpenService {


    List<String> batchAdd(List<DeliveryApplicationAddDTO> purchaseRequestAddDTOS);
    /**
     * 新增物料行信息
     */
    List<Integer> materialsBatchAdd(List<DeliveryApplicationMaterialAddDTO> purchaseRequestMaterialAddDTOS);
    /**
     * 批量更新基础信息
     */
    void batchUpdate(List<DeliveryApplicationV2UpdateDTO> purchaseRequestUpdateV2DTOS);
    /**
     * 批量删除单据信息
     */
    void batchDelete(BatchDeleteOrderDTO batchDeleteOrderDTO);
    /**
     * 更新物料行信息
     */
    void materialsBatchUpdate(List<DeliveryApplicationMaterialUpdateDTO> purchaseRequestMaterialUpdateDTOS);
    /**
     * 查询详情基础信息
     */
    DeliveryApplicationEntity detail(DeliveryApplicationV2SelectDTO orderDetailSelectDTO);
    /**
     * 删除物料行信息
     */
    void materialsBatchDelete(List<BatchDeleteOrderMaterialDTO> batchDeleteOrderDTO);
    /**
     * 查询基础信息
     */
    MyPage<DeliveryApplicationEntity> getList(DeliveryApplicationQueryDTO queryDTO);
    /**
     * 物料行查询
     */
    MyPage<DeliveryApplicationMaterialVO> materialsList(DeliveryApplicationQueryDTO queryDTO);

    void upsert(List<DeliveryApplicationAddDTO> saleOrderAddDTOList);

    List<DeliveryApplicationAddReturnVO> getAddInfo(List<String> strings);
}

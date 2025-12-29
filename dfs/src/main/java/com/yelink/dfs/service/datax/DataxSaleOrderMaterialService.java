package com.yelink.dfs.service.datax;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.constant.DsName;
import com.yelink.dfs.entity.datax.DataxSaleOrderMaterialEntity;
import com.yelink.dfs.entity.target.dto.SaleOrderQueryDTO;


/**
 * @author idea
 */
@DS(DsName.METRICS)
public interface DataxSaleOrderMaterialService extends IService<DataxSaleOrderMaterialEntity> {

    /**
     * 1.1销售订单总数 - 一段时间内产生销售订单的数量
     * 统计方法：销售订单计数
     * @param dto 入参
     * @return  计数
     */
    Double saleOrderCount(SaleOrderQueryDTO dto);

    /**
     * 1.1.2 应交付订单数 - 一段时间内交付的销售订单数
     * 统计方法：销售订单计数
     * 统计条件：要货时间 <= 时间区间
     * @param dto 入参
     * @return 计数
     */
    Double saleOrderShouldDeliveredCount(SaleOrderQueryDTO dto);

    /**
     * 1.2已交付订单数 - 一段时间内交付的销售订单数
     * 统计方法：销售订单计数
     * 统计条件：状态为已发货
     * @param dto 入参
     * @return 计数
     */
    Double saleOrderDeliveredCount(SaleOrderQueryDTO dto);

    /**
     * 1.3及时交付订单数 - 一段时间内交付的销售订单数
     * 统计方法：销售订单计数
     * 统计条件：状态为已发货、发货时间 <= 要货时间
     * @param dto 入参
     * @return 计数
     */
    Double saleOrderDeliveredTimelyCount(SaleOrderQueryDTO dto);

    /**
     * 1.4延期交付订单数 - 一段时间内交付但超出了预计时间的销售订单数
     * 统计方法：销售订单计数
     * 统计条件：状态为已发货、发货日期 > 要货日期
     * @param dto 入参
     * @return 计数
     */
    Double saleOrderDeliveredDelayCount(SaleOrderQueryDTO dto);

    /**
     * 1.5延期未交付订单数 - 一段时间未交付且超出了预计时间的销售订单数
     * 统计方法：销售订单计数
     * 统计条件：状态为(未/部分)发货、当前日期 > 要货日期
     * @param dto 入参
     * @return 计数
     */
    Double saleOrderNoDeliveredDelayCount(SaleOrderQueryDTO dto);

    /**
     * 2.1销售产品总数 - 一段时间内销售的产品总数
     * 统计方法：销售的物料数求和
     * @param dto 入参
     * @return 物料求和
     */
    Double saleMaterialCount(SaleOrderQueryDTO dto);

    /**
     * 2.1.2 应交付产品总数- 一段时间内交付的产品总数
     * 统计方法：销售的物料数求和
     * 统计条件：要货时间 <= 时间区间
     * @param dto 入参
     * @return 物料求和
     */
    Double saleMaterialShouldDeliveredCount(SaleOrderQueryDTO dto);

    /**
     * 2.2已交付产品总数 - 一段时间内交付的产品总数
     * 统计方法：发货的物料数求和
     * 统计条件：状态为(已/部分)发货
     * @param dto 入参
     * @return 物料求和
     */
    Double saleMaterialDeliveredCount(SaleOrderQueryDTO dto);

    /**
     * 2.3及时交付产品总数 - 一段时间内及时交付的产品总数
     * 统计方法：发货的物料数求和
     * 统计条件：状态为(已/部分)发货、发货时间 <= 要货时间
     * @param dto 入参
     * @return 物料求和
     */
    Double saleMaterialDeliveredTimelyCount(SaleOrderQueryDTO dto);

    /**
     * 2.4待交付产品总数 - 交货时间在指定时间内的产品中，未交付部分
     * 统计方法：未发货的物料数求和
     * 统计条件：状态为(未/部分)发货
     * @param dto 入参
     * @return 物料求和
     */
    Double saleMaterialNoDeliveredCount(SaleOrderQueryDTO dto);

    /**
     * 2.5超期未交付产品总数 - 交货时间在指定时间内的产品中，延期未交付部分
     * 统计方法：未发货的物料数求和
     * 统计条件：状态为(未/部分)发货、当前日期 > 要货日期
     * @param dto 入参
     * @return 物料求和
     */
    Double saleMaterialNoDeliveredDelayCount(SaleOrderQueryDTO dto);


}

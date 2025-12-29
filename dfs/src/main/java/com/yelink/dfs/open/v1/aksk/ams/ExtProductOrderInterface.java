package com.yelink.dfs.open.v1.aksk.ams;

import com.yelink.dfs.entity.task.dto.ProductOrderTaskDTO;
import com.yelink.dfscommon.dto.ams.open.order.ProductOrderDetailDTO;
import com.yelink.dfscommon.dto.ams.open.order.ProductOrderSelectOpenDTO;
import com.yelink.dfscommon.entity.ams.ProductOrderEntity;
import com.yelink.dfscommon.entity.ams.ProductOrderReportRemarkEntity;
import com.yelink.dfscommon.pojo.PageResult;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;


/**
 * @author zhuangwq
 * @description: 调用ams对外 生产订单接口
 * @time 2023/3/3 10:35
 */
public interface ExtProductOrderInterface {

    /**
     * 通过Id查询生产订单信息
     */
    ProductOrderEntity selectProductOrderById(Integer orderId);

    /**
     * 通过单号查询生产订单信息
     *
     * @param
     * @return
     */
    ProductOrderEntity selectProductOrderByNumber(@RequestBody ProductOrderDetailDTO dto);

    /**
     * 通过查询条件查询生产订单列表
     *
     * @param productOrderSelectDTO
     * @return
     */
    PageResult<ProductOrderEntity> getPage(@RequestBody ProductOrderSelectOpenDTO productOrderSelectDTO);

    /**
     * 根据生产订单编号获取生产订单报工备注
     *
     * @param dto
     * @return
     */
    List<ProductOrderReportRemarkEntity> getReportRemarkListByProductOrderNumber(@RequestBody ProductOrderDetailDTO dto);

    /**
     * 根据多个生产订单编号获取生产订单信息
     *
     * @param productOrderNumbers
     * @return
     */
    List<ProductOrderEntity> getListByProductOrderNumbers(@RequestBody List<String> productOrderNumbers);

    /**
     * 发送生产订单任务
     */
    void pushToTask(ProductOrderTaskDTO taskDTO);

}

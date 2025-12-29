package com.yelink.dfs.service.common.config;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfscommon.constant.dfs.pushdown.PushDownItemWriteBackEnum;
import com.yelink.dfscommon.dto.pushdown.item.AbstractPushDownItemAddDTO;
import com.yelink.dfscommon.dto.pushdown.item.AbstractPushDownItemEditDTO;
import com.yelink.dfscommon.dto.pushdown.item.PushDownItemSelectDTO;
import com.yelink.dfscommon.entity.dfs.OrderPushDownItemEntity;
import com.yelink.dfscommon.vo.pushdown.AbstractOrderPushDownItemVO;

/**
 * @author makejava
 */
public interface OrderPushDownItemService extends IService<OrderPushDownItemEntity> {

    /**
     * 获取 内置下推项
     * @param itemEnum 枚举
     * @return 内置下推项
     */
    OrderPushDownItemEntity getInnerItem(PushDownItemWriteBackEnum itemEnum);

    /**
     * 获取 下推项
     * @param selectDTO 入参
     * @return 下推项列表
     */
    Page<AbstractOrderPushDownItemVO> getPage(PushDownItemSelectDTO selectDTO);


    /**
     * 获取 下推项明细
     * @param id id
     * @return 下推项
     */
    AbstractOrderPushDownItemVO getDetail(Integer id);

    /**
     * 新增
     * @param addDTO 入参
     */
    void add(AbstractPushDownItemAddDTO addDTO);

    /**
     * 编辑
     * @param editDTO 入参
     */
    void edit(AbstractPushDownItemEditDTO editDTO);

    /**
     * 删除
     * @param id id
     */
    void delete(Integer id);
}


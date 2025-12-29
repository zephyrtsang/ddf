package com.yelink.dfs.open.v2.bom.service;

import com.yelink.dfs.entity.product.BomEntity;
import com.yelink.dfs.open.v2.bom.vo.BomDetailVO;

import java.util.List;

/**
 * BOM开放服务
 * @author xuxinyu
 * @date 2025/10/13
 */
public interface BomOpenService {

    /**
     * 获取BOM详情VO列表
     * 根据queryAddition参数查询相应的附加信息
     *
     * @param queryAddition 附加查询参数列表
     * @param bomEntities BOM实体列表
     * @return BOM详情VO列表
     */
    List<BomDetailVO> getBomDetailVOS(List<String> queryAddition, List<BomEntity> bomEntities);

    /**
     * 转换单个BOM实体为详情VO
     *
     * @param bomEntity BOM实体
     * @return BOM详情VO
     */
    BomDetailVO getDetailVO(BomEntity bomEntity);
}
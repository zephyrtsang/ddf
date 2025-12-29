package com.yelink.dfs.service.node;


import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.node.NodeSequenceEntity;

import java.util.List;

/**
 * Service
 *
 * @author xiong
 * @Date 2022-04-22 10:34
 */
public interface NodeSequenceService extends IService<NodeSequenceEntity> {
    /**
     * 新增绑定的节点配置顺序信息
     *
     * @param configureCode
     * @param nodeSequenceList
     */
    void insert(String configureCode, List<NodeSequenceEntity> nodeSequenceList, String username);

    /**
     * 通过节点配置代号删除绑定关系
     *
     * @param configureCode
     */
    void deleteByNodeConfigureCode(String configureCode);

    /**
     * 通过配置定义查询配置顺序节点信息
     *
     * @param configureCode
     * @return
     */
    List<NodeSequenceEntity> selectByNodeConfigureCode(String configureCode);

    /**
     *条件查询节点列表
     * @param nodeConfigureCode 节点代号
     * @param isSelect 是否选中
     * @return
     */
    List<NodeSequenceEntity> listBy(String nodeConfigureCode, boolean isSelect);
}

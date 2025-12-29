package com.yelink.dfs.service.common.config;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfscommon.dto.common.config.FullPathCodeDTO;
import com.yelink.dfscommon.dto.common.config.PushDownFullPathCodeDTO;
import com.yelink.dfscommon.dto.pushdown.item.PushDownNodeLocationUpdateDTO;
import com.yelink.dfscommon.dto.pushdown.item.PushDownTreeInsertDTO;
import com.yelink.dfscommon.dto.pushdown.item.PushDownTreeUpdateDTO;
import com.yelink.dfscommon.entity.dfs.ActualPushDownConfigDTO;
import com.yelink.dfscommon.entity.dfs.OrderPushDownConfigEntity;
import com.yelink.dfscommon.entity.dfs.OrderPushDownConfigValueEntity;
import com.yelink.dfscommon.vo.pushdown.NodePushDownItemsVO;
import com.yelink.dfscommon.vo.pushdown.OrderPushDownRuleItemVO;
import com.yelink.dfscommon.vo.pushdown.PushDownFlowChartVO;

import java.util.List;
import java.util.Map;

/**
 * @author makejava
 * @since 2022-09-21 10:48:28
 */
public interface OrderPushDownConfigService extends IService<OrderPushDownConfigEntity> {

    List<OrderPushDownConfigEntity> getTreeByFullPathCode(PushDownFullPathCodeDTO dto);

    OrderPushDownConfigEntity updateEntityById(OrderPushDownConfigEntity configEntity);

    void verifyData(List<OrderPushDownConfigValueEntity> valueList);

    void verifyCode(OrderPushDownConfigEntity configEntity);

    OrderPushDownConfigEntity saveEntity(OrderPushDownConfigEntity configEntity);

    void deleteById(Integer id);

    /**
     * 查询某节点及节点下所有子节点的配置值，并包装成map返回，value是json格式数据
     *
     * @return
     */
    Map<String, String> getValueMap(List<OrderPushDownConfigValueEntity> valueList);

    /**
     * 查询某节点及节点下所有子节点的配置值，并包装成实体类返回
     *
     * @return
     */
    <T> T getValueDto(List<OrderPushDownConfigValueEntity> valueList, Class<T> clazz);

    /**
     * 查询某节点及节点下所有子节点的配置值，并包装成实体类列表返回
     * 响应结果实体需要继承BusinessConfigDTO
     *
     * @param dto
     * @param clazz
     * @return
     */
    <T extends FullPathCodeDTO> List<T> getValueDtoList(FullPathCodeDTO dto, Class<T> clazz);

    /**
     * 添加单据下推配置树
     *
     * @param
     * @return
     */
    void addTreeNode(PushDownTreeInsertDTO insertDTO);

    /**
     * 编辑单据下推配置树
     *
     * @param
     * @return
     */
    void updateTreeNode(PushDownTreeUpdateDTO updateDTO);

    /**
     * 删除单据下推配置树
     *
     * @param
     * @return
     */
    void deleteTreeNode(Integer id);

    /**
     * 查询下推配置值，并包装成实体类返回
     */
    ActualPushDownConfigDTO getActualPushDownConfigDTO(OrderPushDownRuleItemVO itemVO);

    /**
     * 获取下推规则配置
     */
    OrderPushDownRuleItemVO getPushDownInfo(Integer itemId);

    /**
     * 获取下推规则配置项
     */
    ActualPushDownConfigDTO getPushDownConfig(Integer itemId);

    /**
     * 根据下推配置判断该物料是否需要被过滤
     *
     * @param pushDownConfig
     * @param materialEntity
     * @return
     */
    boolean isNeedFilter(ActualPushDownConfigDTO pushDownConfig, MaterialEntity materialEntity);

    /**
     * 获取下推配置流程图
     *
     * @return 流程图数据
     */
    PushDownFlowChartVO getFlowChart();

    /**
     * 更新节点位置
     *
     * @param updateDTO 节点位置更新DTO
     */
    void updateNodeLocations(PushDownNodeLocationUpdateDTO updateDTO);

    /**
     * 根据节点ID获取下游节点的下推配置项
     *
     * @param orderCategory 节点编码（orderCategory）
     * @return 下游节点的下推配置项列表
     */
    List<NodePushDownItemsVO> getNodePushDownItems(String orderCategory);

    /**
     * 切换单据大类的下推规则状态
     * 关闭时：将该单据类型的所有相关下推规则关闭，isShow设为true
     * 开启时：只将isShow设为false，下推规则不变
     *
     * @param orderCategory 单据类型编码
     * @param enable        是否启用（true-开启，false-关闭）
     */
    void togglePushDownRules(String orderCategory, Boolean enable);

    /**
     * 根据上游单据类型和下游单据类型查询下推规则列表
     *
     * @param upstreamOrderCategory   上游单据类型编码
     * @param downstreamOrderCategory 下游单据类型编码
     * @return 下推规则配置项
     */
    NodePushDownItemsVO getPushDownRulesByOrderTypes(String upstreamOrderCategory, String downstreamOrderCategory);
}


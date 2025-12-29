package com.yelink.dfs.service.order;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.RuleSeqEntity;
import com.yelink.dfscommon.constant.dfs.rule.NumberRulesConfigEntity;
import com.yelink.dfscommon.dto.dfs.RuleDetailDTO;

import java.util.Map;


/**
 * Service
 *
 * @author yijx
 * @Date 2021-09-26 15:28
 */
public interface RuleSeqService extends IService<RuleSeqEntity> {
    /**
     * 获取序列并+1
     *
     * @param type
     * @param ruleDetailDTO   某个编码规则的组成信息
     * @param workOrderNumber
     * @param id              编码规则id
     * @return
     */
    Integer getSeqAddOne(String type, RuleDetailDTO ruleDetailDTO, String workOrderNumber, String relationType, Integer id);

    /**
     * 获取序列不加1
     *
     * @param ruleDetailDTO   某个编码规则的组成信息
     * @param workOrderNumber
     * @return
     */
    Integer getSeq(NumberRulesConfigEntity numberRulesConfigEntity, RuleDetailDTO ruleDetailDTO, String workOrderNumber);

    void updateSeqEntity(Map<String, String> relatedMap, Integer numberRulesId);

    /**
     * 加1更新对象
     */
    void updateSeqEntity(Map<String, String> relatedMap, Integer numberRulesId, Boolean isCheckTimesNeedAddOne);

    /**
     * 加1更新对象
     */
    void updateSeqEntity(Map<String, String> relatedMap, NumberRulesConfigEntity numberRule, Boolean isCheckTimesNeedAddOne);

    /**
     * 开启新事务
     */
    void updateSeqEntityWithNewTra(Map<String, String> relatedMap, Integer numberRulesId, Boolean isCheckTimesNeedAddOne);

    /**
     * 根据校验次数获取序列号
     * @param
     * @return
     */
    String getSeqByCheckTime(RuleDetailDTO ruleDetailDTO, String ruleType, String relationType);

    /**
     * 根据uuid设置自增序列(已废弃,请使用refreshSeq方法)
     * @deprecated
     */
    @Deprecated
    void ruleSeqSetSeq(String uuid, Integer value);

    /**
     * 根据UUID刷新序号
     * @param relatedMap 关联map
     * @param numberRulesId 规则ID
     * @param seqMap key: 自增序号的UUID  value: 需要还原的序号
     */
    void refreshSeq(Map<String, String> relatedMap, Integer numberRulesId, Map<String, Integer> seqMap);

    /**
     * 批量跳跃序列号
     * @param relatedMap 关联map
     * @param numberRulesId 规则ID
     * @param jumpSize 跳跃大小
     */
    void jumpSeqEntity(Map<String, String> relatedMap, Integer numberRulesId, int jumpSize);
}

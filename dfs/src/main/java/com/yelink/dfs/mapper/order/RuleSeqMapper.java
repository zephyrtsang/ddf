package com.yelink.dfs.mapper.order;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.order.RuleSeqEntity;
import org.springframework.stereotype.Repository;

/**
 * RuleSeqMapper
 *
 * @author yijx
 * @Date 2021-09-26 15:28
 */
@Repository
public interface RuleSeqMapper extends BaseMapper<RuleSeqEntity> {

    /**
     * 加行锁，seq加1操作
     *
     * @param typeCode
     * @param relationNumber
     * @param relationType
     */
    void seqAddOne(String typeCode, Integer seq, String relationNumber, String relationType, String uuid);

    /**
     * 插入或更新序列记录，使用数据库唯一约束避免并发插入重复数据
     *
     * @param entity 序列实体
     */
    void insertOrUpdate2(RuleSeqEntity entity);

}

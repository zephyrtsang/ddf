package com.yelink.dfs.mapper.notice;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.notice.NoticeRecordEntity;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * NoticeRecordMapper
 *
 * @author zengzhengfu
 * @Date 2020-12-10 21:05
 */
@Repository
public interface NoticeRecordMapper extends BaseMapper<NoticeRecordEntity> {


    /**
     * 批量插入记录
     *
     * @param noticeRecordEntity
     * @param clientIds
     */
    void insertBatchRecord(@Param("entity") NoticeRecordEntity noticeRecordEntity, @Param("clientIds") List<String> clientIds);

}

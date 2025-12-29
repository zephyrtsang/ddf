package com.yelink.dfs.service.common;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfscommon.dto.dfs.DeleteRecordDetailDto;
import com.yelink.dfs.entity.common.DeleteRecordEntity;
import com.yelink.dfs.entity.common.DeleteSelectDto;

import java.util.List;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-05-22 11:46
 */
public interface DeleteRecordService extends IService<DeleteRecordEntity> {

    /**
     * 分组查询删除的单据记录信息
     *
     * @param selectDto 查询条件
     * @return
     */
    Page<DeleteRecordEntity> getList(DeleteSelectDto selectDto);

    /**
     * 获取回退单据的删除记录
     *
     * @param detailDto 查询条件
     * @return
     */
    List<DeleteRecordEntity> getDetail(DeleteRecordDetailDto detailDto);

    /**
     * 单据回退
     *
     * @param detailDto 单据
     * @return
     */
    void returnOrder(DeleteRecordDetailDto detailDto);

}

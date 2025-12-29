package com.yelink.dfs.mapper.model;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.open.v2.model.dto.FacilitiesQuerySqlDTO;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * FacilitiesMapper
 *
 * @author zengzhengfu
 * @Date 2020-12-03 11:05
 */
@Repository
public interface FacilitiesMapper extends BaseMapper<FacilitiesEntity> {

    /**
     * 通过产线看板eui查询产线默认设施
     *
     * @param eui
     * @param facType
     * @return
     */
    FacilitiesEntity getByBoardEui(String eui, Integer facType);

    /**
     * 通过产线查选所有工位id
     *
     * @param lineId
     * @return
     */
    List<Integer> getFidsByLineId(Integer lineId);

    /**
     * 通过车间查选所有工位id
     *
     * @param gid
     * @return
     */
    List<Integer> getFidsByGid(Integer gid);


    /**
     * 过滤掉某种类型的其它工位id
     *
     * @param lineId
     * @param iScheck
     * @return
     */
    List<Integer> filterByLineId(Integer lineId, Integer iScheck);

    Page<FacilitiesEntity> getPageV2(FacilitiesQuerySqlDTO sqlDTO, Page<Object> page);
}

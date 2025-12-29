package com.yelink.dfs.mapper.maintain;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.maintain.MaintainRecordEntity;
import com.yelink.dfs.entity.maintain.dto.MaintainGridProportionDTO;
import com.yelink.dfs.entity.maintain.dto.MaintainRecordQueryDTO;
import com.yelink.dfs.entity.maintain.dto.MaintainStatementDTO;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * MaintainRecordMapper
 *
 * @author zhuangweiqin
 * @Date 2021-10-19 10:35
 */
public interface MaintainRecordMapper extends BaseMapper<MaintainRecordEntity> {
    /**
     * 获取当天工位不良数据
     *
     * @param lineId
     * @param startTime
     * @param endTime
     * @return
     */
    List<Map<String, Object>> getPoorStationData(Integer lineId, Date startTime, Date endTime);

    /**
     * 获取维修数量
     *
     * @param workOrder
     * @param fid
     * @param createTime
     * @return
     */
    Integer getMaintainByDate(String workOrder, Integer fid, Date createTime);

    /**
     * 获取统计列表
     * @param workOrderNumber
     * @param materialCode
     * @param factoryModel
     * @param fid
     * @param start
     * @param end
     * @param page
     * @return
     */
    Page<MaintainStatementDTO> getStatementList(String workOrderNumber, String materialCode, String factoryModel, Integer fid,
                                                String start, String end, Page<MaintainStatementDTO> page);


    /**
     * 统计列表字段汇总
     *
     * @param workOrderNumber
     * @param materialCode
     * @param factoryModel
     * @param fid
     * @param start
     * @param end
     * @return
     */
    MaintainStatementDTO getSumForStatement(String workOrderNumber, String materialCode, String factoryModel, Integer fid, String start, String end);

    /**
     * 获取质检返工列表
     */
    Page<MaintainRecordEntity> getRecordLists(@Param("selectDTO") MaintainRecordQueryDTO selectDTO, Page<MaintainRecordEntity> page);

    /**
     * 通过产线查询当前产线工单的不良数据
     * @param lineId
     * @param startTime
     * @param endTime
     * @return
     */
    List<MaintainRecordEntity> getMaintainBylineAndDate(Integer lineId, Date startTime, Date endTime);

    /**
     * 获取产线组（车间）的维修项目占比
     * @param gid 产线组id
     */
    List<MaintainGridProportionDTO> getMaintainGridProportion(Integer gid);
}

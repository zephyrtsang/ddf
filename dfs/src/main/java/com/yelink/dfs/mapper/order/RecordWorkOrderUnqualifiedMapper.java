package com.yelink.dfs.mapper.order;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.order.RecordWorkOrderUnqualifiedEntity;
import com.yelink.dfs.entity.quality.dto.QualityRecordsDTO;
import com.yelink.dfs.entity.screen.vo.UnqualifiedVO;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

/**
 * RecordWorkOrderUnqualifiedMapper
 *
 * @author huangxiaocheng
 * @Date 2021-06-08 16:20
 */
@Repository
public interface RecordWorkOrderUnqualifiedMapper extends BaseMapper<RecordWorkOrderUnqualifiedEntity> {

    /**
     * 拿到检查数
     *
     * @param workOrderNumber
     * @return
     */
    Integer getCount(String workOrderNumber);

    /**
     * 查询不分页的质量管理列表
     *
     * @param workOrderNumber
     * @param materialCode
     * @param lineId
     * @param startTime
     * @param endTime
     * @return
     */
    List<QualityRecordsDTO> getList(String workOrderNumber, String materialCode, Integer lineId, String startTime, String endTime);

    /**
     * 查询分页的质量管理列表
     *
     * @param page
     * @param workOrderNumber
     * @param materialCode
     * @param lineId
     * @param startTime
     * @param endTime
     * @return
     */
    Page<QualityRecordsDTO> getPage(Page page, String workOrderNumber, String materialCode, Integer lineId, String startTime, String endTime);

    /**
     * 获取不合格数
     *
     * @param workOrderNumber
     * @param fid
     * @return
     */
    Integer getUnqualified(String workOrderNumber, Integer fid);

    /**
     * 获取不合格数
     *
     * @param workOrderNumber
     * @param fid
     * @param recordDate
     * @return
     */
    Integer getUnqualifiedByDate(String workOrderNumber, Integer fid, Date recordDate);

    List<UnqualifiedVO> getUnqualifiedByLineId(List<Integer> lineIds, Date date, Integer topNum);

    Page<RecordWorkOrderUnqualifiedEntity> getPageV2(String sql, Page<Object> page);

    List<RecordWorkOrderUnqualifiedEntity> getLatestList();
}

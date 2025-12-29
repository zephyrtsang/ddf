package com.yelink.dfs.service.defect;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.defect.DefectRecordEntity;
import com.yelink.dfs.entity.defect.dto.DefectAppointNoticeDTO;
import com.yelink.dfs.entity.defect.dto.DefectStatementDTO;
import com.yelink.dfs.entity.defect.dto.FacDTO;
import com.yelink.dfscommon.dto.dfs.DefectRecordDTO;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-10-19 10:34
 */
public interface DefectRecordService extends IService<DefectRecordEntity> {

    Page<DefectRecordEntity> getList(String workOrder, Integer fid, String defectType, String start, String end, Integer current, Integer size);


    ArrayList<FacDTO> getFacilities();

    void saveRecord(DefectRecordDTO dto, String username);

    void defectAppointNotice(DefectAppointNoticeDTO params);


    List<String> getWorkOrders();

    Page<DefectStatementDTO> getStatement(String workOrder, String materialCode, Integer lineId, String start, String end, Integer current, Integer size) throws IOException;

}

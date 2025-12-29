package com.yelink.dfs.service.order;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.code.dto.MaintainSubmitDTO;
import com.yelink.dfs.entity.defect.dto.DefectRecordPadDTO;
import com.yelink.dfs.entity.defect.dto.DefectRecordQueryDTO;
import com.yelink.dfs.entity.defect.dto.FacDTO;
import com.yelink.dfs.entity.order.RecordWorkOrderUnqualifiedEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderUnqualifiedSumEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.vo.DefectCountVO;
import com.yelink.dfs.open.v2.defect.dto.RecordWorkOrderUnqualifiedQueryDTO;
import com.yelink.dfs.open.v2.defect.vo.RecordWorkOrderUnqualifiedVO;
import com.yelink.dfscommon.dto.common.config.FullPathCodeDTO;
import com.yelink.dfscommon.dto.dfs.DefectRecordDTO;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;


/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2021-06-08 16:20
 */
public interface RecordWorkOrderUnqualifiedService extends IService<RecordWorkOrderUnqualifiedEntity> {

    /**
     * 质检分析列表（可模糊查询）
     *
     * @param queryDTO
     * @return
     */
    Page<RecordWorkOrderUnqualifiedEntity> getList(DefectRecordQueryDTO queryDTO);

    /**
     * 质量管理-质量报表-工位质检明细表
     *
     * @param queryDTO
     * @return
     */
    Page<RecordWorkOrderUnqualifiedEntity> statementRecordList(DefectRecordQueryDTO queryDTO);

    void setNameByList(List<RecordWorkOrderUnqualifiedEntity> list);

    /**
     * 设置维修信息
     * @param list
     */
    void setMaintainByList(List<RecordWorkOrderUnqualifiedEntity> list);

    RecordWorkOrderUnqualifiedEntity getDetail(Integer id);

    ArrayList<FacDTO> getFacilities();

    void saveRecord(DefectRecordDTO dto, String username);

    /**
     * 删除质检记录（不会自动冲正不良数）
     *
     */
    void deleteRecord(Integer recordId);

    boolean checkIsOk(DefectRecordDTO dto, FullPathCodeDTO configDto);

    /**
     * 工单不良信息推送
     * @param workOrderEntity
     */
    void defectNotice(WorkOrderEntity workOrderEntity);

    DefectRecordPadDTO getPadDTOByBarCode(String barCode,Integer fid);

    List<String> getWorkOrders();

    void exportRecordList(DefectRecordQueryDTO queryDTO, HttpServletResponse response);

    void updateRecord(MaintainSubmitDTO maintainSubmitDTO);

    /**
     * 获取不合格数
     *
     * @param workOrderNumbers
     * @param fid
     * @return
     */
    List<RecordWorkOrderUnqualifiedEntity> getUnqualifiedByFidAndWorkOrders(List<String> workOrderNumbers, Integer fid);

    /**
     * 导出检测记录默认模板
     *
     * @param response
     */
    void exportRecordTemplate(HttpServletResponse response);

    /**
     * 用户上传质检记录模板
     *
     * @param file
     * @param username
     */
    void uploadRecordTemplate(MultipartFile file, String username);


    /**
     * 工单不良记录汇总
     * @param workOrderNumber 工单号
     * @return 汇总列表
     */
    List<DefectCountVO> getWorkOrderDefectCount(String workOrderNumber);

    /**
     * 获取工单 与 上报记录合计的 Map
     * @param workOrderNumbers 工单集合
     * @param startTime  开始时间
     * @param endTime 结束时间
     * @return 工单 ： 不良记录集合 Map
     */
    Map<String, List<RecordWorkOrderUnqualifiedEntity>> workOrderUnqualifiedRecordsMap(Collection<String> workOrderNumbers, Date startTime, Date endTime);


    Page<RecordWorkOrderUnqualifiedVO> pageV2(RecordWorkOrderUnqualifiedQueryDTO dto);


    void setAdditionInfo(List<RecordWorkOrderUnqualifiedEntity> records, List<String> queryAddition);

    List<RecordWorkOrderUnqualifiedEntity> getSimpleList(List<String> serialNumbers);

    void add(List<RecordWorkOrderUnqualifiedSumEntity> sumEntities);

    void deleteRecord(String serialNumber);
}

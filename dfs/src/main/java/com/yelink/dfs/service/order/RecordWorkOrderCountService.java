package com.yelink.dfs.service.order;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.RecordWorkOrderCountEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderUnqualifiedEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.dto.AbnormalTypeDTO;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Map;


/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2021-06-08 16:20
 */
public interface RecordWorkOrderCountService extends IService<RecordWorkOrderCountEntity> {

    /**
     * 根据工单号和工位号查找检查情况记录
     *
     * @param workOrderNumber
     * @param fid
     * @param recordDate
     * @return
     */
    RecordWorkOrderCountEntity getByWorkOrderNumber(String workOrderNumber, Integer fid, Date recordDate);

    /**
     * 提交一次工单检查
     *
     * @param recordWorkOrderUnqualifiedEntity
     * @return
     * @Author huang
     */
    void submitInspection(RecordWorkOrderUnqualifiedEntity recordWorkOrderUnqualifiedEntity);

    void refreshWorkOrder(WorkOrderEntity workOrderEntity, Integer unqualifiedNum);

//    void dealWithFacTables(Integer fid, String workOrderNumber);

//    void dealWithLineTables(RecordWorkOrderCountEntity countEntity);

    /**
     * 检测工位的直通率图表
     *
     * @param fid
     * @param start
     * @param end
     * @param workOrders
     * @return
     * @author yejiarun
     */
    JSONObject getPassLine(Integer fid, String start, String end, String workOrders);

    /**
     * 获取物料编号
     *
     * @param fid
     * @param start
     * @param end
     * @return
     */
    Map<String, String> getMaterialCodes(Integer fid, String start, String end);

    /**
     * 质量管理列表
     *
     * @param workOrderNumber
     * @param materialCode
     * @param lineId
     * @param startTime
     * @param endTime
     * @param current
     * @param size
     * @return
     */
    Page<RecordWorkOrderCountEntity> getQualityAnalysis(String workOrderNumber, String materialCode, String factoryModel,
                                                        Integer lineId, String startTime, String endTime, Integer current, Integer size);

    /**
     * 修改返修相关数据（返修良品数、最终良率、最终不良率）
     *
     * @param entity
     * @return
     */
    RecordWorkOrderCountEntity editRepairRecords(RecordWorkOrderCountEntity entity);

    /**
     * 质量记录详情
     *
     * @param id
     * @return
     */
    List<AbnormalTypeDTO> getDetail(Integer id);

    /**
     * 品质报表导出
     *
     * @param workOrderNumber
     * @param materialCode
     * @param lineId
     * @param startTime
     * @param endTime
     * @param response
     */
    void export(String workOrderNumber, String materialCode, String factoryModel, Integer lineId, String startTime, String endTime, HttpServletResponse response) throws IOException;

    List<WorkOrderEntity> getLineNotNullWorkOrderList();

    void updateWorkOrderCheckedQuantity(String workOrder, Integer fid, Date date, Integer checkedQuantity, String username);

    RecordWorkOrderCountEntity getCountDetail(Integer id);

    /**
     * 获取工位维修下工单检查情况详情
     *
     * @param workOrderNumber
     * @param fid
     * @param recordDate
     * @param b
     * @return
     */
    RecordWorkOrderCountEntity getMaintainByWorkOrderNumber(String workOrderNumber, Integer fid, Date recordDate, boolean b);

    /**
     * 下载内置模板
     *
     * @param response
     */
    void exportStatementTemplate(HttpServletResponse response) throws IOException;

    /**
     * 用户上传模板
     *
     * @param file
     * @param username
     */
    void uploadStatementTemplate(MultipartFile file, String username);
}

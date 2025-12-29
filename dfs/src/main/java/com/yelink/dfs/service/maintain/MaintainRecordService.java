package com.yelink.dfs.service.maintain;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.defect.dto.FacDTO;
import com.yelink.dfs.entity.maintain.MaintainRecordEntity;
import com.yelink.dfs.entity.maintain.dto.MaintainGridProportionDTO;
import com.yelink.dfs.entity.maintain.dto.MaintainRecordDTO;
import com.yelink.dfs.entity.maintain.dto.MaintainRecordQueryDTO;
import com.yelink.dfs.entity.maintain.dto.MaintainStatementDTO;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-10-19 10:35
 */
public interface MaintainRecordService extends IService<MaintainRecordEntity> {

    Page<MaintainRecordEntity> getList(MaintainRecordQueryDTO dto);

    MaintainRecordEntity getDetail(Integer recordId);

    ArrayList<FacDTO> getFacilities();

    List<FacDTO> getFaultFacilities();

    void saveRecord(MaintainRecordDTO dto, String username);

    List<String> getWorkOrders();

    Page<MaintainStatementDTO> getStatement(String workOrder, String materialCode,String factoryModel, Integer fid, String start, String end, Integer current, Integer size);

    void exportStatementList(String workOrder, String materialCode,String factoryModel ,Integer fid, String start, String end, HttpServletResponse response) throws IOException;

    /**
     * 获取产线下的维修记录
     *
     * @param lineId
     * @return
     */
    List<MaintainRecordEntity> getTodayMaintainByLine(Integer lineId);

    /**
     * 设置名称
     *
     * @param list
     */
    void setNameByList(List<MaintainRecordEntity> list);

    /**
     * 下载返工报表模板
     */
    void exportStatementTemplate(Boolean isDefault, HttpServletResponse response);
    /**
     * 上传自定义返工报表模板
     */
    void uploadStatementTemplate(MultipartFile file);
    /**
     * 上传自定义返工记录模板
     */
    void uploadRecordTemplate(String username, MultipartFile file) throws IOException;

    /**
     * 获取产线组（车间）的维修项目占比
     * @param gid 产线组id
     */
    List<MaintainGridProportionDTO> getMaintainGridProportion(Integer gid);

    /**
     * 流水码获取维修信息
     *
     * @param productFlowCode
     * @return
     */
    List<MaintainRecordEntity> getListByBarCode(String productFlowCode);

    /**
     * 获取故障工位次数
     *  @param flowCodes
     * @param facId
     * @return
     */
    Long getFaultFacCount(List<String> flowCodes, Integer facId);
}

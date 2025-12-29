package com.yelink.dfs.service.product;

import com.asyncexcel.core.model.ExcelTask;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.common.CommonType;
import com.yelink.dfs.entity.product.ProcedureInspectRecordEntity;
import com.yelink.dfs.entity.product.dto.ProcedureInspectRecordExportDTO;
import com.yelink.dfs.entity.product.dto.ProcedureInspectRecordExportReq;
import com.yelink.dfs.entity.product.dto.ProcedureInspectRecordSelectDTO;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-03-24 10:40
 */
public interface ProcedureInspectRecordService extends IService<ProcedureInspectRecordEntity> {

    /**
     * 查询工序检验项记录列表
     *
     * @param
     * @return
     */
    Page<ProcedureInspectRecordEntity> getList(ProcedureInspectRecordSelectDTO selectDTO);

    /**
     * 查询工序检验项的工序列表
     *
     * @param
     * @return
     */
    List<CommonType> getProcedureList();

    /**
     * 查询工序检验项的工序检验项列表
     *
     * @param
     * @return
     */
    List<CommonType> getProcedureInspectList();

    List<ProcedureInspectRecordExportDTO> convertToExportDTO(List<ProcedureInspectRecordEntity> records);

    void uploadListExportTemplate(MultipartFile file, String username) throws IOException;

    Long exportTask(ProcedureInspectRecordExportReq selectDTO, String username);

    IPage<ExcelTask> taskPage(Integer current, Integer size);

    ExcelTask taskById(Long taskId);

    void showName(List<ProcedureInspectRecordEntity> records, List<String> queryAddition);
}

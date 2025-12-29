package com.yelink.dfs.service.product;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.entity.product.ProcedureDefInspectionConfigEntity;
import com.yelink.dfs.entity.product.ProcedureEntity;
import com.yelink.dfs.entity.product.dto.ProcedureSelectDTO;
import com.yelink.dfs.entity.supplier.SupplierEntity;
import com.yelink.dfs.open.v2.procedure.dto.ProcedureBatchAddDTO;
import com.yelink.dfs.open.v2.procedure.dto.ProcedureBatchDeleteDTO;
import com.yelink.dfs.open.v2.procedure.dto.ProcedureBatchUpdateDTO;
import com.yelink.dfs.open.v2.procedure.dto.ProcedureDetailQueryDTO;
import com.yelink.dfs.open.v2.procedure.dto.ProcedureQueryDTO;
import com.yelink.dfs.open.v2.procedure.vo.ProcedureVO;
import com.yelink.dfscommon.dto.ApproveBatchDTO;
import com.yelink.dfscommon.entity.common.BatchChangeStateDTO;
import com.yelink.dfscommon.entity.dfs.WorkCenterEntity;

import java.io.InputStream;
import java.util.List;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-03-08 09:31
 */
public interface ProcedureService extends IService<ProcedureEntity> {
    /**
     * 获取工序列表
     *
     * @param selectDTO
     * @return
     */
    Page<ProcedureEntity> list(ProcedureSelectDTO selectDTO);

    /**
     * 保存工序及关联的附件
     *
     * @param
     * @return
     */
    ProcedureEntity saveEntity(ProcedureEntity procedure);

    /**
     * 新增生效工序
     *
     * @param entity
     */
    void saveReleasedEntity(ProcedureEntity entity);

    ProcedureEntity getLastProcedureByCraft(Integer craftId);

    /**
     * 获取工序及关联的附件信息
     *
     * @param
     * @return
     */
    ProcedureEntity getEntityById(Integer id);

    /**
     * 获取工序定义的检验项
     *
     * @param
     * @return
     */
    void getInspectionConfigList(ProcedureEntity procedureEntity);

    /**
     * 删除工序，同时删除关联的附件信息，及fastdfs中的附件
     *
     * @param
     * @return
     */
    void removeEntityById(Integer id);

    /**
     * 更新工序及关联的附件信息
     *
     * @param
     * @return
     */
    boolean updateEntityById(ProcedureEntity procedure);

    /**
     * 查询工序下绑定的工位类型列表
     *
     * @param procedureId
     * @return
     */
    List<ModelEntity> getFacModelList(Integer procedureId);

    /**
     * 审批
     */
    void examineOrApprove(Integer approvalStatus, String approvalSuggestion, Integer id, String username);

    void approveBatch(ApproveBatchDTO dto);

    /**
     * 查询工艺-工序关联的制造单元类型
     *
     * @param procedureId
     * @return
     */
    List<ModelEntity> getManufacturingUnitList(Integer procedureId);

    /**
     * 获取类型是委外供应商的供应商
     *
     * @return
     */
    List<SupplierEntity> getSupplierName();

    /**
     * 导入excel数据
     *
     * @param filename
     * @param inputStream
     * @param username
     */
    void importExcel(String filename, InputStream inputStream, String username);

    /**
     * 获取工序
     *
     * @param procedureCode
     * @return
     */
    ProcedureEntity getProcedureByCode(String procedureCode);

    /**
     * 通过工序名称获取工序信息
     *
     * @param procedureName
     * @return
     */
    ProcedureEntity getProcedureByName(String procedureName);

    /**
     * 获取可选工作中心列表
     *
     * @param id
     * @return
     */
    List<WorkCenterEntity> listWorkCenter(Integer id);

    /**
     * 删除工序定义前的判断
     *
     * @param procedureCode 工序定义编码
     * @return
     */
    Boolean removeBeforeJudge(String procedureCode);

    void batchUpdateState(BatchChangeStateDTO batchApprovalDTO);

    /**
     * 查询工序列表
     * @param dto
     * @return
     */
    Page<ProcedureEntity> getList(ProcedureQueryDTO dto);

    ProcedureVO detail(ProcedureDetailQueryDTO dto);

    void batchDelete(ProcedureBatchDeleteDTO dto);

    void batchAdd(ProcedureBatchAddDTO dto);

    void batchUpdate(ProcedureBatchUpdateDTO dto);

    void batchUpsert(ProcedureBatchUpdateDTO dto);

    /**
     * 获取工序定义的检验项配置列表
     *
     * @param procedureCode 工序编码
     * @return 检验项配置列表
     */
    List<ProcedureDefInspectionConfigEntity> getInspectionConfigListByCode(String procedureCode);
}

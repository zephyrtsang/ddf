package com.yelink.dfs.service.supplier;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.CounterpartEntity;
import com.yelink.dfs.entity.supplier.SupplierEntity;
import com.yelink.dfs.entity.supplier.dto.SupplierMaterialByMaterialDTO;
import com.yelink.dfs.entity.supplier.dto.SupplierMaterialDTO;
import com.yelink.dfs.open.v1.supplier.dto.MaterialUpdateInsertDTO;
import com.yelink.dfs.open.v1.supplier.dto.SupplierDTO;
import com.yelink.dfs.open.v1.supplier.dto.SupplierDetailDTO;
import com.yelink.dfs.open.v1.supplier.dto.SupplierInsertOrUpdateDTO;
import com.yelink.dfs.open.v1.supplier.dto.SupplierSelectDTO;
import com.yelink.dfs.open.v2.supplier.dto.SupplierBatchInsertDTO;
import com.yelink.dfs.open.v2.supplier.dto.SupplierBatchUpdateDTO;
import com.yelink.dfs.open.v2.supplier.dto.SupplierDeleteDTO;
import com.yelink.dfs.open.v2.supplier.dto.SupplierDetailQueryDTO;
import com.yelink.dfs.open.v2.supplier.dto.SupplierQueryDTO;
import com.yelink.dfs.open.v2.supplier.dto.SupplierMaterialBatchInsertDTO;
import com.yelink.dfs.open.v2.supplier.dto.SupplierMaterialBatchUpdateDTO;
import com.yelink.dfs.open.v2.supplier.dto.SupplierMaterialBatchDeleteDTO;
import com.yelink.dfs.open.v2.supplier.dto.SupplierMaterialDetailQueryDTO;
import com.yelink.dfs.open.v2.supplier.vo.SupplierBatchDeleteResultVO;
import com.yelink.dfs.open.v2.supplier.vo.SupplierBatchInsertResultVO;
import com.yelink.dfs.open.v2.supplier.vo.SupplierBatchUpdateResultVO;
import com.yelink.dfs.open.v2.supplier.vo.SupplierFieldDetailVO;
import com.yelink.dfs.open.v2.supplier.vo.SupplierSyncResultVO;
import com.yelink.dfs.open.v2.supplier.vo.SupplierVO;
import com.yelink.dfs.open.v2.supplier.vo.SupplierMaterialDetailVO;
import com.yelink.dfs.open.v2.supplier.vo.SupplierMaterialBatchOperationResultVO;
import com.yelink.dfs.open.v2.supplier.vo.SupplierMaterialSyncResultVO;
import com.yelink.dfscommon.dto.ApproveBatchDTO;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import com.yelink.dfscommon.entity.dfs.supplier.SupplierMaterialSelectDTO;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-04-07 11:11
 */
public interface SupplierService extends IService<SupplierEntity> {
    /**
     * 查询供应商列表 / 查询所有非不合格供应商
     *
     * @param name           名称
     * @param approvalStatus
     * @param code           编号
     * @param currentPage    当前页
     * @param size           当前页条数
     * @param type           类型
     * @param state          供应商状态
     * @return Page<SupplierEntity>
     */
    Page<SupplierEntity> list(String name, String approvalStatus, String contacts, String counterpart, String code, Integer currentPage, Integer size, String type, String state, String category);

    /**
     * 查询供应商详细信息，同时绑定原料
     *
     * @param code 供应商编号
     * @return
     */
    SupplierEntity getEntityByCode(String code);

    /**
     * 添加供应商及绑定的物料信息
     *
     * @param
     * @return
     */
    boolean saveEntity(SupplierEntity supplierEntity);

    /**
     * 新增生效供应商
     *
     * @param entity
     */
    void saveReleasedEntity(SupplierEntity entity);

    /**
     * 更新供应商及绑定的物料信息
     *
     * @param
     * @return
     */
    void updateEntityById(SupplierEntity supplierEntity);

    /**
     * 审批
     */
    void examineOrApprove(Integer approvalStatus, String approvalSuggestion, Integer id, String username);

    void approveBatch(ApproveBatchDTO dto);

    /**
     * 获取供应商物料清单
     *
     * @return
     */
    Page<SupplierMaterialDTO> getMaterialList(SupplierMaterialSelectDTO selectDTO);


    List<SupplierMaterialDTO> getMaterials(String materialCode);

    /**
     * 新增供应商物料
     *
     * @param entity
     */
    void refreshSupplierMaterialsBySupplier(SupplierEntity entity);

    /**
     * 获取供应商未有的物料列表
     *
     * @param supplierId
     * @return
     */
    ArrayList<SupplierMaterialDTO> getNotExistMaterials(Integer supplierId);

    /**
     * 查询供应商详细信息和供应商物料
     *
     * @param supplierId
     * @return
     */
    SupplierEntity getDetailWithMaterials(Integer supplierId);

    /**
     * 供应商对外接口
     *
     * @param dto
     * @return
     */
    Page<SupplierEntity> supplierOpenPage(SupplierSelectDTO dto);

    /**
     * 下载供应商档案模板
     */
    void exportTemplate(HttpServletResponse response);

    /**
     * 供应商档案列表导出
     *
     * @param name
     * @param approvalStatus
     * @param contacts
     * @param counterpartName
     * @param code
     * @param currentPage
     * @param size
     * @param type
     * @param states
     * @return
     */
    void exportSupplierList(String name, String approvalStatus, String contacts, String counterpartName, String code, Integer currentPage, Integer size, String type, String states, String category, HttpServletResponse response);

    /**
     * 供应商档案信息导入
     *
     * @return
     */
    void uploadCustomerList(MultipartFile multipartFile, String username);

    /**
     * 更新供应商类型
     *
     * @return
     */
    void updateSupplier(DictEntity dictEntity, String username);

    /**
     * 删除供应商类型
     *
     * @return
     */
    void removeSupplierTypeById(Integer id);

    /**
     * 查询已存在的供应商档案对接人
     *
     * @return
     */
    List<CounterpartEntity> getExistCounterparts();

    SupplierEntity getByName(String supplier);

    /**
     * 批量更新供应商物料清单的物料状态
     *
     * @param
     * @return
     */
    void batchUpdateSupplierMaterials(com.yelink.dfs.entity.supplier.dto.SupplierMaterialBatchUpdateDTO batchUpdateDTO);

    SupplierEntity getEntityByCode(SupplierDetailDTO dto);

    /**
     * 以物料维度 刷新供应商物料清单
     *
     * @param dto
     */
    void refreshSupplierMaterialsByMaterial(SupplierMaterialByMaterialDTO dto);

    /**
     * 列表接口
     *
     * @param dto
     * @return
     */
    List<SupplierEntity> getList(SupplierSelectDTO dto);

    /**
     * 新增-更新供应商
     *
     * @param supplierDTO
     */
    void upsert(SupplierEntity supplierDTO);

    /**
     * 新增-更新供应商物料清单
     *
     * @param dto
     */
    void upsertSupplierMaterials(MaterialUpdateInsertDTO dto);

    Page<SupplierVO> getList2(SupplierQueryDTO dto);


    /**
     * 同步供应商物料清单
     *
     * @param dtos 供应商物料清单列表
     * @return 同步结果，包含新增、更新和失败的详细信息
     */
    SupplierMaterialSyncResultVO syncMaterials(List<MaterialUpdateInsertDTO> dtos);

    /**
     * 同步供应商档案信息
     * 唯一标识:供应商编码，不存在新增，存在则更新
     *
     * @param dtos 供应商档案列表
     * @return 同步结果，包含新增、更新和失败的详细信息
     */
    SupplierSyncResultVO syncSuppliers(List<SupplierInsertOrUpdateDTO> dtos);

    /**
     * 批量删除供应商档案
     * 注意：生效态的供应商档案不能删除，会抛出异常
     * 删除时会级联删除供应商物料数据
     *
     * @param dto 包含供应商编码列表的删除DTO
     * @return 批量删除结果，包含成功和失败的详细信息
     */
    SupplierBatchDeleteResultVO batchDeleteSuppliers(SupplierDeleteDTO dto);

    /**
     * 分页查询供应商档案列表
     *
     * @param dto 查询条件
     * @return 分页结果
     */
    Page<SupplierEntity> getSupplierList(SupplierQueryDTO dto);

    /**
     * 查询供应商档案详情
     *
     * @param dto 查询条件
     * @return 供应商档案详情
     */
    SupplierFieldDetailVO getSupplierDetail(SupplierDetailQueryDTO dto);

    /**
     * 批量新增供应商档案
     *
     * @param dto 批量新增DTO
     * @return 批量操作结果
     */
    SupplierBatchInsertResultVO batchInsertSuppliers(SupplierBatchInsertDTO dto);

    /**
     * 批量更新供应商档案
     *
     * @param dto 批量更新DTO
     * @return 批量操作结果
     */
    SupplierBatchUpdateResultVO batchUpdateSuppliers(SupplierBatchUpdateDTO dto);

    /**
     * 批量新增供应商物料
     *
     * @param dto 批量新增供应商物料DTO
     * @return 新增结果
     */
    SupplierMaterialBatchOperationResultVO batchInsertMaterials(SupplierMaterialBatchInsertDTO dto);

    /**
     * 批量更新供应商物料
     *
     * @param dto 批量更新供应商物料DTO
     * @return 更新结果
     */
    SupplierMaterialBatchOperationResultVO batchUpdateMaterials(SupplierMaterialBatchUpdateDTO dto);

    /**
     * 批量删除供应商物料
     *
     * @param dto 批量删除供应商物料DTO
     * @return 删除结果
     */
    SupplierMaterialBatchOperationResultVO batchDeleteMaterials(SupplierMaterialBatchDeleteDTO dto);

    /**
     * 获取供应商物料详情
     *
     * @param dto 查询参数
     * @return 供应商物料详情
     */
    SupplierMaterialDetailVO getMaterialDetail(SupplierMaterialDetailQueryDTO dto);
}

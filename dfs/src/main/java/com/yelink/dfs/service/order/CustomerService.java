package com.yelink.dfs.service.order;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.CounterpartEntity;
import com.yelink.dfs.entity.order.CustomerEntity;
import com.yelink.dfs.entity.order.dto.CounterpartDTO;
import com.yelink.dfs.open.v1.production.dto.CustomerAddressDTO;
import com.yelink.dfs.open.v1.production.dto.CustomerInsertOrUpdateDTO;
import com.yelink.dfs.open.v1.production.dto.CustomerMaterialInsertDTO;
import com.yelink.dfs.open.v1.production.dto.CustomerSelectDTO;
import com.yelink.dfs.open.v2.customer.dto.CustomerBatchInsertDTO;
import com.yelink.dfs.open.v2.customer.dto.CustomerBatchUpdateDTO;
import com.yelink.dfs.open.v2.customer.dto.CustomerDeleteDTO;
import com.yelink.dfs.open.v2.customer.dto.CustomerDetailQueryDTO;
import com.yelink.dfs.open.v2.customer.dto.CustomerQueryDTO;
import com.yelink.dfs.open.v2.customer.dto.CustomerMaterialQueryDTO;
import com.yelink.dfs.open.v2.customer.dto.CustomerMaterialDetailQueryDTO;
import com.yelink.dfs.open.v2.customer.dto.CustomerMaterialBatchInsertDTO;
import com.yelink.dfs.open.v2.customer.dto.CustomerMaterialBatchUpdateDTO;
import com.yelink.dfs.open.v2.customer.dto.CustomerMaterialBatchDeleteDTO;
import com.yelink.dfs.open.v2.customer.vo.CustomerBatchDeleteResultVO;
import com.yelink.dfs.open.v2.customer.vo.CustomerBatchInsertResultVO;
import com.yelink.dfs.open.v2.customer.vo.CustomerBatchUpdateResultVO;
import com.yelink.dfs.open.v2.customer.vo.CustomerFieldDetailVO;
import com.yelink.dfs.open.v2.customer.vo.CustomerSyncResultVO;
import com.yelink.dfs.open.v2.customer.vo.CustomerMaterialDetailVO;
import com.yelink.dfs.open.v2.customer.vo.CustomerMaterialBatchOperationResultVO;
import com.yelink.dfs.open.v2.customer.vo.CustomerMaterialSyncResultVO;
import com.yelink.dfs.entity.order.CustomerMaterialListEntity;
import com.yelink.dfscommon.common.service.ImportDataExtendService;
import com.yelink.dfscommon.dto.ApproveBatchDTO;
import com.yelink.dfscommon.dto.dfs.CustomerMaterialByMaterialDTO;
import com.yelink.dfscommon.entity.CommonType;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.util.List;


/**
 * Service
 *
 * @author xiong
 * @Date 2021-04-06 21:00
 */
public interface CustomerService extends IService<CustomerEntity>, ImportDataExtendService {

    /**
     * 分页模糊、条件查询客户列表
     *
     * @return
     */
    Page<CustomerEntity> list(CustomerSelectDTO selectDTO);

    /**
     * 新增客户
     *
     * @param entity
     * @return
     */
    CustomerEntity addCustomer(CustomerEntity entity);

    /**
     * 新增生效客户档案
     *
     * @param entity
     * @return
     */
    CustomerEntity addReleasedCustomer(CustomerEntity entity);

    /**
     * 删除客户信息
     *
     * @param id
     * @return
     */
    CustomerEntity deleteCustomerById(Integer id);

    /**
     * 更新客户信息
     *
     * @param entity
     * @return
     */
    boolean updateCustomer(CustomerEntity entity);

    /**
     * 获取客户状态以及对应的code码
     *
     * @return
     */
    List<CommonType> getAllState();

    /**
     * 详情
     *
     * @param id
     * @return
     */
    CustomerEntity detail(Integer id);

    /**
     * 审批
     *
     * @param approvalStatus
     * @param approvalSuggestion
     * @param id
     * @param username
     */
    void approve(Integer approvalStatus, String approvalSuggestion, Integer id, String username);

    /**
     * 批量审批
     *
     * @param dto
     */
    void approveBatch(ApproveBatchDTO dto);

    /**
     * 新增客户对接人
     *
     * @param counterpartDTO
     */

    void insertCounterpart(CounterpartDTO counterpartDTO, String type);

    /**
     * 查询客户对接人
     *
     * @return
     */
    List<CounterpartEntity> getCounterparts(String type, String isEnable);

    /**
     * 下载客户档案模板
     */
    void exportTemplate(HttpServletResponse response);

    /**
     * 客户档案信息导入
     *
     * @return
     */
    void uploadCustomerList(MultipartFile multipartFile, String username);

    /**
     * 查询客户档案中客户对接人
     *
     * @return
     */
    List<CounterpartEntity> getExistCounterparts();

    /**
     * 新增/更新客户物料清单
     * 以客户维度，全量覆盖物料信息
     *
     * @param
     * @return
     */
    void saveCustomerMaterials(CustomerEntity entity);

    /**
     * 通过Id获取客户物料清单信息
     *
     * @param customerCode
     * @return
     */
    CustomerEntity getMaterials(String customerCode);

    /**
     * 客户按地址维度查询
     *
     * @param selectDTO
     * @return
     */
    Page<CustomerAddressDTO> listCustomerAddress(CustomerSelectDTO selectDTO);

    /**
     * 以物料维度 刷新客户物料清单
     *
     * @param
     * @return
     */
    void refreshCustomerMaterialsByMaterial(CustomerMaterialByMaterialDTO entity);

    /**
     * 增量新增客户物料清单
     * 以客户维度，不覆盖所有的物料信息，仅增量新增物料信息
     *
     * @param
     * @return
     */
    void incrementCustomerMaterialsByCustomer(CustomerMaterialInsertDTO entity);

    /**
     * 更新已存在的客户物料清单
     *
     * @param
     * @return
     */
    void updateCustomerMaterialsByCustomer(CustomerMaterialInsertDTO insertDTO);

    /**
     * 新增更新客户
     *
     * @param entity
     */
    void upsert(CustomerEntity entity);

    /**
     * 同步客户档案信息
     * 唯一标识:客户编码，不存在新增，存在则更新
     *
     * @param dtos 客户档案列表
     * @return 同步结果，包含新增、更新和失败的详细信息
     */
    CustomerSyncResultVO sync(List<CustomerInsertOrUpdateDTO> dtos);

    /**
     * 同步客户物料清单
     * 唯一标识:客户编码+物料编码，不存在新增，存在则更新
     *
     * @param dtos 客户物料清单列表
     * @return 同步结果，包含新增、更新和失败的详细信息
     */
    CustomerMaterialSyncResultVO syncMaterials(List<CustomerMaterialInsertDTO> dtos);

    /**
     * 批量删除客户档案
     * 注意：生效态的客户档案不能删除，会抛出异常
     * 删除时会级联删除客户地址和客户物料数据
     *
     * @param dto 包含客户ID列表的删除DTO
     * @return 批量删除结果，包含成功和失败的详细信息
     */
    CustomerBatchDeleteResultVO batchDelete(CustomerDeleteDTO dto);

    /**
     * 分页查询客户档案列表
     *
     * @param dto 查询条件
     * @return 分页结果
     */
    Page<CustomerEntity> getList(CustomerQueryDTO dto);

    /**
     * 查询客户档案详情
     *
     * @param dto 查询条件
     * @return 客户档案详情
     */
    CustomerFieldDetailVO detail(CustomerDetailQueryDTO dto);

    /**
     * 批量新增客户档案
     *
     * @param dto 批量新增DTO
     * @return 批量操作结果
     */
    CustomerBatchInsertResultVO batchInsert(CustomerBatchInsertDTO dto);

    /**
     * 批量更新客户档案
     *
     * @param dto 批量更新DTO
     * @return 批量操作结果
     */
    CustomerBatchUpdateResultVO batchUpdate(CustomerBatchUpdateDTO dto);

    /**
     * 查询客户物料详情
     *
     * @param dto 查询参数
     * @return 客户物料详情
     */
    CustomerMaterialDetailVO getMaterialDetail(CustomerMaterialDetailQueryDTO dto);

    /**
     * 批量新增客户物料
     *
     * @param dto 批量新增参数
     * @return 新增结果
     */
    CustomerMaterialBatchOperationResultVO batchInsertMaterials(CustomerMaterialBatchInsertDTO dto);

    /**
     * 批量更新客户物料
     *
     * @param dto 批量更新参数
     * @return 更新结果
     */
    CustomerMaterialBatchOperationResultVO batchUpdateMaterials(CustomerMaterialBatchUpdateDTO dto);

    /**
     * 批量删除客户物料
     *
     * @param dto 批量删除参数
     * @return 删除结果
     */
    CustomerMaterialBatchOperationResultVO batchDeleteMaterials(CustomerMaterialBatchDeleteDTO dto);
}

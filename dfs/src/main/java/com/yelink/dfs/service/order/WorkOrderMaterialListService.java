package com.yelink.dfs.service.order;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.dto.WorkOrderPushDownDTO;
import com.yelink.dfs.entity.product.BomEntity;
import com.yelink.dfs.open.v2.order.dto.BatchChangeStateDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderExportReq;
import com.yelink.dfs.open.v2.order.dto.WorkOrderMaterialExportReq;
import com.yelink.dfscommon.common.service.ImportDataExtendService;
import com.yelink.dfscommon.dto.ApproveBatchDTO;
import com.yelink.dfscommon.dto.ams.open.order.MaterialListQuantityParam;
import com.yelink.dfscommon.dto.ams.order.CraftProcedureMaterialListDTO;
import com.yelink.dfscommon.dto.ams.order.MaterialListDTO;
import com.yelink.dfscommon.dto.dfs.OrderMaterialListDTO;
import com.yelink.dfscommon.dto.dfs.PushDownIdentifierInfoDTO;
import com.yelink.dfscommon.dto.dfs.push.AbstractPushDTO;
import com.yelink.dfscommon.dto.dfs.push.BomPushWorkOrderMaterialListVO;
import com.yelink.dfscommon.entity.ams.dto.MaterialListSelectDTO;
import com.yelink.dfscommon.entity.dfs.WorkOrderMaterialListEntity;
import com.yelink.dfscommon.entity.dfs.WorkOrderMaterialListMaterialEntity;
import com.yelink.dfscommon.vo.pushdown.OrderMaterialListVO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderMaterialListBatchDeleteDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderMaterialListBatchInsertDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderMaterialListBatchUpdateDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderMaterialListDetailQueryDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderMaterialListMaterialBatchDeleteDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderMaterialListMaterialBatchInsertDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderMaterialListMaterialBatchUpdateDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderMaterialListUpdateInsertDTO;
import com.yelink.dfs.open.v2.order.vo.WorkOrderMaterialListBatchDeleteResultVO;
import com.yelink.dfs.open.v2.order.vo.WorkOrderMaterialListBatchInsertResultVO;
import com.yelink.dfs.open.v2.order.vo.WorkOrderMaterialListBatchUpdateResultVO;
import com.yelink.dfs.open.v2.order.vo.WorkOrderMaterialListSyncResultVO;
import com.yelink.dfs.open.v2.order.vo.WorkOrderMaterialListVO;

import java.util.List;
import java.util.Map;

/**
 * @author sunwu
 * @Date 2022/9/1 14:51
 */
public interface WorkOrderMaterialListService extends IService<WorkOrderMaterialListEntity>, ImportDataExtendService {

    /**
     * 查询生产工单用料清单列表
     */
    Page<WorkOrderMaterialListEntity> getList(MaterialListSelectDTO materialListSelectDTO);

    void setNameForList(List<WorkOrderMaterialListEntity> records);

    /**
     * 新增生产工单用料清单
     *
     * @param entity
     * @return
     */
    void add(WorkOrderMaterialListEntity entity);

    /**
     * 更新生产工单用料清单
     *
     * @param
     * @return
     */
    void update(WorkOrderMaterialListEntity entity);

    /**
     * 删除生产工单用料清单
     *
     * @param
     * @return
     */
    WorkOrderMaterialListEntity delete(Integer materialListId);

    /**
     * 获取生产工单用料清单详情
     *
     * @param
     * @return
     */
    WorkOrderMaterialListEntity detail(Integer materialListId);

    /**
     * 审批
     */
    Boolean examineOrApprove(Integer approvalStatus, String approvalSuggestion, Integer materialListId, String username);

    /**
     * 批量审批
     *
     * @return
     */
    Boolean approveBatch(ApproveBatchDTO dto);

    /**
     * 新增生效的生产工单用料清单
     */
    void addReleasedOrder(WorkOrderMaterialListEntity entity);

    /**
     * 通过生产工单编号查询对应的用料清单
     *
     * @param workOrderNumber 生产工单编号
     * @return
     */
    List<WorkOrderMaterialListEntity> listMaterialListsByOrderNumber(String workOrderNumber);

    /**
     * 智能推荐：获取标准件和替代件的库存数量
     *
     * @param dtos
     * @return
     */
    List<MaterialListDTO> getRecommendQuantity(List<MaterialListDTO> dtos);

    /**
     * 通过生产工单号查询最新的bom以及出入库用量
     *
     * @param workOrderNumber 生产工单号
     * @return
     */
    BomEntity getBomWithStockByOrder(String workOrderNumber);

    /**
     * 更新生产工单用料清单的实际数量
     *
     * @param
     * @return
     */
    void updateQuantity(MaterialListQuantityParam param);

    /**
     * 通过工单的工艺工序/工单的物料获取用料清单
     * 逻辑：
     * 1、该工艺工序存在工序用料，如果不存在走2逻辑，存在则取工序用料
     * 2、获取工单物料的BOM
     */
    BomEntity getMaterialListByCraftProcedure(CraftProcedureMaterialListDTO dto);

    /**
     * 根据itemId和物料信息获取用料清单
     * 如果传了itemId，就读取配置项中的数据，判断是工序用料还是BOM物料
     * 如果没传itemId，使用默认逻辑
     *
     * @param dto 工艺工序物料清单DTO
     * @param itemId 配置项ID，可为空
     * @return BOM实体
     */
    List<BomEntity> getMaterialListByCraftProcedureWithConfig(CraftProcedureMaterialListDTO dto, Integer itemId);

    /**
     * 目标单据：按BOM下推生产工单用料清单：获取生产工单用料清单下推物料行列表
     */
    List<BomPushWorkOrderMaterialListVO.TargetOrderPushMaterialListVO> getBomPushMaterialList(AbstractPushDTO pushDown);

    /**
     * 目标单据：按BOM下推生产工单用料清单：生成生产工单用料清单
     *
     * @param pushDown 下推数据
     * @param username 操作人
     * @param code 此次下推的唯一标识
     * @param context 请求上下文（用于异步方法中记录操作日志）
     */
    void bomPushWorkOrderMaterialList(BomPushWorkOrderMaterialListVO pushDown, String username, String code,
                                     com.yelink.oplog.context.RequestContextHelper.RequestContext context);

    List<BomEntity> getBomEntities(String materialCode, Integer skuId, String businessType);

    /**
     * 源单据：获取生产工单用料清单物料行列表
     *
     * @return
     */
    List<OrderMaterialListVO> getPushDownMaterialList(OrderMaterialListDTO dto);

    Map<Integer, List<PushDownIdentifierInfoDTO>> batchGetPushDownIdentifierInfos(List<WorkOrderMaterialListMaterialEntity> materialEntities);

    /**
     * 批量校验关联工单是否存在
     *
     * @param relateNumbers 关联工单编号列表
     * @return 不存在的工单编号列表
     */
    List<String> validateRelateWorkOrdersExist(List<String> relateNumbers);

    /**
     * 批量新增生产工单用料清单
     *
     * @param dto 批量新增DTO
     * @return 批量新增结果
     */
    WorkOrderMaterialListBatchInsertResultVO batchInsert(WorkOrderMaterialListBatchInsertDTO dto);

    /**
     * 批量更新生产工单用料清单
     *
     * @param dto 批量更新DTO
     * @return 批量更新结果
     */
    WorkOrderMaterialListBatchUpdateResultVO batchUpdate(WorkOrderMaterialListBatchUpdateDTO dto);

    /**
     * 批量删除生产工单用料清单
     *
     * @param dto 批量删除DTO
     * @return 批量删除结果
     */
    WorkOrderMaterialListBatchDeleteResultVO batchDelete(WorkOrderMaterialListBatchDeleteDTO dto);

    /**
     * 同步生产工单用料清单（批量新增或更新）
     *
     * @param dtos 同步DTO列表
     * @return 同步结果
     */
    WorkOrderMaterialListSyncResultVO sync(List<WorkOrderMaterialListUpdateInsertDTO> dtos);

    /**
     * 生产工单用料清单详情查询
     *
     * @param dto 详情查询DTO
     * @return 生产工单用料清单详情
     */
    WorkOrderMaterialListVO detailV2(WorkOrderMaterialListDetailQueryDTO dto);

    /**
     * 批量新增生产工单用料清单物料行
     *
     * @param dto 批量新增物料行DTO
     * @return 新增的物料行ID列表
     */
    List<Integer> batchInsertMaterials(WorkOrderMaterialListMaterialBatchInsertDTO dto);

    /**
     * 批量更新生产工单用料清单物料行
     *
     * @param dto 批量更新物料行DTO
     * @return 更新的物料行ID列表
     */
    List<Integer> batchUpdateMaterials(WorkOrderMaterialListMaterialBatchUpdateDTO dto);

    /**
     * 批量删除生产工单用料清单物料行
     *
     * @param dto 批量删除物料行DTO
     * @return 删除的物料行ID列表
     */
    List<Integer> batchDeleteMaterials(WorkOrderMaterialListMaterialBatchDeleteDTO dto);

    /**
     * 导出 V2 (基于QueryDTO)
     */
    Long exportTaskV2(WorkOrderMaterialExportReq workOrderMaterialExportReq, String username);

    void batchUpdateState(BatchChangeStateDTO batchChangeStateDTO, String username);
}

package com.yelink.dfs.service.order;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.TakeOutApplicationEntity;
import com.yelink.dfs.entity.order.TakeOutApplicationMaterialEntity;
import com.yelink.dfs.entity.order.dto.TakeOutApplicationSelectDTO;
import com.yelink.dfscommon.dto.ApproveBatchDTO;
import com.yelink.dfscommon.dto.BillVo;

import java.util.List;


/**
 * Service
 *
 * @author xiong
 * @Date 2021-04-07 16:20
 */
public interface TakeOutApplicationService extends IService<TakeOutApplicationEntity> {

    /**
     * 创建生产领料单
     *
     * @param entity
     * @return
     */
    TakeOutApplicationEntity createTakeOutApplication(TakeOutApplicationEntity entity);

    /**
     * 新增生效领料单单
     *  @param entity
     * @param username
     * @return
     */
    TakeOutApplicationEntity addReleasedApplication(TakeOutApplicationEntity entity, String username);

    /**
     * 更新生产领料单
     *
     * @param entity
     * @param username
     * @return
     */
    TakeOutApplicationEntity updateTakeOutApplication(TakeOutApplicationEntity entity, String username);

    /**
     * 删除生产领料单
     *
     * @param id
     * @return
     */
    TakeOutApplicationEntity deleteTakeOutApplication(Integer id);

    /**
     * 查询生产领料单列表
     *
     * @param selectDTO TakeOutApplicationSelectDTO
     * @return
     */
    Page<TakeOutApplicationEntity> getTakeOutApplicationList(TakeOutApplicationSelectDTO selectDTO);

    /**
     * 查询生产领料单详情
     *
     * @param id
     * @return
     */
    TakeOutApplicationEntity getTakeOutApplication(Integer id);

    /**
     * 审批
     */
    void examineOrApprove(Integer approvalStatus, String approvalSuggestion, Integer id, String username);

    void approveBatch(ApproveBatchDTO dto);

    /**
     * 生产领料单新增前的判断：
     * 1、生产工单关联的生产领料单的数量之和(包括当前的生产领料单) > 生产工单BOM的计划数量，给前端提示
     *
     * @param entity 生产领料单
     * @return
     */
    List<BillVo> judgeBeforeInsert(TakeOutApplicationEntity entity);

    /**
     * 查询生产工单关联的 生产领料单(除创建和取消状态)关联的物料记录
     *
     * @param workOrderNumber 生产工单号
     * @return List<TakeOutApplicationMaterialEntity>
     */
    List<TakeOutApplicationMaterialEntity> listTakeOutApplicationMaterials(String workOrderNumber);

    TakeOutApplicationEntity getTakeOutApplicationByNumber(String applicationNum);
}

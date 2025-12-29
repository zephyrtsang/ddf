package com.yelink.dfs.service.pack;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.code.dto.PackageCodePrintDTO;
import com.yelink.dfs.entity.pack.PackageOrderEntity;
import com.yelink.dfs.entity.pack.dto.BatchUpdatePackageOrderDTO;
import com.yelink.dfs.entity.pack.dto.PackageOrderDTO;
import com.yelink.dfs.open.v1.locationMachine.dto.PackageOrderDetailDTO;
import com.yelink.dfscommon.dto.ApproveBatchDTO;
import com.yelink.dfscommon.entity.dfs.barcode.PrintDTO;

import java.util.List;


/**
 * 包装方案Service
 *
 * @author huangxiaocheng
 * @Date 2021-05-21 14:14
 */
public interface PackageOrderService extends IService<PackageOrderEntity> {


    /**
     * 查询列表
     *
     * @param dto
     * @param username
     * @return
     */
    Page<PackageOrderEntity> getList(PackageOrderDTO dto, String username);


    void showName(List<PackageOrderEntity> records, PackageOrderDetailDTO dto);

    /**
     * 新增
     *
     * @param entity
     */
    PackageOrderEntity addEntity(PackageOrderEntity entity);

    /**
     * 修改
     *
     * @param entity
     */
    PackageOrderEntity updateEntity(PackageOrderEntity entity);

    PackageOrderEntity getDetailById(Integer id);

    PackageOrderEntity deleteById(Integer id);

    PackageOrderEntity addReleased(PackageOrderEntity entity);

    void examineOrApprove(Integer approvalStatus, String approvalSuggestion, Integer id, String username);

    void approveBatch(ApproveBatchDTO dto);

    /**
     * 包装码打印（包装工单模式）
     *
     * @param code
     * @param packageOrderNumber
     * @param ruleId
     * @return
     */
    PrintDTO printPackageCode(PackageCodePrintDTO packageCodePrintDTO);

    PackageOrderEntity getSimpleEntity(String packageOrderNumber);

    List<PackageOrderEntity> getOrderList(PackageOrderDTO dto);

    List<PackageOrderEntity> getPackageOrderByCode(String code);

    /**
     * 更新包装工单完成数量
     * @param packageOrderNumber
     * @param finishCount
     */
    void updatePackageCount(String packageOrderNumber, Double finishCount);

    void batchUpdate(BatchUpdatePackageOrderDTO dto);

    String getBatchUpdateProgress();
}

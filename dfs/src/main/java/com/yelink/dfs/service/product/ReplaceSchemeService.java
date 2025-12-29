package com.yelink.dfs.service.product;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.product.ReplaceSchemeEntity;
import com.yelink.dfs.entity.product.ReplaceSchemeMaterialEntity;
import com.yelink.dfs.entity.product.dto.ReplaceSchemeSelectDTO;
import com.yelink.dfscommon.dto.ApproveBatchDTO;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;


/**
 * @author shenzm
 * @Date 2022-09-21 10:40
 */
public interface ReplaceSchemeService extends IService<ReplaceSchemeEntity> {

    /**
     * 查询替代方案列表
     *
     * @param selectDTO
     * @return
     */
    Page<ReplaceSchemeEntity> getList(ReplaceSchemeSelectDTO selectDTO);

    /**
     * 新增替代方案
     *
     * @param entity
     * @param username
     */
    void add(ReplaceSchemeEntity entity, String username);

    /**
     * 更新替代方案
     *
     * @param entity
     * @param username
     */
    void update(ReplaceSchemeEntity entity, String username);

    /**
     * 删除替代方案
     *
     * @param id
     * @return
     */
    void remove(Integer id);

    /**
     * 审批
     *
     * @param approvalStatus
     * @param approvalSuggestion
     * @param id
     * @param username
     */
    void examineOrApprove(Integer approvalStatus, String approvalSuggestion, Integer id, String username);

    /**
     * 批量审批
     *
     * @param dto
     */
    void approveBatch(ApproveBatchDTO dto);

    /**
     * 新增生效的替代方案
     *
     * @param entity
     * @param username
     */
    void addReleasedOrder(ReplaceSchemeEntity entity, String username);

    /**
     * 通过主物料编号查询关联的替代物
     *
     * @param mainMaterialCode 主物料编号
     * @return
     */
    List<ReplaceSchemeMaterialEntity> getReplaceMaterial(String mainMaterialCode);

    /**
     * 通过替代物编号查询关联的主物料
     *
     * @param replaceMaterialCode 替代物料编号
     * @return
     */
    List<ReplaceSchemeEntity> getMainMaterial(String replaceMaterialCode);

    /**
     * 新增-更新替代方案
     *
     * @param entity
     * @param username
     */
    void upsert(ReplaceSchemeEntity entity, String username);

    /**
     * 导出
     * @param response
     * @param dto
     */
    void export(HttpServletResponse response, ReplaceSchemeSelectDTO dto) throws IOException;
}

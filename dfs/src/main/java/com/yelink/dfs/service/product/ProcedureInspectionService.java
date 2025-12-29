package com.yelink.dfs.service.product;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.defect.dto.DefineBatchUpdateDTO;
import com.yelink.dfs.entity.product.ProcedureInspectionEntity;
import com.yelink.dfs.entity.product.dto.ProcedureInspectDTO;

import java.io.InputStream;
import java.util.List;

/**
 * @author yangyang
 * @Date 2022/5/6 11:46
 */
public interface ProcedureInspectionService extends IService<ProcedureInspectionEntity> {

    /**
     * 获取工序检验项列表
     *
     * @return
     */
    Page<ProcedureInspectionEntity> getList(ProcedureInspectDTO procedureInspectDTO);

    /**
     * 新增工序检验项
     *
     * @param entity
     */
    void saveProcedureInspection(ProcedureInspectionEntity entity);

    /**
     * 修改工序检验项
     *
     * @param entity
     */
    void updateProcedureInspection(ProcedureInspectionEntity entity);

    /**
     * 删除工序检验项
     *
     * @param id
     * @return
     */
    ProcedureInspectionEntity removeProcedureInspectionById(Integer id);

    /**
     * 查询工序检验项的详情
     *
     * @param id
     * @return
     */
    ProcedureInspectionEntity getProcedureInspectionDetail(Integer id);

    List<ProcedureInspectionEntity> getProcedureInspectionListByState(String fieldEname);

    /**
     * 通过工序检验名称查询工序检验项
     *
     * @param name
     * @return
     */
    ProcedureInspectionEntity getProcedureInspectionByName(String name);

    /**
     * 工序校验项定义导入
     */
    void importExcel(String originalFilename, InputStream inputStream, String username);
    /**
     * 保存并生效工序检验项定义
     *
     * @param entity
     * @return
     */
    void addReleasedDefine(ProcedureInspectionEntity entity);
    /**
     * 批量编辑工序检验项定义
     *
     * @param
     * @return
     */
    void batchUpdateDefine(DefineBatchUpdateDTO batchUpdateDTO);

    void removeItemTypeByCode(String code);

    void removeGroup(String code);
}

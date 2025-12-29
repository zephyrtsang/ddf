package com.yelink.dfs.service.defect;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.common.CommonVo;
import com.yelink.dfs.entity.defect.DefectDefineEntity;
import com.yelink.dfs.entity.defect.DefectSchemeEntity;
import com.yelink.dfs.open.v1.defect.dto.DefectSchemeSelectDTO;
import com.yelink.dfs.open.v2.defect.dto.DefectSchemeDetailQueryDTO;
import com.yelink.dfscommon.vo.DefectSchemeVO;

import java.util.List;
import java.util.Map;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-10-19 10:34
 */
public interface DefectSchemeService extends IService<DefectSchemeEntity> {

    Page<DefectSchemeEntity> getList(DefectSchemeSelectDTO dto);

    void setNameByList(List<DefectSchemeEntity> list);

    DefectSchemeEntity getSchemeDetail(Integer schemeId);

    void addScheme(DefectSchemeEntity entity);

    void updateScheme(DefectSchemeEntity entity);

    void removeSchemeById(Integer schemeId);

    List<DefectSchemeEntity> getReleasedList(String type);

    Map<String, List<DefectDefineEntity>> getSchemeByFid(Integer fid);

    /**
     * 根据工单&工序获取质检方案
     * @param workOrderNumber 工单号
     * @param procedureId 工序id
     * @return 方案
     */
    Map<String,Map<String, List<DefectDefineEntity>>> getSchemeByWorkOrderAndProcedure(String workOrderNumber, Integer procedureId);

    /**
     * 通过工位id、工艺工序id、工序id获取对应的质检方案，当三者都存在质检方案时由用户选择具体使用哪种方案，只有其中一者关联质检方案时直接展示
     * @param fid
     * @param craftProcedureId
     * @return
     */
    Map<String ,Map<String, List<DefectDefineEntity>>> getDefects(Integer fid, Integer craftProcedureId);

    /**
     * 查询质检方案关联类型下的生产基本单元列表
     *
     * @param type 质检方案的关联类型
     * @return
     */
    List<CommonVo> getProductBasicUnitListByType(String type, Integer schemeId);

    DefectSchemeVO detail(DefectSchemeDetailQueryDTO dto);

    void setAdditionInfo(List<DefectSchemeEntity> records, List<String> queryAddition);
}

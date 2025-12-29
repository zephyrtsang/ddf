package com.yelink.dfs.service.product;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.product.ProcedureInspectionEntity;
import com.yelink.dfs.entity.product.dto.CraftProcedureDefaultConfigDTO;
import com.yelink.dfs.entity.product.dto.InspectCompareDTO;
import com.yelink.dfs.open.v1.craft.vo.ProcedureInspectionConfigSelectDTO;
import com.yelink.dfscommon.constant.dfs.CompatorStateEnumDTO;
import com.yelink.dfscommon.entity.dfs.productFlowCode.ProcedureInspectionConfigEntity;

import java.util.List;

/**
 * @author yangyang
 * @Date 2022/5/6 11:46
 */
public interface ProcedureInspectionConfigService extends IService<ProcedureInspectionConfigEntity> {
    /**
     * 根据工序检验项的id删除工序检验项目配置数据
     *
     * @param id
     */
    void removeProcedureInspectById(Integer id);

    /**
     * 获取工序检验配置的检验项目和代号的下拉接口(生效状态的、当前工艺-工序中没有新增过的)
     *
     * @param craftProcedureId
     * @return
     */
    List<ProcedureInspectionEntity> getList(Integer craftProcedureId);

    /**
     * 新增工序检验配置
     *
     * @param entity
     */
    void saveProcedureInspectionConfig(ProcedureInspectionConfigEntity entity);

    /**
     * 校验字段规则
     *
     * @param standardValue 标准值
     * @param upperLimit    上限
     * @param downLimit     下限
     * @param dataType      数据类型
     */
    void checkFieldRules(String standardValue, String upperLimit, String downLimit, String dataType);

    /**
     * 编辑工序检验配置
     *
     * @param entity
     */
    void updateProcedureInspectionConfig(ProcedureInspectionConfigEntity entity);

    /**
     * 查询工序检验配置下检验项目的 标准值(添加name参数是为了解决方法定制化的问题)
     *
     * @param facId
     * @param workOrderNumber
     * @param name
     * @return
     */
    Double getStandard(Integer facId, String workOrderNumber, String name);

    /**
     * 获取检验项目配置的列表通过工艺工序id
     *
     * @param craftProcedureId
     * @return
     */
    List<ProcedureInspectionConfigEntity> getProcedureInspectionConfigEntities(Integer craftProcedureId);

    /**
     * 获取数据类型获取比较符号
     *
     * @param dataType
     * @return
     */
    List<InspectCompareDTO> getTypeList(String dataType);


    ProcedureInspectionConfigEntity getProcedureInspectionConfigDetail(Integer id);

    /**
     * 获取布尔类型的下拉接口
     *
     * @return
     */
    List<CompatorStateEnumDTO> getBooleanList();


    /**
     * 删除工艺绑定的信息
     * @param craftId
     */
    void removeByCraftId(Integer craftId);

    void addByProcedureDefaultConfig(CraftProcedureDefaultConfigDTO dto);

    Page<ProcedureInspectionConfigEntity> getList(ProcedureInspectionConfigSelectDTO selectDTO);

}

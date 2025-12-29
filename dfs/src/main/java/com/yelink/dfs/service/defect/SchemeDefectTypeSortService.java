package com.yelink.dfs.service.defect;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.defect.SchemeDefectTypeSortEntity;
import com.yelink.dfs.entity.defect.vo.SchemeDefectTypeSortElementVO;
import com.yelink.dfs.entity.defect.vo.SchemeDefectTypeSortVO;

import java.util.List;
import java.util.Set;


/**
 * Service
 *
 * @author shiqidi
 */
public interface SchemeDefectTypeSortService extends IService<SchemeDefectTypeSortEntity> {

    /**
     * 查询方案的不良排序列表
     * @param schemeId 方案id
     * @param schemeType 方案类型
     * @return 包含现有的所有不良类型，但不一定每个类型都有配置定义排序
     */
    List<SchemeDefectTypeSortElementVO> listBySchemeId(Integer schemeId, String schemeType);

    /**
     * 查询方案的不良排序列表
     * @param schemeId 方案id
     * @param schemeType 方案类型
     * @param typeList 类型列表
     * @return 只包含现有方案涉及到的类型， 按id排序
     */
    List<SchemeDefectTypeSortElementVO> getDefectTypeSortList(Integer schemeId, String schemeType, Set<String> typeList);

    /**
     * 编辑方案的不良排序列表
     * @param vo
     */
    void edit(SchemeDefectTypeSortVO vo);

    /**
     * 移除排序
     * @param schemeId 方案id
     * @param schemeType 方案类型
     */
    void removeBySchemeId(Integer schemeId, String schemeType);
}

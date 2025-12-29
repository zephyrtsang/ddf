package com.yelink.dfs.service.product;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.product.ReplaceBomMaterialEntity;
import com.yelink.dfs.entity.product.vo.ReplaceSchemeRelateBomVO;

import java.util.List;
import java.util.Set;


/**
 * @author shenzm
 * @Date 2022-09-21 10:40
 */
public interface ReplaceBomMaterialService extends IService<ReplaceBomMaterialEntity> {

    /**
     * 新增bom与替代料关系
     */
    void saveRelateBom(List<ReplaceSchemeRelateBomVO> bomEntities, Set<Integer> ids);


    /**
     * 删除关联的所有记录,然后重新添加
     *
     * @param relateBoms
     * @param replaceSchemeCode
     */
    void removeAllRelateBomAndAgainAdd(List<ReplaceSchemeRelateBomVO> relateBoms, String replaceSchemeCode);
    /**
     * 在原来基础上，新添加bom关联
     */
    void addNewRelateBom(List<ReplaceSchemeRelateBomVO> relateBoms, String replaceSchemeCode);

    /**
     * 根据BOM子物料id,查询关联
     *
     * @param bomMaterialId
     * @return
     */
    List<ReplaceBomMaterialEntity> listByBomMaterialId(Integer bomMaterialId);
}

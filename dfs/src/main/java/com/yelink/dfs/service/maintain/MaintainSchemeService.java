package com.yelink.dfs.service.maintain;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.defect.dto.FacDTO;
import com.yelink.dfs.entity.maintain.MaintainSchemeEntity;
import com.yelink.dfs.entity.maintain.dto.MaintainSchemePadDTO;

import java.util.ArrayList;
import java.util.List;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-10-19 10:35
 */
public interface MaintainSchemeService extends IService<MaintainSchemeEntity> {

    Page<MaintainSchemeEntity> getList(String schemeName, String schemeType, Integer status, Integer current, Integer size);

    MaintainSchemeEntity getSchemeDetail(Integer schemeId);

    void addScheme(MaintainSchemeEntity entity);

    void updateScheme(MaintainSchemeEntity entity);

    void removeSchemeById(Integer schemeId);

    List<MaintainSchemeEntity> getReleasedList();

    MaintainSchemePadDTO getSchemeByFid(Integer fid, Integer craftProcedureId);

    ArrayList<FacDTO> getFacList();

    /**
     * 根据维修方案id获取维修工位机所需实体
     *
     * @param schemeId
     * @return
     */
   MaintainSchemePadDTO getSchemePadDTO(Integer schemeId);
}

package com.yelink.dfs.service.defect;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.defect.DefectMaintainEntity;
import com.yelink.dfs.entity.maintain.dto.MaintainSchemePadDTO;

import java.util.List;

/**
 * Service
 *
 * @author wuzp
 * @Date 2023-09-01 15:37
 */
public interface DefectMaintainService extends IService<DefectMaintainEntity> {

   void saveByDefectId(Integer defectId, List<Integer> maintainIds);

   void saveByMaintainId(Integer maintainId, List<Integer> defectIds);

   List<DefectMaintainEntity> listByDefectId(Integer defectId);

   List<DefectMaintainEntity> listByMaintainId(Integer maintainId);

   void deleteByDefectId(Integer defectId);

   void deleteByMaintainId(Integer maintainId);
}

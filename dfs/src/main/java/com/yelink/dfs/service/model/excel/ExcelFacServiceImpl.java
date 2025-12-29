package com.yelink.dfs.service.model.excel;

import cn.hutool.core.collection.CollUtil;
import com.google.common.collect.Maps;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.model.FacilitiesCountTypeEnum;
import com.yelink.dfs.entity.defect.DefectSchemeEntity;
import com.yelink.dfs.entity.defect.DefectSchemeFacilitiesEntity;
import com.yelink.dfs.entity.maintain.MaintainSchemeEntity;
import com.yelink.dfs.entity.maintain.MaintainSchemeFacilitiesEntity;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.model.vo.ExcelLogVO;
import com.yelink.dfs.entity.model.vo.ExportFacVO;
import com.yelink.dfs.entity.model.vo.LogFacVO;
import com.yelink.dfs.service.defect.DefectSchemeFacilitiesService;
import com.yelink.dfs.service.defect.DefectSchemeService;
import com.yelink.dfs.service.excel.excel.BaseExcelImportDTO;
import com.yelink.dfs.service.maintain.MaintainSchemeFacilitiesService;
import com.yelink.dfs.service.maintain.MaintainSchemeService;
import com.yelink.dfs.service.model.FacilitiesService;
import com.yelink.dfscommon.constant.WhetherEnum;
import com.yelink.dfscommon.utils.JacksonUtil;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 *
 * @author idea
 */
@Component
public class ExcelFacServiceImpl implements ModelExcelService {
    @Resource
    private FacilitiesService facilitiesService;
    @Resource
    private DefectSchemeFacilitiesService defectSchemeFacilitiesService;
    @Resource
    private DefectSchemeService defectSchemeService;
    @Resource
    private MaintainSchemeFacilitiesService maintainSchemeFacilitiesService;
    @Resource
    private MaintainSchemeService maintainSchemeService;

    @Override
    public String sheetName() {
        return "工位";
    }

    @Override
    public int prior() {
        return 7;
    }

    @Override
    public int sort() {
        return 100;
    }

    @Override
    public ExcelLogVO importData(MultipartFile file) {
        return facilitiesService.importData(file);
    }


    @Override
    public List<?> exportList() {
        List<FacilitiesEntity> facs = facilitiesService.getAll();
        facilitiesService.showName(facs);
        // 质检/维修
        List<Integer> fids = facs.stream().map(FacilitiesEntity::getFid).collect(Collectors.toList());
        Map<Integer, String> facDefectNameMap = Maps.newHashMap();
        Map<Integer, String> facMaintainNameMap = Maps.newHashMap();
        if(CollUtil.isNotEmpty(facs)) {
            List<DefectSchemeFacilitiesEntity> defectRelates = defectSchemeFacilitiesService.lambdaQuery().in(DefectSchemeFacilitiesEntity::getFid, fids).list();
            List<Integer> defectIds = defectRelates.stream().map(DefectSchemeFacilitiesEntity::getSchemeId).collect(Collectors.toList());
            List<MaintainSchemeFacilitiesEntity> maintainRelates = maintainSchemeFacilitiesService.lambdaQuery().in(MaintainSchemeFacilitiesEntity::getFid, fids).list();
            List<Integer> maintainIds = maintainRelates.stream().map(MaintainSchemeFacilitiesEntity::getSchemeId).collect(Collectors.toList());
            if(CollUtil.isNotEmpty(defectIds)) {
                List<DefectSchemeEntity> defects = defectSchemeService.listByIds(defectIds);
                Map<Integer, String> defectIdNameMap = defects.stream().collect(Collectors.toMap(DefectSchemeEntity::getSchemeId, DefectSchemeEntity::getSchemeName));
                // 允许value为空
                facDefectNameMap.putAll(
                        defectRelates.stream().collect(HashMap::new, (m, v)-> m.put(v.getFid(), defectIdNameMap.get(v.getSchemeId())), HashMap::putAll)
                );
            }
            if(CollUtil.isNotEmpty(maintainIds)) {
                List<MaintainSchemeEntity> maintains = maintainSchemeService.listByIds(maintainIds);
                Map<Integer, String> maintainIdNameMap = maintains.stream().collect(Collectors.toMap(MaintainSchemeEntity::getSchemeId, MaintainSchemeEntity::getSchemeName));
                facMaintainNameMap.putAll(
                        maintainRelates.stream().collect(HashMap::new, (m, v)-> m.put(v.getFid(), maintainIdNameMap.get(v.getSchemeId())), HashMap::putAll)
                );
            }
        }
        return facs.stream().map(fac -> {
            ExportFacVO r = JacksonUtil.convertObject(fac, ExportFacVO.class);
            r.setProductName(fac.getLinename());
            r.setCodeStateCheckName(WhetherEnum.getNameByCode(fac.getCodeStateCheck()));
            r.setIsCheckName(FacilitiesCountTypeEnum.getNameByCode(fac.getIsCheck()));
            r.setIsMainName(WhetherEnum.getNameByCode(fac.getIsMain()));
            r.setIsCalConcurrentlyName(WhetherEnum.getNameByCode(fac.getIsCalConcurrently()));
            r.setIsInputName(WhetherEnum.getNameByCode(fac.getIsInput()));
            r.setDefectSchemeName(facDefectNameMap.get(fac.getFid()));
            r.setMaintainSchemeName(facMaintainNameMap.get(fac.getFid()));
            if(CollUtil.isNotEmpty(fac.getEmployeeNickname())) {
                r.setEmployeeNames(String.join(Constant.SEP, fac.getEmployeeNickname()));
            }
            return r;
        }).collect(Collectors.toList());

    }

    @Override
    public Class<?> exportClass() {
        return ExportFacVO.class;
    }

    @Override
    public Class<? extends BaseExcelImportDTO> logClass() {
        return LogFacVO.class;
    }
}

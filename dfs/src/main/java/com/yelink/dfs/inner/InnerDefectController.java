package com.yelink.dfs.inner;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.constant.defect.DefectDefineStateEnum;
import com.yelink.dfs.entity.defect.DefectDefineEntity;
import com.yelink.dfs.service.common.RequestService;
import com.yelink.dfs.service.defect.DefectDefineService;
import com.yelink.dfs.service.order.RecordWorkOrderUnqualifiedService;
import com.yelink.dfscommon.api.dfs.DefectInterface;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.dto.dfs.DefectRecordDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author sunwu
 * @Date 2022/9/1 19:15
 */
@AllArgsConstructor
@RestController
public class InnerDefectController extends BaseController  implements DefectInterface {
    private DefectDefineService defectDefineService;
    private RecordWorkOrderUnqualifiedService recordWorkOrderUnqualifiedService;
    private RequestService requestService;

    /**
     * 通过ids获取不良定义集合
     *
     * @param defectIds
     * @return
     */
    @Override
    public ResponseData listByIds(List<Integer> defectIds) {
        List<DefectDefineEntity> defineEntities = defectDefineService.listByIds(defectIds);
        defectDefineService.setNameByList(defineEntities);
        return ResponseData.success(defineEntities);
    }

    @Override
    public ResponseData list() {
        List<DefectDefineEntity> result = defectDefineService.lambdaQuery().eq(DefectDefineEntity::getState, DefectDefineStateEnum.RELEASED.getCode()).list();
        defectDefineService.setNameByList(result);
        return ResponseData.success(result);
    }

    @Override
    public ResponseData listByCodes(List<String> defectCodes) {
        List<DefectDefineEntity> list = defectDefineService.lambdaQuery()
                .in(DefectDefineEntity::getDefectCode, defectCodes)
                .list();
        return ResponseData.success(list);
    }

    /**
     * 通过ids获取不良定义集合
     *
     * @param defectId
     * @return
     */
    @Override
    public ResponseData getDetailById(Integer defectId) {
        DefectDefineEntity defineEntity = defectDefineService.getDetailById(defectId);
        return ResponseData.success(defineEntity);
    }

    /**
     * 模糊查询不良定义Id
     *
     * @param defectName
     * @return
     */
    @Override
    public ResponseData listIdsByName(String defectName) {
        if (StringUtils.isBlank(defectName)){
            return ResponseData.success(new ArrayList<>());
        }
        List<DefectDefineEntity> list = defectDefineService.lambdaQuery()
                .select(DefectDefineEntity::getDefectId)
                .like(DefectDefineEntity::getDefectName, defectName)
                .list();
        List<Integer> ids = list.stream().map(DefectDefineEntity::getDefectId).collect(Collectors.toList());
        return ResponseData.success(ids);
    }

    @Override
    public ResponseData addDefectRecords(DefectRecordDTO defectRecordDTO) {
        String username = getUsername();
        try {
            recordWorkOrderUnqualifiedService.saveRecord(defectRecordDTO, username);
        } catch (ResponseException e) {
            return ResponseData.fail(e.getMessage());
        }
        return ResponseData.success();
    }
}

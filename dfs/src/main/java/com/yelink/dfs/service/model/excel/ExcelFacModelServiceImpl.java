package com.yelink.dfs.service.model.excel;

import cn.hutool.core.collection.CollUtil;
import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.entity.model.dto.ExcelFacModelDTO;
import com.yelink.dfs.entity.model.vo.ExcelLogVO;
import com.yelink.dfs.entity.model.vo.ExportFacModelVO;
import com.yelink.dfs.entity.model.vo.LogFacModelVO;
import com.yelink.dfs.service.excel.excel.BaseExcelImportDTO;
import com.yelink.dfs.service.model.ModelService;
import com.yelink.dfscommon.constant.ModelEnum;
import com.yelink.dfscommon.utils.JacksonUtil;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 *
 * @author idea
 */
@Component
public class ExcelFacModelServiceImpl implements ModelExcelService {
    @Resource
    private ModelService modelService;


    @Override
    public String sheetName() {
        return "工位类型";
    }

    @Override
    public int prior() {
        return 4;
    }

    @Override
    public int sort() {
        return 40;
    }

    @Override
    public ExcelLogVO importData(MultipartFile file) {
        return modelService.importData(file, ModelEnum.FACILITY, ExcelFacModelDTO.class);
    }


    @Override
    public List<?> exportList() {
        List<ModelEntity> models = modelService.getListByType(ModelEnum.FACILITY);
        // 找上级的制造单元
        List<Integer> pids = models.stream().map(ModelEntity::getPid).collect(Collectors.toList());
        if(CollUtil.isNotEmpty(pids)) {
            Map<Integer, ModelEntity> lineModelIdMap = modelService.listByIds(pids).stream().collect(Collectors.toMap(ModelEntity::getId, Function.identity()));
            models.forEach(e -> {
                ModelEntity lineModel = lineModelIdMap.get(e.getPid());
                if(lineModel != null) {
                    e.setPname(lineModel.getName());
                }
            });
        }
        return JacksonUtil.convertArray(models, exportClass());
    }

    @Override
    public Class<?> exportClass() {
        return ExportFacModelVO.class;
    }
    @Override
    public Class<? extends BaseExcelImportDTO> logClass() {
        return LogFacModelVO.class;
    }
}

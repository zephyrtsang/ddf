
package com.yelink.dfs.service.model.excel;

import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.entity.model.dto.ExcelDeviceModelDTO;
import com.yelink.dfs.entity.model.vo.ExcelLogVO;
import com.yelink.dfs.entity.model.vo.ExportDeviceModelVO;
import com.yelink.dfs.entity.model.vo.LogDeviceModelVO;
import com.yelink.dfs.service.excel.excel.BaseExcelImportDTO;
import com.yelink.dfs.service.model.ModelService;
import com.yelink.dfscommon.constant.ModelEnum;
import com.yelink.dfscommon.utils.JacksonUtil;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * 设备模型导入模块 已废弃
 * @author idea
 */
@Component
@Deprecated
public class ExcelDeviceModelServiceImpl implements ModelExcelService {
    @Resource
    private ModelService modelService;


    @Override
    public String sheetName() {
        return "设备类型";
    }

    @Override
    public int prior() {
        return 3;
    }

    @Override
    public int sort() {
        return 45;
    }

    @Override
    public ExcelLogVO importData(MultipartFile file) {
        return modelService.importData(file, ModelEnum.DEVICE, ExcelDeviceModelDTO.class);
    }


    @Override
    public List<?> exportList() {
        List<ModelEntity> models = modelService.getListByType(ModelEnum.DEVICE);
        return JacksonUtil.convertArray(models, exportClass());
    }

    @Override
    public Class<?> exportClass() {
        return ExportDeviceModelVO.class;
    }

    @Override
    public Class<? extends BaseExcelImportDTO> logClass() {
        return LogDeviceModelVO.class;
    }
}

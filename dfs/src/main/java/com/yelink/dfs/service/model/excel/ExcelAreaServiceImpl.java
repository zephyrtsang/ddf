package com.yelink.dfs.service.model.excel;

import com.yelink.dfs.entity.model.AreaEntity;
import com.yelink.dfs.entity.model.vo.ExcelLogVO;
import com.yelink.dfs.entity.model.vo.ExportAreaVO;
import com.yelink.dfs.entity.model.vo.LogAreaVO;
import com.yelink.dfs.service.excel.excel.BaseExcelImportDTO;
import com.yelink.dfs.service.model.AreaService;
import com.yelink.dfscommon.constant.NetworkStatusEnum;
import com.yelink.dfscommon.utils.JacksonUtil;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.Resource;
import java.util.List;

/**
 *
 * @author idea
 */
@Component
public class ExcelAreaServiceImpl implements ModelExcelService {
    @Resource
    private AreaService areaService;


    @Override
    public String sheetName() {
        return "厂区";
    }

    @Override
    public int prior() {
        return 1;
    }

    @Override
    public int sort() {
        return 1;
    }

    @Override
    public ExcelLogVO importData(MultipartFile file) {
        return areaService.importData(file);
    }


    @Override
    public List<?> exportList() {
        List<AreaEntity> list = areaService.list();
        list.forEach(e -> e.setNetworkStatusName(NetworkStatusEnum.getNameByCode(e.getNetworkStatus())));
        return JacksonUtil.convertArray(list, exportClass());
    }

    @Override
    public Class<?> exportClass() {
        return ExportAreaVO.class;
    }

    @Override
    public Class<? extends BaseExcelImportDTO> logClass() {
        return LogAreaVO.class;
    }
}

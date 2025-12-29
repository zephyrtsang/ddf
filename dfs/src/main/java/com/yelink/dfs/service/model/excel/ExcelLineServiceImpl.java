package com.yelink.dfs.service.model.excel;

import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.model.vo.ExcelLogVO;
import com.yelink.dfs.entity.model.vo.ExportLineVO;
import com.yelink.dfs.entity.model.vo.LogLineVO;
import com.yelink.dfs.service.excel.excel.BaseExcelImportDTO;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfscommon.constant.WhetherEnum;
import com.yelink.dfscommon.utils.JacksonUtil;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 *
 * @author idea
 */
@Component
public class ExcelLineServiceImpl implements ModelExcelService {
    @Resource
    private ProductionLineService productionLineService;


    @Override
    public String sheetName() {
        return "制造单元";
    }

    @Override
    public int prior() {
        return 6;
    }

    @Override
    public int sort() {
        return 70;
    }

    @Override
    public ExcelLogVO importData(MultipartFile file) {
        return productionLineService.importData(file);
    }


    @Override
    public List<?> exportList() {
        List<ProductionLineEntity> lines = productionLineService.list();
        productionLineService.showName(lines, new ArrayList<>());
        return lines.stream().map(line -> {
            ExportLineVO r = JacksonUtil.convertObject(line, ExportLineVO.class);
            r.setProductionLineName(line.getName());
            r.setIsCalOeeStr(WhetherEnum.getNameByCode(line.getIsCalOee()));
            r.setIsCalBeatStr(WhetherEnum.getNameByCode(line.getIsCalBeat()));
            return r;
        }).collect(Collectors.toList());

    }

    @Override
    public Class<?> exportClass() {
        return ExportLineVO.class;
    }

    @Override
    public Class<? extends BaseExcelImportDTO> logClass() {
        return LogLineVO.class;
    }
}

package com.yelink.dfs.service.model.excel;

import com.yelink.dfs.entity.model.AreaEntity;
import com.yelink.dfs.entity.model.GridEntity;
import com.yelink.dfs.entity.model.vo.ExcelLogVO;
import com.yelink.dfs.entity.model.vo.ExportGridVO;
import com.yelink.dfs.entity.model.vo.LogFacVO;
import com.yelink.dfs.entity.model.vo.LogGridVO;
import com.yelink.dfs.service.excel.excel.BaseExcelImportDTO;
import com.yelink.dfs.service.model.AreaService;
import com.yelink.dfs.service.model.GridService;
import com.yelink.dfscommon.utils.JacksonUtil;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 *
 * @author idea
 */
@Component
public class ExcelGridServiceImpl implements ModelExcelService {
    @Resource
    private GridService gridService;

    @Resource
    private AreaService areaService;


    @Override
    public String sheetName() {
        return "车间";
    }

    @Override
    public int prior() {
        return 2;
    }

    @Override
    public int sort() {
        return 2;
    }

    @Override
    public ExcelLogVO importData(MultipartFile file) {
        return gridService.importData(file);
    }


    @Override
    public List<?> exportList() {
        List<GridEntity> grids = gridService.list();
        // 厂区的名称
        List<Integer> aids = grids.stream().map(GridEntity::getAid).collect(Collectors.toList());
        Map<Integer, AreaEntity> areaIdMap = areaService.getMapByIds(aids);
        grids.forEach(e -> {
            AreaEntity area = areaIdMap.get(e.getAid());
            if(area != null) {
                e.setAname(area.getAname());
            }
        });
        return JacksonUtil.convertArray(grids, exportClass());
    }

    @Override
    public Class<?> exportClass() {
        return ExportGridVO.class;
    }
    @Override
    public Class<? extends BaseExcelImportDTO> logClass() {
        return LogGridVO.class;
    }
}

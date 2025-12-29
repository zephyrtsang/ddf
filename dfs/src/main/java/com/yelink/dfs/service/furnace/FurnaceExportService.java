package com.yelink.dfs.service.furnace;

import com.yelink.dfscommon.constant.CommonEnum;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * @author xiong
 * @Date 2022/3/30 14:10
 */
public interface FurnaceExportService {
    /**
     * 导出精炼炉报表
     *
     * @param startTime
     * @param endTime
     * @param response
     * @throws IOException
     */
    void exportRefiningFurnace(String startTime, String endTime, HttpServletResponse response) throws IOException;

    /**
     * 获取导出类型
     *
     * @return
     */
    List<CommonEnum> geProgramTypeList();

    /**
     * 导出精炼炉报表
     * @param startTime
     * @param endTime
     * @param fid
     * @param response
     */
    void exportElectricFurnace(String startTime, String endTime, Integer fid, HttpServletResponse response) throws IOException;
}

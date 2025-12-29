package com.yelink.dfs.service.furnace;

/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2021-08-03 19:22
 */
public interface FurnaceCommonService {
    /**
     * 确认化验结果
     *
     * @param number
     * @param furnace
     * @param sequence
     * @param userName
     * @author huangxiaocheng
     */
    void submit(String number, String furnace, Integer sequence, Integer fid, String userName, Integer reportFid);


    /**
     * 添加BOM绑定的辅料
     *
     * @param
     * @return
     */
    void saveByWorkOrderProductCode(String workOrderNum, Integer sequence, String furnaceCode, Integer fid, String username);
}

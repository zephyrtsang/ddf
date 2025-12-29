package com.yelink.dfs.service.furnace;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.furnace.LaboratoryReportEntity;
import com.yelink.dfs.entity.furnace.dto.LaboratoryReportDto;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;


/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2021-08-03 19:21
 */
public interface LaboratoryReportService extends IService<LaboratoryReportEntity> {
    /**
     * 获取炉次的最新一条化验结果
     * <p>
     * LaboratoryReportEntity
     *
     * @return
     * @author huangxiaocheng
     */
    LaboratoryReportDto getNewestVal(LaboratoryReportEntity laboratoryReportEntity);

    /**
     * 获取状态可用的化验样次信息
     *
     * @return
     * @author huangxiaocheng
     */
    List<Map<String, Object>> listSpecimen();

    /**
     * 获取炉次的历史化验结果
     *
     * @return
     */
    List<Map<String, Object>> listSpecimenHistory(String furnaceCode);

    /**
     * 选中某一次的化验样次后,返回修正前与修正后的数据
     *
     * @param number
     * @return
     * @author huangxiaocheng
     */
    List<Map<String, Object>> selectOneSpecimen(String number, String username);

    /**
     * 获取工位炉次的化验数+1
     *
     * @param furnaceCode
     * @param fid
     * @return
     * @author huangxiaocheng
     */
    Integer getSequence(String furnaceCode, String fid);

    /**
     * 根据化验样次找到所有化验值
     *
     * @param number
     * @return
     */
    List<Map<String, Object>> getSpecimenValueList(String number);

    /**
     * 计算碳当量Ceq Ceq(碳当量)=C+Mn/6+(Cr+V+Mo)/5+(Cu+Ni)/15;
     *
     * @param elementMap
     */
    Double calculateCeq(Map<String, Double> elementMap);

    /**
     * 获取需要展示的元素列表
     *
     * @return
     * @author huangxiaocheng
     */

    List<String> listElement();

    /**
     * 废弃化验结果
     *
     * @param number
     * @return
     */
    void abandonSpecimen(String number, String username);

    /**
     * 添加化验记录，返回化验记录id
     *
     * @param sensorValue
     * @param isAfter     是否是修改后的值
     * @return
     */
    String addSpecimen(JSONObject sensorValue, Boolean isAfter, Integer isUser, String userName);

    /**
     * 修改元素校验值
     *
     * @param number
     * @param elementName
     * @param reviseValue
     * @return
     */
    List<Map<String, Object>> editSpecimenValue(String number, String elementName, String reviseValue);

    /**
     * 按时间导出excel
     *
     * @param startTime
     * @param endTime
     */
    void exportExcel(Integer reportFid, String startTime, String endTime, HttpServletResponse response) throws IOException;


    /**
     * @param furnaceCode
     * @param fid
     * @return
     */
    LaboratoryReportDto getNewestSpecimen(String furnaceCode, Integer fid);


    /**
     * 发送消息到webSocket
     *
     * @param laboratoryReportDto
     */
    void submitMessage(LaboratoryReportDto laboratoryReportDto, Integer fid, String furnaceCode);

    /**
     * 获取最近的一条记录
     *
     * @return
     */
    LaboratoryReportEntity getNewestReport(String furnaceCode, Integer fid);


    void updateSpecimenValues(String number, Map<String, Double> map);

    /**
     * 获取工位上报的历史记录
     *  @param reportFid
     * @param current
     * @param size
     * @return
     */
    Page<LaboratoryReportEntity> reportHistoryListByReportFid(Integer reportFid, Integer current, Integer size);
}

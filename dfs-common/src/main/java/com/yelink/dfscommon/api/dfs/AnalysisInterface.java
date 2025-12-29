package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Date;

/**
 * @author huangxiacheng
 * @description: 调用dfs专家系统统一接口
 * @time 2021/7/9 11:35
 */
@FeignClient(value = "dfs", path = "/api")
public interface AnalysisInterface {
    /**
     * 获取指标参考值
     *
     * @return
     */
    @RequestMapping("/analysis/reference/list")
    ResponseData listReferenceByState(@RequestHeader(value = "pageSize") int pageSize,
                                      @RequestHeader(value = "currentPage") int currentPage);

    /**
     * 拿到需要展示的指标
     *
     * @return
     */
    @RequestMapping("/analysis/show/reference/list")
    ResponseData getShowReference();

    /**
     * 拿到符合条件的指标记录
     *
     * @return
     */
    @RequestMapping("/analysis/show/target/list")
    ResponseData getShowTarget(@RequestParam(required = false) String batches, @RequestParam(required = false) Date startTime, @RequestParam(required = false) Date endTime, @RequestHeader String targetName);

    /**
     * 根据指标名和批次拿到特殊指标集合
     *
     * @param targetName
     * @param batches
     * @return
     * @author huangxiaocheng
     */
    @RequestMapping("/analysis/special/target/list")
    ResponseData getListByTargetAndBatch(@RequestHeader String targetName, @RequestHeader String batches);

    /**
     * 获取指标的对应的最新值
     *
     * @param deviceId
     * @param targetName
     * @param batch
     * @return
     * @author huangxiaocheng
     */
    @RequestMapping("/analysis/target/newVal")
    ResponseData getNewValByBatch(@RequestHeader String targetName, @RequestHeader Integer deviceId, @RequestHeader String batch);

    /**
     * 根据所需获取指标记录条数
     *
     * @param
     * @return
     */
    @RequestMapping("/analysis/target/records")
    ResponseData getTargetRecords(@RequestParam Integer deviceId, @RequestParam String targetName, @RequestParam Integer limit, @RequestParam(required = false) Date startTime);


    /**
     * 获取设备相关参考值
     */
    @RequestMapping("/analysis/sterilization/limit")
    ResponseData getSterilizationLimit(@RequestParam String targetName, @RequestParam(required = false) String batch);

    /**
     * 获取targetDict
     *
     * @param targetName
     * @return
     */
    @RequestMapping("/analysis/targetDict/get")
    ResponseData getTargetDictEntity(@RequestParam String targetName);

    @RequestMapping("/analysis/set/sterilization/limit")
    ResponseData setSterilizationUpperLowerLimit(@RequestBody Object param);

    /**
     * 获取最后灭菌时长的批次号
     *
     * @param
     * @return
     */
    @RequestMapping("/analysis/get/sterilization/batch")
    ResponseData getBatchByTime(@RequestParam String targetName, @RequestParam(required = false) String theSterilizationEndTime, @RequestParam Integer deviceId);

    /**
     * 按天获取工位的能耗
     *
     * @param
     * @return
     */
    @RequestMapping("/analysis/get/date/power")
    ResponseData getPowerByDate(@RequestParam Integer fid, @RequestParam String dateString);

    /**
     * 获取工位列表
     *
     * @param
     * @return
     */
    @RequestMapping("/analysis/power/fac/list")
    ResponseData getFacList();

}


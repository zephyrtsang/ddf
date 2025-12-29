package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.dto.KafkaDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;


/**
 * @author zengzhengfu
 * @description: 调用dfs公共接口
 * @time 2022/3/6 11:35
 */
@FeignClient(value = "dfs", path = "/api")
public interface CommonInterface {

    /**
     * 设置redis数据
     * key : uuid 唯一值
     * value : Object 对象
     *
     * @param kafkaDTO
     */
    @RequestMapping("/inner/common/set/object")
    void setObjectByUuid(@RequestBody KafkaDTO kafkaDTO);

    /**
     * 获取redis数据
     * @param  uuid 唯一标识
     * @param  waitingTime 等待时长
     * @return
     */
    @RequestMapping("/inner/common/get/object")
    ResponseData getObjectByUuid(@RequestParam String uuid, @RequestParam Integer waitingTime);

    /**
     * 获取redis数据
     * @param  uuid 唯一标识
     * @return
     */
    @RequestMapping("/inner/common/remove/redis_key")
    void removeRedisKey(@RequestParam String uuid);

    /**
     * 获取指定时间内产线产量
     *
     * @param lineId
     * @param startDate
     * @param endDate
     * @return
     */
    @RequestMapping("/inner/common/count/line")
    ResponseData getAutoCountByLine(@RequestParam(value = "lineId") Integer lineId,
                                    @RequestParam(value = "startDate") Long startDate,
                                    @RequestParam(value = "endDate") Long endDate);

    /**
     * 获取最后一个工位
     *
     * @param lineId
     * @return
     */
    @RequestMapping("/inner/common/last/facilities")
    ResponseData getLastFacilities(@RequestParam(value = "lineId") Integer lineId);

    /**
     * 获取绑定同一计数器的其他产线
     *
     * @param lineId
     * @return
     */
    @RequestMapping("/inner/common/other/line")
    ResponseData getOtherLineId(@RequestParam(value = "lineId") Integer lineId);

    /**
     * 获取指定时间内产线产量
     *
     * @param lineId
     * @param start
     * @param end
     * @param recordId
     * @param type
     * @return
     */
    @RequestMapping("/inner/common/count/line/accumulation")
    ResponseData getAutoCountByLineAccumulation(@RequestParam(value = "lineId") Integer lineId,
                                                @RequestParam(value = "start") Long start,
                                                @RequestParam(value = "end") Long end,
                                                @RequestParam(value = "recordId") Integer recordId,
                                                @RequestParam(value = "type") String type);

    /**
     * 删除计数器记录id
     *
     * @param recordId
     * @param type
     */
    @RequestMapping("/inner/remove/recordId/type")
    void removeEuiMark(@RequestParam(value = "recordId") Integer recordId, @RequestParam(value = "type") String type);

    /**
     * 获取工厂名字
     *
     * @return
     */
    @RequestMapping("/inner/get/factory/name")
    ResponseData getFactoryName();

    /**
     * 处理erp同步数据
     *
     * @return
     */
    @RequestMapping("/inner/deal/syn/data")
    ResponseData dealSynData(@RequestParam String tableName, @RequestBody(required = false) String data);

    /**
     * 发送websocket数据
     *
     * @param websocketTopic
     * @param content
     */
    @RequestMapping("/inner/send/websocket")
    void sendWebsocket(@RequestParam String websocketTopic, @RequestParam Object content);

    /**
     * 更新计数器记录id
     *
     * @param eui
     * @param countId
     * @param date
     * @param recordId
     * @param type
     */
    @RequestMapping("/inner/update/eui/mark")
    void saveOrUpdateEuiMark(@RequestParam String eui,
                             @RequestParam Integer countId,
                             @RequestParam Long date,
                             @RequestParam Integer recordId,
                             @RequestParam String type);

    /**
     * 获取规则编号
     *
     * @return
     */
    @RequestMapping("/inner/get/rule/code")
    ResponseData getRuleCode(@RequestParam String type);


    /**
     * 查询是否需要审批
     *
     * @param code
     * @return
     */
    @RequestMapping("/inner/get/approval/config")
    ResponseData getConfigByCode(@RequestParam String code);

    /**
     * 获取老化标准时长
     *
     * @param workOrderNumber
     * @param fid
     * @param standardName
     * @return
     */
    @RequestMapping("/inner/get/aging/standard/duration")
    ResponseData getStandardDuration(@RequestParam String workOrderNumber, @RequestParam Integer fid, @RequestParam String standardName);

    /**
     * 获取流水码信息
     *
     * @param pipelineCode
     * @return
     */
    @RequestMapping("/inner/get/product/flow/code")
    ResponseData getProductFlowCodeEntity(@RequestParam String pipelineCode);

    /**
     * 是否开启作业工单特性
     *
     * @return true 开启 false 关闭
     */
    @RequestMapping("/inner/is/open/operation/order")
    ResponseData isOpenOperationOrder();

    /**
     * 获取dfs版本
     *
     * @return true 开启 false 关闭
     */
    @RequestMapping("/v1/open/sys/dfs/version")
    ResponseData getDfsVersion() throws Exception;
}

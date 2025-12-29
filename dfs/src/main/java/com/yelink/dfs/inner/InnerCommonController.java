package com.yelink.dfs.inner;

import com.yelink.dfs.common.CodeFactory;
import com.yelink.dfs.service.approve.config.ApproveConfigService;
import com.yelink.dfs.service.code.ProductFlowCodeService;
import com.yelink.dfs.service.common.CommonService;
import com.yelink.dfs.service.impl.common.WorkPropertise;
import com.yelink.dfs.service.impl.synchronize.common.TableSynStrategyContext;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.order.EuiMarkService;
import com.yelink.dfs.service.product.ProcedureInspectionConfigService;
import com.yelink.dfs.service.sys.SysService;
import com.yelink.dfscommon.api.dfs.CommonInterface;
import com.yelink.dfscommon.dto.KafkaDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.inner.service.KafkaWebSocketPublisher;
import com.yelink.notice.entity.MessageContent;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.concurrent.TimeUnit;

/**
 * @author huangxiaocheng
 * @description: 公共处理方法接口
 * @time 2021/7/9 12:01
 */
@Slf4j
@AllArgsConstructor
@RestController
public class InnerCommonController implements CommonInterface {

    private CommonService commonService;
    private ProductionLineService productionLineService;
    private EuiMarkService euiMarkService;
    private WorkPropertise workPropertise;
    private TableSynStrategyContext tableSynStrategyContext;
    private KafkaWebSocketPublisher kafkaWebSocketPublisher;
    private ApproveConfigService approveConfigService;
    private ProcedureInspectionConfigService procedureInspectionConfigService;
    private ProductFlowCodeService productFlowCodeService;
    private RedisTemplate redisTemplate;
    private SysService sysService;
    private CodeFactory codeFactory;

    @Override
    public void setObjectByUuid(KafkaDTO kafkaDTO) {
        redisTemplate.opsForList().leftPush(kafkaDTO.getUuid(), kafkaDTO.getObject());
        redisTemplate.expire(kafkaDTO.getUuid(), 5, TimeUnit.MINUTES);
    }

    @Override
    public ResponseData getObjectByUuid(String uuid, Integer waitingTime) {
        return ResponseData.success(redisTemplate.opsForList().rightPop(uuid, waitingTime, TimeUnit.SECONDS));
    }

    @Override
    public void removeRedisKey(String uuid) {
        redisTemplate.delete(uuid);
    }

    /**
     * 获取记录时间
     *
     * @return
     */
    @Override
    public ResponseData getAutoCountByLine(Integer lineId, Long startDate, Long endDate) {
        return ResponseData.success(commonService.getAutoCountByLine(productionLineService.getById(lineId), new Date(startDate), new Date(endDate)));
    }

    @Override
    public ResponseData getLastFacilities(Integer lineId) {
        return ResponseData.success(commonService.getLastFacilities(productionLineService.getById(lineId)));
    }

    @Override
    public ResponseData getOtherLineId(Integer lineId) {
        return ResponseData.success(commonService.getOtherLineId(lineId));
    }

    @Override
    public ResponseData getAutoCountByLineAccumulation(Integer lineId, Long start, Long end, Integer recordId, String type) {
        return ResponseData.success(commonService.getAutoCountByLineAccumulation(productionLineService.getById(lineId), new Date(start), new Date(end), recordId, type));
    }

    @Override
    public void removeEuiMark(Integer recordId, String type) {
        euiMarkService.removeEuiMarkByIdAndType(recordId, type);
    }

    /**
     * 获取工厂名字
     */
    @Override
    public ResponseData getFactoryName() {
        return ResponseData.success(workPropertise.getFactory());
    }

    /**
     * 处理erp同步数据
     *
     * @return
     */
    @Override
    public ResponseData dealSynData(String tableName, String data) {
        tableSynStrategyContext.dealData(tableName, data);
        return ResponseData.success();
    }

    /**
     * 发送websocket数据
     *
     * @param websocketTopic
     * @param content
     */
    @Override
    public void sendWebsocket(String websocketTopic, Object content) {
        kafkaWebSocketPublisher.sendMessage(websocketTopic, MessageContent
                .builder()
                .message(content)
                .time(new Date())
                .build());
    }

    @Override
    public void saveOrUpdateEuiMark(String eui, Integer countId, Long date, Integer recordId, String type) {
        euiMarkService.saveOrUpdateEuiMark(eui, countId, new Date(date), recordId, type);
    }

    @Override
    public ResponseData getRuleCode(String type) {
        return ResponseData.success(codeFactory.getOrderNumber(type));
    }

    @Override
    public ResponseData getConfigByCode(String code) {
        Boolean aBoolean = approveConfigService.getConfigByCode(code);
        return ResponseData.success(aBoolean);
    }

    @Override
    public ResponseData getStandardDuration(String workOrderNumber, Integer fid, String standardName) {
        Double standard = procedureInspectionConfigService.getStandard(fid, workOrderNumber, standardName);
        return ResponseData.success(standard);
    }

    @Override
    public ResponseData getProductFlowCodeEntity(String pipelineCode) {
        return ResponseData.success(productFlowCodeService.getByProductFlowCode(pipelineCode));
    }

    @Override
    public ResponseData isOpenOperationOrder() {
        return ResponseData.success(workPropertise.getIsOpenOperationOrder());
    }

    @Override
    public ResponseData getDfsVersion() throws Exception {
        return ResponseData.success(sysService.dfsVersion());
    }

}

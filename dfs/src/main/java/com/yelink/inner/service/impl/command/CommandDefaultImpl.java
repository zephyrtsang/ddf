package com.yelink.inner.service.impl.command;

import com.alibaba.fastjson.JSONObject;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.inner.common.IotService;
import com.yelink.inner.constant.ProductInfoConstant;
import com.yelink.inner.constant.iot.CommandDTO;
import com.yelink.inner.data.access.SensorIotSetInfo;
import com.yelink.inner.manager.YelinkiotInterface;
import com.yelink.inner.service.CommandService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @Description: 电子料架点灯服务
 * @Author: shenzm
 * @Date: 2022/11/8
 */
@Slf4j
@Service(ProductInfoConstant.COMMAND_DEFAULT)
@AllArgsConstructor
public class CommandDefaultImpl implements CommandService {

    private final YelinkiotInterface yelinkiotInterface;
    private final IotService iotService;

    /**
     * 属性获取：{"code":0,"data":{"params":{"ddd":4454}}}
     * <p>
     * 属性设置：{"code":0,"message":"下发成功","data":{"params":"232"}}
     * <p>
     * 属性下了个有问题的寄存器地址；{"code":500,"message":"下发失败！ 非法数据地址"}
     * <p>
     * 属性下发时设备不在线：{"code":500,"message":"设备未连接, 下发失败!"}
     *
     * @param sensorIotSetInfo
     * @return
     */
    @Override
    public ResponseData sendCommand(SensorIotSetInfo sensorIotSetInfo) {
        //获取token
        String token = iotService.getToken();

        CommandDTO commandDTO = CommandDTO.builder()
                .devName(sensorIotSetInfo.getEui())
                .inputParams(sensorIotSetInfo.getSetData())
                .build();
        ResponseData command = yelinkiotInterface.command(token, commandDTO);
        log.info("下发命令返回：" + JSONObject.toJSONString(command));
        //转为dfs的返回码
        if (ResponseData.IOT_SUCCESS_CODE.equals(command.getCode())) {
            command.setCode(ResponseData.SUCCESS_CODE);
        } else {
            command.setCode(ResponseData.FAIL_CODE);
        }
        return command;
        /*if (ResponseData.IOT_SUCCESS_CODE.equals(command.getCode())) {
            return true;
        }
        log.error(command.getMessage());
        return false;*/
    }
}

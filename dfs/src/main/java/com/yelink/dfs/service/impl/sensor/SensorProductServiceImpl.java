package com.yelink.dfs.service.impl.sensor;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.sensor.SensorProductEntity;
import com.yelink.dfs.entity.sensor.dto.IotProductDTO;
import com.yelink.dfs.mapper.sensor.SensorProductMapper;
import com.yelink.dfs.service.sensor.SensorProductService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.inner.common.IotService;
import com.yelink.inner.constant.iot.IotConstant;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author xiong
 * @Date 2021-09-23 16:35
 */
@Service
@AllArgsConstructor
public class SensorProductServiceImpl extends ServiceImpl<SensorProductMapper, SensorProductEntity> implements SensorProductService {

    private IotService iotService;

    /**
     * 根据sensorType查询IOT可绑定的productKey列表
     *
     * @return
     */
    @Override
    public List<IotProductDTO> getIotProductKeys(String sensorType) {
        String suffixUrl = "/device/product/getFunction?functionType=" + IotConstant.FUNCTION_TYPE_ATTRIBUTES;
        MultiValueMap<String, Object> requestEntity = new LinkedMultiValueMap<>();
        List<IotProductDTO> productList = JacksonUtil.getResponseArray(
                iotService.requestIotService(suffixUrl, HttpMethod.GET, requestEntity), IotProductDTO.class);
        List<String> productKeys = this.lambdaQuery().ne(SensorProductEntity::getSensorType, sensorType).list()
                .stream().map(SensorProductEntity::getProductKey).filter(o -> !StringUtils.isBlank(o))
                .collect(Collectors.toList());
        // 其他采集设备类型已绑定过的productKey
        Set<String> otherProductKeys = new HashSet<>();
        productKeys.forEach(o -> {
            String[] split = o.split(Constants.SEP);
            for (String productKey : split) {
                otherProductKeys.add(productKey);
            }
        });
        // 去除其他采集设备类型已绑定过的productKey
        productList.removeIf(o -> otherProductKeys.contains(o.getProductKey()));
        return productList;
    }
}

package com.yelink.dfs.inner;

import com.yelink.dfs.entity.order.CustomerEntity;
import com.yelink.dfs.service.order.CustomerService;
import com.yelink.dfscommon.api.dfs.CustomerInterface;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.dto.dfs.CustomerSelectDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * @author sunwu
 * @Date 2022/9/5 20:49
 */
@AllArgsConstructor
@RestController
public class InnerCustomerController implements CustomerInterface {
    private final CustomerService customerService;

    @Override
    public ResponseData getCustomerByCode(String customerCode) {
        CustomerEntity one = customerService.lambdaQuery()
                .eq(CustomerEntity::getCustomerCode, customerCode)
                .one();
        return ResponseData.success(one);
    }

    @Override
    public ResponseData listCustomerByCodes(String customerCodes) {
        ArrayList<String> codes = new ArrayList<>(Arrays.asList(customerCodes.split(Constants.SEP)));
        List<CustomerEntity> list = new ArrayList<>();
        if (!CollectionUtils.isEmpty(codes)) {
            list = customerService.lambdaQuery()
                    .in(CustomerEntity::getCustomerCode, codes)
                    .list();
        }
        return ResponseData.success(list);
    }

    @Override
    public ResponseData listCustomerLikeName(String customerName) {
        List<CustomerEntity> list = new ArrayList<>();
        if (StringUtils.isNotEmpty(customerName)) {
            list = customerService.lambdaQuery()
                    .like(CustomerEntity::getCustomerName, customerName)
                    .list();
        }
        return ResponseData.success(list);
    }

    @Override
    public ResponseData getCustomerList(CustomerSelectDTO dto) {
        List<CustomerEntity> list = customerService.lambdaQuery()
                .eq(dto.getCustomerCode() != null, CustomerEntity::getCustomerCode, dto.getCustomerCode())
                .list();
        return ResponseData.success(list);
    }
}

package com.yelink.inner.data.push;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * @Description: 手环阈值KEY
 * @Author: zengzhengfu
 * @Date: 2020/12/17
 */
@Data
@AllArgsConstructor
public class WristbandConfig {
    public static final String IA_UPPER_LIMIT = "IaUpperLimit";
    public static final String IA_LOWER_LIMIT = "IaLowerLimit";
    public static final String IB_UPPER_LIMIT = "IbUpperLimit";
    public static final String IB_LOWER_LIMIT = "IbLowerLimit";
    public static final String IC_UPPER_LIMIT = "IcUpperLimit";
    public static final String IC_LOWER_LIMIT = "IcLowerLimit";
}

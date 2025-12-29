package com.yelink.dfs.entity.user.dto;

import com.yelink.dfs.entity.common.UploadEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description:
 * @Author: SQ
 * @Date: 2021/12/28 11:21
 * @Version:1.0
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SignatureDTO extends UploadEntity {

    /**
     * 签名设备IP
     */
    private String deviceIp;
    /**
     * 签名设备Mac
     */
    private String deviceMac;
}

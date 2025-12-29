package com.yelink.dfs.entity.device.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 班次人员 - 设备
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ShiftUserDeviceVO {
    public static final String TYPE = "shiftUserDevice";

    private Integer deviceId;
    private String deviceCode;
    private String deviceName;

    @JsonIgnore
    private String username;
    @JsonIgnore
    private Integer shiftId;

    public String group() {
        return shiftId + Constants.SEP + username;
    }
    public String uniCode() {
        return shiftId + Constants.SEP + username + Constants.SEP + deviceId;
    }

    public DictEntity covertDict() {
        return DictEntity.builder()
                .code(group())
                .name(uniCode())
                .type(TYPE)
                .unit(String.valueOf(shiftId))
                .des(String.valueOf(username))
                .value(String.valueOf(deviceId))
                .build();
    }
    public static ShiftUserDeviceVO covertFromDict(DictEntity dict) {
        return ShiftUserDeviceVO.builder()
                .username(dict.getDes())
                .shiftId(Integer.valueOf(dict.getUnit()))
                .deviceId(Integer.valueOf(dict.getValue()))
                .build();
    }
}

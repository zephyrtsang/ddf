package com.yelink.dfs.open.v1.ocs.constant;

import com.yelink.dfscommon.constant.EnumDTO;

import java.util.ArrayList;
import java.util.List;

public enum DeviceProductionEnum {

    GRID("grid", "车间"),
    WORK_CENTER("workCenter", "工作中心"),
    LINE("line", "产线"),
    DEVICE_MODEL("deviceModel", "设备类型"),
    ;

    private String code;
    private String name;

    DeviceProductionEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public static String getNameByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (DeviceProductionEnum appendixTypeEnum : DeviceProductionEnum.values()) {
            if (appendixTypeEnum.code.equals(code)) {
                return appendixTypeEnum.name;
            }
        }
        return null;
    }

    /**
     * 将枚举值转化成list集合
     *
     * @return
     */
    public static List<EnumDTO> toList() {
        List<EnumDTO> list = new ArrayList<>();
        for (DeviceProductionEnum appendixTypeEnum : DeviceProductionEnum.values()) {
            list.add(EnumDTO.builder().code(appendixTypeEnum.code).name(appendixTypeEnum.name).build());
        }
        return list;
    }
}

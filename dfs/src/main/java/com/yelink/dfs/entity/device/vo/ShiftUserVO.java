package com.yelink.dfs.entity.device.vo;

import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * 班次人员
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ShiftUserVO {
    public static final String TYPE = "shiftUser";
    private String username;
    private String nickname;

    private Integer shiftId;
    private String shiftType;

    private List<ShiftUserDeviceVO> shiftUserDevices;

    public String group() {
        return shiftId + Constants.SEP + username;
    }

    public DictEntity covertDict() {
        return DictEntity.builder()
                .code(group())
                .type(TYPE)
                .unit(String.valueOf(shiftId))
                .des(String.valueOf(username))
                .build();
    }
    public static ShiftUserVO covertFromDict(DictEntity dict) {
        return ShiftUserVO.builder()
                .username(dict.getDes())
                .shiftId(Integer.valueOf(dict.getUnit()))
                .build();
    }
}

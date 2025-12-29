package com.yelink.dfs.entity.device.dto;

import com.yelink.dfs.entity.device.vo.ShiftUserDeviceVO;
import com.yelink.dfs.entity.device.vo.ShiftUserVO;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.ToString;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 班次人员 - 设备
 * @author idea
 */
@Data
@ToString
public class ShiftUserDeviceDTO {

    @NotNull
    private Integer shiftId;


    @NotEmpty
    private String username;


    @NotEmpty
    private List<Integer> deviceIds;

    public ShiftUserVO toShiftUser() {
        return ShiftUserVO.builder().shiftId(shiftId).username(username).build();
    }

    public List<ShiftUserDeviceVO> toShiftUserDevice() {
        return deviceIds.stream()
                .distinct()
                .map(e -> ShiftUserDeviceVO.builder().deviceId(e).shiftId(shiftId).username(username).build())
                .collect(Collectors.toList());
    }
}

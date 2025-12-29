package com.yelink.dfscommon.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 * @author sunwu
 * @Date 2022/6/24 16:16
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ScreenTagDeviceDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private String tagName;
    private List<Integer> deviceIds;
    private Integer screenId;
}

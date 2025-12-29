package com.yelink.dfs.entity.target.record.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author yejairun
 * @date 2021/9/13 19:40
 */

@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class LineBeatDTO {


    private Integer lineId;
    private String lineName;

    private List<BeatDTO> beats;

}

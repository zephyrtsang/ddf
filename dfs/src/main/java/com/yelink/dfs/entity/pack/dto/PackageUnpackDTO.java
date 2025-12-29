package com.yelink.dfs.entity.pack.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author sunwu
 * @Date 2023/3/22 15:08
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class PackageUnpackDTO {
    private Integer facId;
    private String workOrderNumber;

    private String boxNumber;
    private List<String> nameplateSns;

}

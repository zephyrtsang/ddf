package com.yelink.dfs.entity.user.dto;

import com.yelink.dfs.entity.user.DepartmentEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zhuangweiqin
 * @Date 2021-05-18 11:56
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DepartmentDTO {

    private String label;
    private Integer value;
    private List<DepartmentEntity> children;

}

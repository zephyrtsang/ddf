package com.yelink.dfs.entity.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author xiong
 * @Date 2021/9/17 15:06
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class SynchronizationVo {
    private List<String> keyList;
}

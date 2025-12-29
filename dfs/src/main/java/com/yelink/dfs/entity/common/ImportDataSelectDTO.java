package com.yelink.dfs.entity.common;

import com.yelink.dfscommon.common.sort.BasePageDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author shiqidi
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ImportDataSelectDTO extends BasePageDTO {

    private List<String> importTypes;
    private String fileName;
    private String startTime;
    private String endTime;

}

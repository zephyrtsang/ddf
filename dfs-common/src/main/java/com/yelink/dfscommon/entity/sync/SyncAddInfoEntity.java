package com.yelink.dfscommon.entity.sync;

import com.yelink.dfscommon.dto.SyncAddRoleInfoDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 * @author Chensn
 * @Date 2022-03-25 12:04
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SyncAddInfoEntity implements Serializable {
    private static final long serialVersionUID = 1L;


    private String tag;
    /**
     *
     */
    private List<SyncAddRoleInfoDTO> syncInfo;

}

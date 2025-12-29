package com.yelink.dfscommon.constant;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author shiqidi
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class JsonParseException extends RuntimeException {


    public JsonParseException(String message, Throwable cause) {
        super(message, cause);
    }


}

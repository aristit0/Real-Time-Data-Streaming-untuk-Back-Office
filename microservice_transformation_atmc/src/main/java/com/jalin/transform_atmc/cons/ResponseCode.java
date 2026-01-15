package com.jalin.transform_atmc.cons;

import java.util.HashSet;
import java.util.Set;

public class ResponseCode {
    public static final String RESP_DEFAULT = "99";
    public static final Set<String> RESP_SUCCESS = new HashSet<>(Set.of("00","0"));
    public static final String RESP_FAIL68 = "68";
}

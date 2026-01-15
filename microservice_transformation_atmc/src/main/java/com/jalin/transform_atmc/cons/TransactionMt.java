package com.jalin.transform_atmc.cons;

import java.util.HashSet;
import java.util.Set;

public class TransactionMt {
    public static final Set<String> MT_WITHDRAW = new HashSet<>(Set.of("1", "133", "303"));
    public static final Set<String> MT_TRANSFER = new HashSet<>(Set.of("76", "153"));
    public static  final Set<String> MT_PAYMENT = new HashSet<>(Set.of("43","132"));
}

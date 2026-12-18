package com.petfuneral.utils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 订单号/预约号生成工具
 * 规则：业务前缀 + yyyyMMdd + 随机数，保证唯一性
 */
public class OrderNoUtils {

    private static final SimpleDateFormat SDF = new SimpleDateFormat("yyyyMMddHHmmss");

    /**
     * 生成订单号 PF + 14位时间 + 4位随机数
     */
    public static synchronized String generateOrderNo() {
        return "PF" + SDF.format(new Date()) + randomNum(4);
    }

    /**
     * 生成预约编号 AP + 14位时间 + 4位随机数
     */
    public static synchronized String generateAppointmentNo() {
        return "AP" + SDF.format(new Date()) + randomNum(4);
    }

    /**
     * 生成支付流水号 PAY + 14位时间 + 6位随机数
     */
    public static synchronized String generatePaymentNo() {
        return "PAY" + SDF.format(new Date()) + randomNum(6);
    }

    private static String randomNum(int length) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(ThreadLocalRandom.current().nextInt(10));
        }
        return sb.toString();
    }
}

package com.petfuneral.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 系统状态码
 */
@Getter
@AllArgsConstructor
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    FAILED(500, "操作失败"),
    UNAUTHORIZED(401, "未认证或认证已过期"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源不存在"),
    PARAM_ERROR(400, "参数错误"),
    PARAM_VALID_ERROR(40001, "参数校验失败"),

    // 用户相关 1xxxx
    USER_NOT_EXIST(10001, "用户不存在"),
    USER_ALREADY_EXIST(10002, "用户名已存在"),
    USER_PASSWORD_ERROR(10003, "用户名或密码错误"),
    USER_DISABLED(10004, "账号已被禁用"),
    USER_NOT_LOGIN(10005, "用户未登录"),
    TOKEN_INVALID(10006, "Token无效"),
    TOKEN_EXPIRED(10007, "Token已过期"),

    // 业务相关 2xxxx
    PET_NOT_EXIST(20001, "宠物不存在"),
    SERVICE_NOT_EXIST(20002, "服务项目不存在"),
    ORDER_NOT_EXIST(20003, "订单不存在"),
    ORDER_STATUS_ERROR(20004, "订单状态异常"),
    ORDER_PAY_FAIL(20005, "订单支付失败"),
    APPOINTMENT_NOT_EXIST(20006, "预约不存在"),
    APPOINTMENT_STATUS_ERROR(20007, "预约状态异常"),
    MEMORIAL_NOT_EXIST(20008, "纪念馆不存在"),
    PRODUCT_NOT_EXIST(20009, "商品不存在"),
    STOCK_NOT_ENOUGH(20010, "库存不足"),
    CATEGORY_NOT_EXIST(20011, "分类不存在"),
    PACKAGE_NOT_EXIST(20012, "套餐不存在"),
    REVIEW_ALREADY_EXIST(20013, "该订单已评价"),

    // 文件相关 3xxxx
    FILE_UPLOAD_FAIL(30001, "文件上传失败"),
    FILE_TYPE_NOT_SUPPORT(30002, "文件类型不支持"),
    FILE_TOO_LARGE(30003, "文件过大"),
    ADMIN_NOT_EXIST(30004, "管理员不存在");

    private final Integer code;
    private final String message;
}

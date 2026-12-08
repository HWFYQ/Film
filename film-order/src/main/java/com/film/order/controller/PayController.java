package com.film.order.controller;

import com.film.common.result.Result;
import com.film.order.dto.OrderDetailDTO;
import com.film.order.service.AlipayService;
import com.film.order.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * 支付控制器 - 支付宝沙箱支付
 */
@Slf4j
@RestController
@RequestMapping("/api/pay")
@RequiredArgsConstructor
@CrossOrigin
public class PayController {

    private final OrderService orderService;
    private final AlipayService alipayService;

    /**
     * 发起支付宝支付
     * 前端调用后，返回支付宝支付表单HTML，前端直接渲染跳转
     */
    @PostMapping("/submit")
    public Result<Map<String, Object>> submitPayment(
            @RequestHeader(value = "Authorization", required = false) String token,
            @RequestBody Map<String, String> params) {

        String orderNumber = params.get("orderNumber");

        if (orderNumber == null || orderNumber.isEmpty()) {
            return Result.error(400, "订单号不能为空");
        }

        // 查询订单详情
        OrderDetailDTO order = orderService.findOrderDetail(orderNumber);
        if (order == null) {
            return Result.error(404, "订单不存在");
        }

        // 生成商品名称
        String subject = "星映平台-《" + order.getMovieTitle() + "》电影票";

        // 调用支付宝创建支付
        String payFormHtml = alipayService.createPagePay(
                orderNumber,
                order.getTotalPrice(),
                subject
        );

        Map<String, Object> data = new HashMap<>();
        data.put("orderNumber", orderNumber);
        data.put("payForm", payFormHtml);

        return Result.success(data);
    }

    /**
     * 支付宝异步通知回调（服务器对服务器）
     * 用户在支付宝完成支付后，支付宝POST调用此接口通知支付结果
     */
    @PostMapping("/notify")
    public String alipayNotify(HttpServletRequest request) {
        try {
            Map<String, String> notifyResult = alipayService.handleNotify(request);

            if ("success".equals(notifyResult.get("status"))) {
                // 更新订单状态为已支付
                orderService.paySuccess(
                        notifyResult.get("orderNumber"),
                        notifyResult.get("transactionId")
                );
            }
            // 必须返回"success"，否则支付宝会持续重发通知
            return "success";
        } catch (Exception e) {
            e.printStackTrace();
            return "failure";
        }
    }

    /**
     * 支付宝同步回调（用户浏览器跳转）
     * 用户在支付宝支付完成后，浏览器自动跳转回此地址
     * 此回调不可信，仅用于页面跳转，实际支付状态以异步通知或查询为准
     */
    @GetMapping("/return")
    public void alipayReturn(
            @RequestParam(required = false) String out_trade_no,
            HttpServletRequest request,
            HttpServletResponse response) throws IOException {

        if (out_trade_no != null && !out_trade_no.isEmpty()) {
            // 通过查询API确认支付状态（更可靠）
            boolean paid = alipayService.queryPayStatus(out_trade_no);
            if (paid) {
                // 如果还没被异步通知更新，这里再更新一次
                orderService.paySuccess(out_trade_no, "alipay_query_" + System.currentTimeMillis());
            }
            // 重定向到前端支付成功页面
            response.sendRedirect("http://localhost:3000/#/order/pay/success?orderNumber=" + out_trade_no);
        } else {
            response.sendRedirect("http://localhost:3000/#/order/my");
        }
    }

    /**
     * 前端轮询查询支付状态
     * 查询到已支付时，同时更新订单状态（兜底，防止支付宝异步通知无法到达 localhost）
     */
    @GetMapping("/status/{orderNumber}")
    public Result<Map<String, Object>> queryPayStatus(@PathVariable String orderNumber) {
        boolean paid = alipayService.queryPayStatus(orderNumber);

        // 如果支付宝已支付，但数据库状态未更新，这里主动更新（兜底）
        if (paid) {
            try {
                orderService.paySuccess(orderNumber, "alipay_query_" + System.currentTimeMillis());
            } catch (Exception e) {
                // 可能已被其他流程更新，忽略重复更新错误
                log.warn("轮询更新订单状态失败, orderNumber={}, msg={}", orderNumber, e.getMessage());
            }
        }

        Map<String, Object> data = new HashMap<>();
        data.put("orderNumber", orderNumber);
        data.put("paid", paid);

        return Result.success(data);
    }

    /**
     * 支付成功页面数据接口
     */
    @GetMapping("/success/{orderNumber}")
    public Result<Map<String, Object>> paymentSuccess(@PathVariable String orderNumber) {
        var order = orderService.findByOrderNumber(orderNumber);

        Map<String, Object> data = new HashMap<>();
        data.put("order", order);

        return Result.success(data);
    }

    /**
     * 支付失败
     */
    @GetMapping("/error/{orderNumber}")
    public Result<Map<String, Object>> paymentError(@PathVariable String orderNumber) {
        var order = orderService.findByOrderNumber(orderNumber);

        Map<String, Object> data = new HashMap<>();
        data.put("order", order);

        return Result.success(data);
    }
}

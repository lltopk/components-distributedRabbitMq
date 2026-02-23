package com.distributed.rabbitmq.controller;

import com.distributed.rabbitmq.model.OrderMessage;
import com.distributed.rabbitmq.producer.OrderMessageProducer;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;

/**
 * 测试控制器
 * 用于测试 RabbitMQ 消息发送
 *
 * @author distributed
 */
@RestController
@RequestMapping("/api/test")
public class TestController {
    
    @Resource
    private OrderMessageProducer orderMessageProducer;
    
    /**
     * 测试发送订单创建消息
     */
    @PostMapping("/order/create")
    public ResponseEntity<String> sendOrderCreate(@RequestBody OrderMessage message) {
        orderMessageProducer.sendOrderCreateMessage(message);
        return ResponseEntity.ok("订单创建消息已发送");
    }
    
    /**
     * 测试发送订单支付消息
     */
    @PostMapping("/order/pay")
    public ResponseEntity<String> sendOrderPay(@RequestBody OrderMessage message) {
        orderMessageProducer.sendOrderPayMessage(message);
        return ResponseEntity.ok("订单支付消息已发送");
    }
    
    /**
     * 测试发送通知消息
     */
    @PostMapping("/notification/send")
    public ResponseEntity<String> sendNotification(@RequestBody OrderMessage message) {
        orderMessageProducer.sendNotificationMessage(message);
        return ResponseEntity.ok("通知消息已发送");
    }
}

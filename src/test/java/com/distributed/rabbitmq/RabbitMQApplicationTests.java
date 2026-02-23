package com.distributed.rabbitmq;

import com.distributed.rabbitmq.model.OrderMessage;
import com.distributed.rabbitmq.producer.OrderMessageProducer;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import javax.annotation.Resource;

/**
 * RabbitMQ 自动注册测试
 *
 * @author distributed
 */
@SpringBootTest
@SpringJUnitConfig(classes = RabbitMQApplication.class)
class RabbitMQApplicationTests {
    
    @Resource
    private OrderMessageProducer orderMessageProducer;
    
    @Test
    void contextLoads() {
        // 测试 Spring 上下文加载成功
    }
    
    @Test
    void testSendOrderCreateMessage() {
        // 测试发送订单创建消息
        OrderMessage message = OrderMessage.builder()
                .orderId(1L)
                .orderNo("ORDER-2024-001")
                .userId(100L)
                .amount(99.99)
                .status("CREATED")
                .build();
        
        orderMessageProducer.sendOrderCreateMessage(message);
    }
    
    @Test
    void testSendOrderPayMessage() {
        // 测试发送订单支付消息
        OrderMessage message = OrderMessage.builder()
                .orderId(1L)
                .orderNo("ORDER-2024-001")
                .userId(100L)
                .amount(99.99)
                .status("PAID")
                .build();
        
        orderMessageProducer.sendOrderPayMessage(message);
    }
    
    @Test
    void testSendNotificationMessage() {
        // 测试发送通知消息
        OrderMessage message = OrderMessage.builder()
                .orderId(1L)
                .orderNo("ORDER-2024-001")
                .userId(100L)
                .amount(99.99)
                .status("COMPLETED")
                .build();
        
        orderMessageProducer.sendNotificationMessage(message);
    }
}

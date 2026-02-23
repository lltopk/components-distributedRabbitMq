package com.distributed.rabbitmq.producer;

import com.distributed.rabbitmq.model.OrderMessage;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 订单消息生产者
 *
 * @author distributed
 */
@Component
public class OrderMessageProducer {
    
    private static final Logger logger = LoggerFactory.getLogger(OrderMessageProducer.class);
    
    @Resource
    private RabbitTemplate rabbitTemplate;
    
    /**
     * 发送订单创建消息
     *
     * @param message 订单消息
     */
    public void sendOrderCreateMessage(OrderMessage message) {
        String exchange = "order.exchange";
        String routingKey = "order.create";
        
        message.setMessageType("ORDER_CREATE");
        message.setCreateTime(LocalDateTime.now());
        
        logger.info("发送订单创建消息：exchange={}, routingKey={}, orderNo={}", 
                exchange, routingKey, message.getOrderNo());
        
        rabbitTemplate.convertAndSend(exchange, routingKey, message);
        
        logger.info("订单创建消息发送成功：orderNo={}", message.getOrderNo());
    }
    
    /**
     * 发送订单支付消息
     *
     * @param message 订单消息
     */
    public void sendOrderPayMessage(OrderMessage message) {
        String exchange = "order.exchange";
        String routingKey = "order.pay";
        
        message.setMessageType("ORDER_PAY");
        message.setCreateTime(LocalDateTime.now());
        
        logger.info("发送订单支付消息：exchange={}, routingKey={}, orderNo={}", 
                exchange, routingKey, message.getOrderNo());
        
        rabbitTemplate.convertAndSend(exchange, routingKey, message);
        
        logger.info("订单支付消息发送成功：orderNo={}", message.getOrderNo());
    }
    
    /**
     * 发送订单完成消息
     *
     * @param message 订单消息
     */
    public void sendOrderCompleteMessage(OrderMessage message) {
        String exchange = "order.exchange";
        String routingKey = "order.complete";
        
        message.setMessageType("ORDER_COMPLETE");
        message.setCreateTime(LocalDateTime.now());
        
        logger.info("发送订单完成消息：exchange={}, routingKey={}, orderNo={}", 
                exchange, routingKey, message.getOrderNo());
        
        rabbitTemplate.convertAndSend(exchange, routingKey, message);
        
        logger.info("订单完成消息发送成功：orderNo={}", message.getOrderNo());
    }
    
    /**
     * 发送库存扣减消息
     *
     * @param message 订单消息
     */
    public void sendInventoryDeductMessage(OrderMessage message) {
        String exchange = "inventory.exchange";
        String routingKey = "inventory.deduct";
        
        message.setMessageType("INVENTORY_DEDUCT");
        message.setCreateTime(LocalDateTime.now());
        
        logger.info("发送库存扣减消息：exchange={}, routingKey={}, orderNo={}", 
                exchange, routingKey, message.getOrderNo());
        
        rabbitTemplate.convertAndSend(exchange, routingKey, message);
        
        logger.info("库存扣减消息发送成功：orderNo={}", message.getOrderNo());
    }
    
    /**
     * 发送通知消息（广播到所有订阅队列）
     *
     * @param message 订单消息
     */
    public void sendNotificationMessage(OrderMessage message) {
        String exchange = "notification.exchange";
        String routingKey = ""; // Fanout 交换机忽略路由键
        
        message.setMessageType("NOTIFICATION");
        message.setCreateTime(LocalDateTime.now());
        
        logger.info("发送通知消息：exchange={}, orderNo={}", exchange, message.getOrderNo());
        
        rabbitTemplate.convertAndSend(exchange, routingKey, message);
        
        logger.info("通知消息发送成功：orderNo={}", message.getOrderNo());
    }
}

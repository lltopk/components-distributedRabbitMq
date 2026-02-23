package com.distributed.rabbitmq.consumer;

import com.distributed.rabbitmq.model.OrderMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * 通知消息消费者（邮件）
 *
 * @author distributed
 */
@Component
@RabbitListener(queues = "notification.email.queue")
public class NotificationEmailConsumer {
    
    private static final Logger logger = LoggerFactory.getLogger(NotificationEmailConsumer.class);
    
    /**
     * 消费邮件通知消息
     */
    @RabbitHandler
    public void handleMessage(OrderMessage message) {
        logger.info("收到邮件通知消息：orderId={}, orderNo={}, messageType={}", 
                message.getOrderId(), 
                message.getOrderNo(), 
                message.getMessageType());
        
        // 模拟发送邮件
        sendEmail(message);
        
        logger.info("邮件通知发送成功：{}", message.getOrderNo());
    }
    
    /**
     * 发送邮件
     */
    private void sendEmail(OrderMessage message) {
        // TODO: 实现发送邮件的具体逻辑
        // 例如：调用邮件服务、发送邮件模板等
        
        logger.info("发送邮件通知：orderNo={}, messageType={}", message.getOrderNo(), message.getMessageType());
        
        // 模拟邮件发送时间
        try {
            Thread.sleep(50);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

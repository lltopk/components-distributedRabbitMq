package com.distributed.rabbitmq.consumer;

import com.distributed.rabbitmq.model.OrderMessage;
import com.rabbitmq.client.Channel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 订单消息消费者
 *
 * @author distributed
 */
@Component
@RabbitListener(queues = "order.create.queue")
public class OrderCreateConsumer {
    
    private static final Logger logger = LoggerFactory.getLogger(OrderCreateConsumer.class);
    
    /**
     * 消费订单创建消息
     */
    @RabbitHandler
    public void handleMessage(OrderMessage message, Channel channel, Message amqpMessage) throws IOException {
        long deliveryTag = amqpMessage.getMessageProperties().getDeliveryTag();
        
        try {
            logger.info("收到订单创建消息：orderId={}, orderNo={}, userId={}, amount={}", 
                    message.getOrderId(), 
                    message.getOrderNo(), 
                    message.getUserId(), 
                    message.getAmount());
            
            // 模拟业务处理
            processOrderCreate(message);
            
            // 手动确认消息
            channel.basicAck(deliveryTag, false);
            logger.info("订单创建消息处理成功：{}", message.getOrderNo());
            
        } catch (Exception e) {
            logger.error("订单创建消息处理失败：{}", message.getOrderNo(), e);
            // 拒绝消息并重新入队
            channel.basicNack(deliveryTag, false, true);
        }
    }
    
    /**
     * 处理订单创建业务逻辑
     */
    private void processOrderCreate(OrderMessage message) {
        // TODO: 实现订单创建的具体业务逻辑
        // 例如：验证订单、扣减库存、创建订单记录等
        
        logger.info("处理订单创建业务：orderNo={}", message.getOrderNo());
        
        // 模拟业务处理时间
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

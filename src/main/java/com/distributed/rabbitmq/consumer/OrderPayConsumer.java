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
 * 订单支付消息消费者
 *
 * @author distributed
 */
@Component
@RabbitListener(queues = "order.pay.queue")
public class OrderPayConsumer {
    
    private static final Logger logger = LoggerFactory.getLogger(OrderPayConsumer.class);
    
    /**
     * 消费订单支付消息
     */
    @RabbitHandler
    public void handleMessage(OrderMessage message, Channel channel, Message amqpMessage) throws IOException {
        long deliveryTag = amqpMessage.getMessageProperties().getDeliveryTag();
        
        try {
            logger.info("收到订单支付消息：orderId={}, orderNo={}, amount={}", 
                    message.getOrderId(), 
                    message.getOrderNo(), 
                    message.getAmount());
            
            // 模拟业务处理
            processOrderPay(message);
            
            // 手动确认消息
            channel.basicAck(deliveryTag, false);
            logger.info("订单支付消息处理成功：{}", message.getOrderNo());
            
        } catch (Exception e) {
            logger.error("订单支付消息处理失败：{}", message.getOrderNo(), e);
            // 拒绝消息并重新入队
            channel.basicNack(deliveryTag, false, true);
        }
    }
    
    /**
     * 处理订单支付业务逻辑
     */
    private void processOrderPay(OrderMessage message) {
        // TODO: 实现订单支付的具体业务逻辑
        // 例如：调用支付接口、更新订单状态、发送支付成功通知等
        
        logger.info("处理订单支付业务：orderNo={}", message.getOrderNo());
        
        // 模拟业务处理时间
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

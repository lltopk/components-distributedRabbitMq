package com.distributed.rabbitmq.enums;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * RabbitMQ 配置枚举类
 * 
 * 在此集中定义所有交换机、队列和绑定关系
 * RabbitMQAutoRegisterProcessor 会读取此枚举并自动注册
 * 
 * @author distributed
 */
public enum RabbitMQConfigEnum {
    
    // ==================== 交换机定义 ====================
    
    /**
     * 订单交换机 - Topic 类型
     */
    ORDER_EXCHANGE(
            ExchangeConfig.builder()
                    .exchangeName("order.exchange")
                    .type("topic")
                    .durable(true)
                    .build(),
            null,
            null
    ),

    /**
     * 库存交换机 - Direct 类型
     */
    INVENTORY_EXCHANGE(
            ExchangeConfig.builder()
                    .exchangeName("inventory.exchange")
                    .type("direct")
                    .durable(true)
                    .build(),
            null,
            null
    ),

    /**
     * 通知交换机 - Fanout 类型（广播）
     */
    NOTIFICATION_EXCHANGE(
            ExchangeConfig.builder()
                    .exchangeName("notification.exchange")
                    .type("fanout")
                    .durable(true)
                    .build(),
            null,
            null
    ),
    
    // ==================== 队列定义 ====================
    
    /**
     * 订单创建队列
     */
    ORDER_CREATE_QUEUE(
            null,
            QueueConfig.builder()
                    .queueName("order.create.queue")
                    .durable(true)
                    .exclusive(false)
                    .autoDelete(false)
                    .build(),
            BindingConfig.builder()
                    .queueName("order.create.queue")
                    .exchangeName("order.exchange")
                    .routingKey("order.create")
                    .build()
    ),
    
    /**
     * 订单支付队列
     */
    ORDER_PAY_QUEUE(
            null,
            QueueConfig.builder()
                    .queueName("order.pay.queue")
                    .durable(true)
                    .exclusive(false)
                    .autoDelete(false)
                    .build(),
            BindingConfig.builder()
                    .queueName("order.pay.queue")
                    .exchangeName("order.exchange")
                    .routingKey("order.pay")
                    .build()
    ),
    
    /**
     * 订单完成队列
     */
    ORDER_COMPLETE_QUEUE(
            null,
            QueueConfig.builder()
                    .queueName("order.complete.queue")
                    .durable(true)
                    .exclusive(false)
                    .autoDelete(false)
                    .build(),
            BindingConfig.builder()
                    .queueName("order.complete.queue")
                    .exchangeName("order.exchange")
                    .routingKey("order.complete")
                    .build()
    ),
    
    /**
     * 库存扣减队列
     */
    INVENTORY_DEDUCT_QUEUE(
            null,
            QueueConfig.builder()
                    .queueName("inventory.deduct.queue")
                    .durable(true)
                    .exclusive(false)
                    .autoDelete(false)
                    .build(),
            BindingConfig.builder()
                    .queueName("inventory.deduct.queue")
                    .exchangeName("inventory.exchange")
                    .routingKey("inventory.deduct")
                    .build()
    ),
    
    /**
     * 邮件通知队列
     */
    NOTIFICATION_EMAIL_QUEUE(
            null,
            QueueConfig.builder()
                    .queueName("notification.email.queue")
                    .durable(true)
                    .exclusive(false)
                    .autoDelete(false)
                    .build(),
            BindingConfig.builder()
                    .queueName("notification.email.queue")
                    .exchangeName("notification.exchange")
                    .routingKey("")
                    .build()
    ),
    
    /**
     * 短信通知队列
     */
    NOTIFICATION_SMS_QUEUE(
            null,
            QueueConfig.builder()
                    .queueName("notification.sms.queue")
                    .durable(true)
                    .exclusive(false)
                    .autoDelete(false)
                    .build(),
            BindingConfig.builder()
                    .queueName("notification.sms.queue")
                    .exchangeName("notification.exchange")
                    .routingKey("")
                    .build()
    ),
    
    /**
     * 死信队列
     */
    DEAD_LETTER_QUEUE(
            null,
            QueueConfig.builder()
                    .queueName("dead.letter.queue")
                    .durable(true)
                    .exclusive(false)
                    .autoDelete(false)
                    .build(),
            null
    );
    
    /**
     * 交换机配置
     */
    private final ExchangeConfig exchangeConfig;
    
    /**
     * 队列配置
     */
    private final QueueConfig queueConfig;
    
    /**
     * 绑定配置
     */
    private final BindingConfig bindingConfig;
    
    RabbitMQConfigEnum(ExchangeConfig exchangeConfig, QueueConfig queueConfig, BindingConfig bindingConfig) {
        this.exchangeConfig = exchangeConfig;
        this.queueConfig = queueConfig;
        this.bindingConfig = bindingConfig;
    }
    
    /**
     * 获取所有交换机配置
     */
    public static List<ExchangeConfig> getAllExchangeConfigs() {
        return Arrays.stream(values())
                .map(RabbitMQConfigEnum::getExchangeConfig)
                .filter(config -> config != null)
                .toList();
    }
    
    /**
     * 获取所有队列配置
     */
    public static List<QueueConfig> getAllQueueConfigs() {
        return Arrays.stream(values())
                .map(RabbitMQConfigEnum::getQueueConfig)
                .filter(config -> config != null)
                .toList();
    }
    
    /**
     * 获取所有绑定配置
     */
    public static List<BindingConfig> getAllBindingConfigs() {
        return Arrays.stream(values())
                .map(RabbitMQConfigEnum::getBindingConfig)
                .filter(config -> config != null)
                .toList();
    }
    
    public ExchangeConfig getExchangeConfig() {
        return exchangeConfig;
    }
    
    public QueueConfig getQueueConfig() {
        return queueConfig;
    }
    
    public BindingConfig getBindingConfig() {
        return bindingConfig;
    }
}

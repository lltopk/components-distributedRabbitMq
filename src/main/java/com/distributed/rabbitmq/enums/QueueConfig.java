package com.distributed.rabbitmq.enums;

import lombok.Builder;
import lombok.Data;

/**
 * 队列配置
 */
@Data
@Builder
public class QueueConfig {
    
    /**
     * 队列名称
     */
    private String queueName;
    
    /**
     * 是否持久化
     */
    private boolean durable;
    
    /**
     * 是否独占
     */
    private boolean exclusive;
    
    /**
     * 是否自动删除
     */
    private boolean autoDelete;
    
    /**
     * 消息 TTL（毫秒）
     */
    private Long messageTtl;
    
    /**
     * 死信交换机
     */
    private String deadLetterExchange;
    
    /**
     * 死信路由键
     */
    private String deadLetterRoutingKey;
}

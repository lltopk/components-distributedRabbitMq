package com.distributed.rabbitmq.enums;

import lombok.Builder;
import lombok.Data;

/**
 * 绑定配置
 */
@Data
@Builder
public class BindingConfig {
    
    /**
     * 队列名称
     */
    private String queueName;
    
    /**
     * 交换机名称
     */
    private String exchangeName;
    
    /**
     * 路由键
     */
    private String routingKey;
}

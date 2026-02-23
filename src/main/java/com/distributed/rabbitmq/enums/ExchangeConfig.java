package com.distributed.rabbitmq.enums;

import lombok.Builder;
import lombok.Data;

/**
 * 交换机配置
 */
@Data
@Builder
public class ExchangeConfig {

    /**
     * 交换机名称
     */
    private String exchangeName;

    /**
     * 交换机类型 (direct, fanout, topic, headers)
     */
    private String type;

    /**
     * 是否持久化
     */
    private boolean durable;
    
    /**
     * 是否自动删除
     */
    private boolean autoDelete;
    
    /**
     * 是否仅内部使用
     */
    private boolean internal;
}

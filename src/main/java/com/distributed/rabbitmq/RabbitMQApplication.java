package com.distributed.rabbitmq;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 * Spring Boot 启动类
 * 
 * 基于 Spring Boot 和 RabbitMQ 的自动注册组件项目
 * 通过 BeanFactory 后置处理器和自定义枚举类实现自动注册交换机、队列等组件
 *
 * @author distributed
 */
@SpringBootApplication
public class RabbitMQApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(RabbitMQApplication.class, args);
        System.out.println("========================================");
        System.out.println("RabbitMQ 自动注册组件启动成功！");
        System.out.println("========================================");
    }
}

package com.distributed.rabbitmq.core;

import com.distributed.rabbitmq.enums.BindingConfig;
import com.distributed.rabbitmq.enums.ExchangeConfig;
import com.distributed.rabbitmq.enums.QueueConfig;
import com.distributed.rabbitmq.enums.RabbitMQConfigEnum;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * RabbitMQ 配置 Bean 注册器
 *
 * 使用 BeanFactoryPostProcessor 在 Spring 容器刷新阶段
 * 将交换机、队列和绑定关系注册为 Spring Bean
 *
 * @author distributed
 */
@Component
public class RabbitMQConfigRegistrar implements BeanFactoryPostProcessor {

    private static final Logger logger = LoggerFactory.getLogger(RabbitMQConfigRegistrar.class);

    private ConfigurableListableBeanFactory beanFactory;

    @Override
    public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) throws BeansException {
        this.beanFactory = beanFactory;
        
        logger.info("========================================");
        logger.info("开始执行 RabbitMQ 配置 Bean 注册...");
        logger.info("========================================");

        // 注册所有交换机 Bean
        registerExchangeBeans();

        // 注册所有队列 Bean
        registerQueueBeans();

        // 注册所有绑定 Bean
        registerBindingBeans();

        logger.info("========================================");
        logger.info("RabbitMQ 配置 Bean 注册完成!");
        logger.info("========================================");
    }

    /**
     * 注册所有交换机 Bean 到 Spring 容器
     */
    private void registerExchangeBeans() {
        logger.info("开始注册交换机 Bean...");

        for (ExchangeConfig config : RabbitMQConfigEnum.getAllExchangeConfigs()) {
            String exchangeName = config.getExchangeName();
            String beanName = exchangeName + "Exchange";

            // 检查 Bean 是否已存在
            if (beanFactory.containsBeanDefinition(beanName)) {
                logger.debug("交换机 Bean {} 已存在，跳过", beanName);
                continue;
            }

            org.springframework.amqp.core.Exchange exchange;

            switch (config.getType()) {
                case "fanout":
                    exchange = new FanoutExchange(
                            exchangeName,
                            config.isDurable(),
                            config.isAutoDelete()
                    );
                    break;
                case "topic":
                    exchange = new TopicExchange(
                            exchangeName,
                            config.isDurable(),
                            config.isAutoDelete()
                    );
                    break;
                case "direct":
                default:
                    exchange = new DirectExchange(
                            exchangeName,
                            config.isDurable(),
                            config.isAutoDelete()
                    );
                    break;
            }

            // 将交换机注册为 Spring Bean
            beanFactory.registerSingleton(beanName, exchange);
            logger.info("✓ 成功注册交换机 Bean：{} (类型：{})", beanName, config.getType());
        }
    }

    /**
     * 注册所有队列 Bean 到 Spring 容器
     */
    private void registerQueueBeans() {
        logger.info("开始注册队列 Bean...");

        for (QueueConfig config : RabbitMQConfigEnum.getAllQueueConfigs()) {
            String queueName = config.getQueueName();
            String beanName = queueName + "Queue";

            // 检查 Bean 是否已存在
            if (beanFactory.containsBeanDefinition(beanName)) {
                logger.debug("队列 Bean {} 已存在，跳过", beanName);
                continue;
            }

            Map<String, Object> arguments = new HashMap<>();

            // 设置死信队列参数
            if (config.getDeadLetterExchange() != null && !config.getDeadLetterExchange().isEmpty()) {
                arguments.put("x-dead-letter-exchange", config.getDeadLetterExchange());
                if (config.getDeadLetterRoutingKey() != null && !config.getDeadLetterRoutingKey().isEmpty()) {
                    arguments.put("x-dead-letter-routing-key", config.getDeadLetterRoutingKey());
                }
            }

            // 设置 TTL
            if (config.getMessageTtl() != null && config.getMessageTtl() > 0) {
                arguments.put("x-message-ttl", config.getMessageTtl());
            }

            Queue queue = new Queue(
                    queueName,
                    config.isDurable(),
                    config.isExclusive(),
                    config.isAutoDelete(),
                    arguments
            );

            // 将队列注册为 Spring Bean
            beanFactory.registerSingleton(beanName, queue);
            logger.info("✓ 成功注册队列 Bean：{}", beanName);
        }
    }

    /**
     * 注册所有绑定关系到 Spring 容器
     */
    private void registerBindingBeans() {
        logger.info("开始注册绑定 Bean...");

        for (BindingConfig config : RabbitMQConfigEnum.getAllBindingConfigs()) {
            String queueName = config.getQueueName();
            String exchangeName = config.getExchangeName();
            String routingKey = config.getRoutingKey();

            String queueBeanName = queueName + "Queue";
            String exchangeBeanName = exchangeName + "Exchange";
            String bindingBeanName = "binding_" + queueName + "_to_" + exchangeName;

            // 如果 routingKey 不为空，加入 bindingBeanName
            if (routingKey != null && !routingKey.isEmpty()) {
                bindingBeanName = bindingBeanName + "_" + routingKey.replace("*", "_star_").replace("#", "_sharp_");
            }

            // 检查 Bean 是否已存在
            if (beanFactory.containsBeanDefinition(bindingBeanName)) {
                logger.debug("绑定 Bean {} 已存在，跳过", bindingBeanName);
                continue;
            }

            // 获取队列和交换机 Bean
            Queue queue = beanFactory.getBean(queueBeanName, Queue.class);
            if (queue == null) {
                logger.warn("⚠ 队列 Bean {} 未找到，跳过绑定", queueBeanName);
                continue;
            }

            org.springframework.amqp.core.Exchange exchange = beanFactory.getBean(exchangeBeanName, org.springframework.amqp.core.Exchange.class);
            if (exchange == null) {
                logger.warn("⚠ 交换机 Bean {} 未找到，跳过绑定", exchangeBeanName);
                continue;
            }

            Binding binding;

            if (exchange instanceof DirectExchange) {
                binding = BindingBuilder.bind(queue).to((DirectExchange) exchange).with(routingKey);
            } else if (exchange instanceof FanoutExchange) {
                binding = BindingBuilder.bind(queue).to((FanoutExchange) exchange);
            } else if (exchange instanceof TopicExchange) {
                binding = BindingBuilder.bind(queue).to((TopicExchange) exchange).with(routingKey);
            } else {
                logger.warn("⚠ 不支持的交换机类型：{}", exchange.getClass());
                continue;
            }

            // 将绑定注册为 Spring Bean
            beanFactory.registerSingleton(bindingBeanName, binding);
            logger.info("✓ 成功注册绑定 Bean：{} (队列 {} -> 交换机 {})",
                    bindingBeanName, queueName, exchangeName);
        }
    }

    /**
     * 获取 Spring 容器中已注册的所有交换机 Bean 名称
     */
    public String[] getRegisteredExchangeBeanNames() {
        return beanFactory.getBeanNamesForType(org.springframework.amqp.core.Exchange.class);
    }

    /**
     * 获取 Spring 容器中已注册的所有队列 Bean 名称
     */
    public String[] getRegisteredQueueBeanNames() {
        return beanFactory.getBeanNamesForType(Queue.class);
    }

    /**
     * 获取 Spring 容器中已注册的所有绑定 Bean 名称
     */
    public String[] getRegisteredBindingBeanNames() {
        return beanFactory.getBeanNamesForType(Binding.class);
    }

    /**
     * 根据名称获取交换机 Bean
     */
    public org.springframework.amqp.core.Exchange getExchange(String exchangeName) {
        String beanName = exchangeName + "Exchange";
        return beanFactory.containsBean(beanName) ? beanFactory.getBean(beanName, org.springframework.amqp.core.Exchange.class) : null;
    }

    /**
     * 根据名称获取队列 Bean
     */
    public Queue getQueue(String queueName) {
        String beanName = queueName + "Queue";
        return beanFactory.containsBean(beanName) ? beanFactory.getBean(beanName, Queue.class) : null;
    }

    /**
     * RabbitMQ Bean 初始化器
     * 在所有 Bean 初始化完成后，声明到 RabbitMQ 服务器
     */
    @Component
    public static class RabbitMQBeanInitializer implements CommandLineRunner {

        private final RabbitMQConfigRegistrar registrar;
        private final RabbitAdmin rabbitAdmin;

        public RabbitMQBeanInitializer(RabbitMQConfigRegistrar registrar, RabbitAdmin rabbitAdmin) {
            this.registrar = registrar;
            this.rabbitAdmin = rabbitAdmin;
        }

        @Override
        public void run(String... args) throws Exception {
            logger.info("开始声明 RabbitMQ Bean 到 RabbitMQ 服务器...");

            // 声明所有交换机到 RabbitMQ
            for (String beanName : registrar.getRegisteredExchangeBeanNames()) {
                try {
                    org.springframework.amqp.core.Exchange exchange = registrar.getExchange(
                            beanName.replace("Exchange", ""));
                    if (exchange != null) {
                        rabbitAdmin.declareExchange(exchange);
                    }
                } catch (Exception e) {
                    logger.error("声明交换机 {} 失败：{}", beanName, e.getMessage());
                }
            }

            // 声明所有队列到 RabbitMQ
            for (String beanName : registrar.getRegisteredQueueBeanNames()) {
                try {
                    Queue queue = registrar.getQueue(beanName.replace("Queue", ""));
                    if (queue != null) {
                        rabbitAdmin.declareQueue(queue);
                    }
                } catch (Exception e) {
                    logger.error("声明队列 {} 失败：{}", beanName, e.getMessage());
                }
            }

            // 声明所有绑定到 RabbitMQ
            for (String beanName : registrar.getRegisteredBindingBeanNames()) {
                try {
                    Binding binding = (Binding) beanFactory.getBean(beanName);
                    if (binding != null) {
                        rabbitAdmin.declareBinding(binding);
                    }
                } catch (Exception e) {
                    logger.error("声明绑定 {} 失败：{}", beanName, e.getMessage());
                }
            }

            logger.info("RabbitMQ Bean 声明完成!");
            logger.info("已注册交换机 Bean 数量：{}", registrar.getRegisteredExchangeBeanNames().length);
            logger.info("已注册队列 Bean 数量：{}", registrar.getRegisteredQueueBeanNames().length);
            logger.info("已注册绑定 Bean 数量：{}", registrar.getRegisteredBindingBeanNames().length);
        }

        private ConfigurableListableBeanFactory beanFactory;

        public void setBeanFactory(ConfigurableListableBeanFactory beanFactory) throws BeansException {
            this.beanFactory = beanFactory;
        }
    }
}

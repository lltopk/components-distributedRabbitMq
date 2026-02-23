# Components Distributed RabbitMQ

基于 **Spring Boot** 和 **RabbitMQ** 的自动注册组件项目。

通过 **单个枚举类** 定义所有 RabbitMQ 配置（交换机、队列、绑定关系），由 `RabbitMQConfigRegistrar` 自动读取并注册为 Spring Bean，无需手动配置。

## 功能特性

- ✅ **零注解**：不需要任何自定义注解，只需在一个枚举类中配置
- ✅ **自动注册**：启动时自动注册所有交换机、队列和绑定关系
- ✅ **集中管理**：所有 RabbitMQ 配置集中在一个枚举类中
- ✅ **类型安全**：使用枚举和配置类，避免硬编码字符串
- ✅ **支持多种交换机类型**：Direct、Fanout、Topic
- ✅ **Java 8 时间支持**：内置 `LocalDateTime` 等日期时间类型的序列化支持

## 项目结构

```
components-distributedRabbitMq/
├── src/main/java/com/distributed/rabbitmq/
│   ├── config/
│   │   └── RabbitMQConfig.java              # RabbitMQ 基础配置 (含 JSON 序列化配置)
│   ├── consumer/
│   │   ├── OrderCreateConsumer.java         # 订单创建消费者
│   │   ├── OrderPayConsumer.java            # 订单支付消费者
│   │   └── NotificationEmailConsumer.java   # 邮件通知消费者
│   ├── controller/
│   │   └── TestController.java              # 测试接口
│   ├── core/
│   │   └── RabbitMQConfigRegistrar.java     # 自动注册器 (实现 BeanFactoryPostProcessor)
│   ├── enums/
│   │   ├── ExchangeConfig.java              # 交换机配置类
│   │   ├── QueueConfig.java                 # 队列配置类
│   │   ├── BindingConfig.java               # 绑定配置类
│   │   └── RabbitMQConfigEnum.java          # 【核心】RabbitMQ 配置枚举类
│   ├── model/
│   │   └── OrderMessage.java                # 消息模型
│   ├── producer/
│   │   └── OrderMessageProducer.java        # 消息生产者
│   └── RabbitMQApplication.java             # 启动类
├── src/main/resources/
│   └── application.yml                      # 配置文件
└── pom.xml
```

## 快速开始

### 1. 环境要求

- JDK 17+
- Maven 3.6+
- RabbitMQ 3.x+

### 2. 启动 RabbitMQ

```bash
docker run -d --name rabbitmq \
  -p 5672:5672 \
  -p 15672:15672 \
  -e RABBITMQ_DEFAULT_USER=guest \
  -e RABBITMQ_DEFAULT_PASS=guest \
  rabbitmq:3-management
```

### 3. 配置连接信息

编辑 `src/main/resources/application.yml`：

```yaml
spring:
  rabbitmq:
    host: localhost
    port: 5672
    username: guest
    password: guest
```

### 4. 运行项目

```bash
mvn spring-boot:run
```

启动日志中会显示：
```
========================================
开始执行 RabbitMQ 配置 Bean 注册...
========================================
开始注册交换机 Bean...
✓ 成功注册交换机 Bean：order.exchangeExchange (类型：topic)
✓ 成功注册交换机 Bean：inventory.exchangeExchange (类型：direct)
✓ 成功注册交换机 Bean：notification.exchangeExchange (类型：fanout)
开始注册队列 Bean...
✓ 成功注册队列 Bean：order.create.queueQueue
✓ 成功注册队列 Bean：order.pay.queueQueue
...
开始注册绑定 Bean...
✓ 成功注册绑定 Bean：binding_order.create.queue_to_order.exchange_order.create (队列 order.create.queue -> 交换机 order.exchange)
...
========================================
RabbitMQ 配置 Bean 注册完成!
========================================
```

### 5. 测试消息发送

```bash
# 发送订单创建消息
curl -X POST http://localhost:8080/api/test/order/create \
  -H "Content-Type: application/json" \
  -d '{"orderId":1,"orderNo":"ORDER-2024-001","userId":100,"amount":99.99}'

# 发送订单支付消息
curl -X POST http://localhost:8080/api/test/order/pay \
  -H "Content-Type: application/json" \
  -d '{"orderId":1,"orderNo":"ORDER-2024-001","userId":100,"amount":99.99}'

# 发送通知消息
curl -X POST http://localhost:8080/api/test/notification/send \
  -H "Content-Type: application/json" \
  -d '{"orderId":1,"orderNo":"ORDER-2024-001","userId":100}'
```

## 如何添加新的 RabbitMQ 配置

只需在 `RabbitMQConfigEnum.java` 中添加新的枚举项即可！

### 示例：添加新的交换机和队列

```java
public enum RabbitMQConfigEnum {

    // 1. 定义新交换机
    USER_EXCHANGE(
            ExchangeConfig.builder()
                    .exchangeName("user.exchange")
                    .type("topic")
                    .durable(true)
                    .build(),
            null,
            null
    ),
    
    // 2. 定义新队列并绑定到交换机
    USER_REGISTER_QUEUE(
            null,
            QueueConfig.builder()
                    .queueName("user.register.queue")
                    .durable(true)
                    .exclusive(false)
                    .autoDelete(false)
                    .build(),
            BindingConfig.builder()
                    .queueName("user.register.queue")
                    .exchangeName("user.exchange")
                    .routingKey("user.register")
                    .build()
    ),
    
    // ... 其他配置
}
```

### 然后创建消费者

```java
@Component
@RabbitListener(queues = "user.register.queue")
public class UserRegisterConsumer {

    private static final Logger logger = LoggerFactory.getLogger(UserRegisterConsumer.class);

    @RabbitHandler
    public void handleMessage(OrderMessage message, Channel channel, Message amqpMessage) throws IOException {
        long deliveryTag = amqpMessage.getMessageProperties().getDeliveryTag();
        try {
            logger.info("收到用户注册消息：{}", message);
            // 业务处理
            channel.basicAck(deliveryTag, false);
        } catch (Exception e) {
            logger.error("消息处理失败", e);
            channel.basicNack(deliveryTag, false, true);
        }
    }
}
```

### 创建生产者

```java
@Component
public class UserProducer {
    
    @Resource
    private RabbitTemplate rabbitTemplate;
    
    public void sendRegisterMessage(OrderMessage message) {
        rabbitTemplate.convertAndSend("user.exchange", "user.register", message);
    }
}
```

## 配置类说明

### ExchangeConfig（交换机配置）

| 字段 | 类型 | 说明 |
|------|------|------|
| exchangeName | String | 交换机名称 |
| type | String | 交换机类型 (direct/fanout/topic) |
| durable | boolean | 是否持久化 |
| autoDelete | boolean | 是否自动删除 |

### QueueConfig（队列配置）

| 字段 | 类型 | 说明 |
|------|------|------|
| queueName | String | 队列名称 |
| durable | boolean | 是否持久化 |
| exclusive | boolean | 是否独占 |
| autoDelete | boolean | 是否自动删除 |
| messageTtl | Long | 消息 TTL(毫秒) |
| deadLetterExchange | String | 死信交换机 |
| deadLetterRoutingKey | String | 死信路由键 |

### BindingConfig（绑定配置）

| 字段 | 类型 | 说明 |
|------|------|------|
| queueName | String | 队列名称 |
| exchangeName | String | 交换机名称 |
| routingKey | String | 路由键 |

## 核心原理

1. **RabbitMQConfigEnum**：枚举类中定义所有交换机、队列和绑定配置
2. **RabbitMQConfigRegistrar**：实现 `BeanFactoryPostProcessor` 接口，在 Spring 容器刷新阶段注册 Bean
3. **自动注册流程**：
   - 读取 `RabbitMQConfigEnum.getAllExchangeConfigs()` 注册所有交换机为 Spring Bean
   - 读取 `RabbitMQConfigEnum.getAllQueueConfigs()` 注册所有队列为 Spring Bean
   - 读取 `RabbitMQConfigEnum.getAllBindingConfigs()` 注册所有绑定为 Spring Bean
4. **RabbitAdmin 声明**：通过 `CommandLineRunner` 在容器启动完成后将 Bean 声明到 RabbitMQ 服务器
5. **Spring 容器管理**：所有交换机、队列、绑定都注册到 Spring 容器，可通过 Bean 名称获取

## 注意事项

1. **枚举项命名**：交换机配置以 `_EXCHANGE` 结尾，队列配置以 `_QUEUE` 结尾（约定俗成）
2. **配置顺序**：处理器会先注册交换机，再注册队列，最后注册绑定
3. **Fanout 交换机**：路由键可以设置为空字符串
4. **死信队列**：如需配置死信队列，先定义死信队列，再在其他队列配置中指定
5. **LocalDateTime 序列化支持**：
   - 项目已内置 `jackson-datatype-jsr310` 依赖，支持 Java 8 日期时间类型
   - `RabbitMQConfig.java` 中配置了 `JavaTimeModule` 到 `ObjectMapper`
   - 消息模型中的 `LocalDateTime` 字段会自动序列化为 ISO-8601 格式（如：`"2024-01-15T10:30:00.000+00:00"`）

### 示例：使用 LocalDateTime 的消息模型

```java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long orderId;
    private String orderNo;
    private Long userId;
    private Double amount;
    
    // LocalDateTime 字段会自动序列化/反序列化
    private LocalDateTime createTime;
}
```

## 许可证

MIT License

//package com.ecommerce.order.config;
//
//import org.springframework.amqp.core.*;
//import org.springframework.amqp.rabbit.connection.ConnectionFactory;
//import org.springframework.amqp.rabbit.core.RabbitAdmin;
//import org.springframework.amqp.rabbit.core.RabbitTemplate;
//import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
//import org.springframework.amqp.support.converter.MessageConverter;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
//@Configuration
//public class RabbitMQConfiguration {
//
//    @Value("${rabbitmq.queue.name}")
//    private String queueName;
//
//    @Value("${rabbitmq.exchange.name}")
//    private String exchangeName;
//
//    @Value("${rabbitmq.routing.key}")
//    private String routingKey;
//
//    // 1. Declare the Queue
//    @Bean
//    public Queue orderQueue() {
//        return new Queue(queueName, true);
//    }
//
//    // 2. Declare the Exchange
//    @Bean
//    public TopicExchange orderExchange() {
//        return new TopicExchange(exchangeName);
//    }
//
//    // 3. Bind the Queue to the Exchange with the Routing Key
//    @Bean
//    public Binding orderBinding(Queue orderQueue, TopicExchange orderExchange) {
//        return BindingBuilder
//                .bind(orderQueue)
//                .to(orderExchange)
//                .with(routingKey);
//    }
//
//    // 4. Configure JSON Message Converter
//    @Bean
//    public MessageConverter jsonMessageConverter() {
//        return new JacksonJsonMessageConverter();
//    }
//
//    // 5. Configure RabbitTemplate
//    @Bean
//    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
//        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
//        rabbitTemplate.setMessageConverter(jsonMessageConverter());
//        return rabbitTemplate;
//    }
//
//    // 6. AmqpAdmin Bean (Manages exchanges, queues, and bindings automatically)
//    @Bean
//    public AmqpAdmin amqpAdmin(ConnectionFactory connectionFactory) {
//        RabbitAdmin rabbitAdmin = new RabbitAdmin(connectionFactory);
//        rabbitAdmin.setAutoStartup(true);
//        return rabbitAdmin;
//    }
//}
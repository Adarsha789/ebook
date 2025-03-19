package com.bookrentalsystem.bks.rabbitmqimpl;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.CustomExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Value("${rabbit.queue-1.name}")
    private String emailQueue;
    @Value("${rabbit.queue-1.exchange}")
    private String emailExchange;
    @Value("${rabbit.queue-1.route}")
    private String emailRoute;

    @Bean
    public Queue emailQueue() {
        return new Queue(emailQueue);
    }

    @Bean
    public CustomExchange emailExchange() {
        return new CustomExchange(emailExchange, "direct", true, false);
    }

    @Bean
    public Binding emailBinding(@Qualifier("emailQueue") Queue queue,
                                      @Qualifier("emailExchange") CustomExchange exchange) {
        return BindingBuilder.bind(queue)
                .to(exchange)
                .with(emailRoute)
                .noargs();
    }

}

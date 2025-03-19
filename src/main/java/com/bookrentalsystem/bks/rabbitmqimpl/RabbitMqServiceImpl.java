package com.bookrentalsystem.bks.rabbitmqimpl;

import jakarta.annotation.Resource;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class RabbitMqServiceImpl implements RabbitMQService{
    @Resource( name = "rabbitTemplate" )
    private RabbitTemplate rabbitTemplate;

    @Value("${rabbit.queue-1.exchange}")
    private String emailExchange;
    @Value("${rabbit.queue-1.route}")
    private String emailRoute;


    @Override
    public void sendEmail() {
        rabbitTemplate.convertAndSend(emailExchange,emailRoute,Object.class);  //ToDo add the actual message you want to send
    }
}

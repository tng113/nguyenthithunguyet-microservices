package com.example.employeeservice.config;

import com.example.employeeservice.dto.AppointmentBookedEvent;
import com.example.employeeservice.dto.AppointmentCancelledEvent;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.DefaultClassMapper;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
public class RabbitMQConfig {

    public static final String APPOINTMENT_EXCHANGE = "wellnest.appointment.events";
    public static final String APPOINTMENT_CREATED_QUEUE = "appointment.created.employee.queue";
    public static final String APPOINTMENT_CREATED_ROUTING_KEY = "appointment.created";
    public static final String APPOINTMENT_CANCELLED_QUEUE = "appointment.cancelled.employee.queue";
    public static final String APPOINTMENT_CANCELLED_ROUTING_KEY = "appointment.cancelled";
    public static final String APPOINTMENT_DEAD_LETTER_QUEUE = "appointment.created.dead-letter.queue";
    public static final String APPOINTMENT_DEAD_LETTER_ROUTING_KEY = "appointment.created.dead-letter";

    @Bean
    public TopicExchange appointmentExchange() {
        return new TopicExchange(APPOINTMENT_EXCHANGE, true, false);
    }

    @Bean
    public Queue appointmentCreatedQueue() {
        return QueueBuilder.durable(APPOINTMENT_CREATED_QUEUE)
                .deadLetterExchange(APPOINTMENT_EXCHANGE)
                .deadLetterRoutingKey(APPOINTMENT_DEAD_LETTER_ROUTING_KEY)
                .build();
    }

    @Bean
    public Binding appointmentCreatedBinding(
            @Qualifier("appointmentCreatedQueue") Queue appointmentCreatedQueue,
            TopicExchange appointmentExchange) {
        return BindingBuilder.bind(appointmentCreatedQueue)
                .to(appointmentExchange)
                .with(APPOINTMENT_CREATED_ROUTING_KEY);
    }

    @Bean
    public Queue appointmentCancelledQueue() {
        return QueueBuilder.durable(APPOINTMENT_CANCELLED_QUEUE)
                .deadLetterExchange(APPOINTMENT_EXCHANGE)
                .deadLetterRoutingKey(APPOINTMENT_DEAD_LETTER_ROUTING_KEY)
                .build();
    }

    @Bean
    public Binding appointmentCancelledBinding(
            @Qualifier("appointmentCancelledQueue") Queue appointmentCancelledQueue,
            TopicExchange appointmentExchange) {
        return BindingBuilder.bind(appointmentCancelledQueue)
                .to(appointmentExchange)
                .with(APPOINTMENT_CANCELLED_ROUTING_KEY);
    }

    @Bean
    public Queue appointmentDeadLetterQueue() {
        return QueueBuilder.durable(APPOINTMENT_DEAD_LETTER_QUEUE).build();
    }

    @Bean
    public Binding appointmentDeadLetterBinding(
            @Qualifier("appointmentDeadLetterQueue") Queue appointmentDeadLetterQueue,
            TopicExchange appointmentExchange) {
        return BindingBuilder.bind(appointmentDeadLetterQueue)
                .to(appointmentExchange)
                .with(APPOINTMENT_DEAD_LETTER_ROUTING_KEY);
    }

    @Bean
    public MessageConverter rabbitMessageConverter() {
        DefaultClassMapper classMapper = new DefaultClassMapper();
        classMapper.setIdClassMapping(Map.of(
                "appointmentBookedEvent", AppointmentBookedEvent.class,
                "appointmentCancelledEvent", AppointmentCancelledEvent.class
        ));

        JacksonJsonMessageConverter converter = new JacksonJsonMessageConverter();
        converter.setClassMapper(classMapper);
        return converter;
    }
}

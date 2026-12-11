package com.example.billingservice.config;

import com.example.billingservice.dto.ClinicNotificationEvent;
import com.example.billingservice.dto.MedicalRecordCreatedEvent;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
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
    public static final String MEDICAL_RECORD_CREATED_BILLING_QUEUE = "medical.record.created.billing.queue";
    public static final String MEDICAL_RECORD_CREATED_ROUTING_KEY = "medical.record.created";
    public static final String APPOINTMENT_DEAD_LETTER_QUEUE = "appointment.created.dead-letter.queue";
    public static final String APPOINTMENT_DEAD_LETTER_ROUTING_KEY = "appointment.created.dead-letter";

    @Bean
    public TopicExchange appointmentExchange() {
        return new TopicExchange(APPOINTMENT_EXCHANGE, true, false);
    }

    @Bean
    public Queue medicalRecordCreatedBillingQueue() {
        return QueueBuilder.durable(MEDICAL_RECORD_CREATED_BILLING_QUEUE)
                .deadLetterExchange(APPOINTMENT_EXCHANGE)
                .deadLetterRoutingKey(APPOINTMENT_DEAD_LETTER_ROUTING_KEY)
                .build();
    }

    @Bean
    public Binding medicalRecordCreatedBillingBinding(
            @Qualifier("medicalRecordCreatedBillingQueue") Queue medicalRecordCreatedBillingQueue,
            TopicExchange appointmentExchange) {
        return BindingBuilder.bind(medicalRecordCreatedBillingQueue)
                .to(appointmentExchange)
                .with(MEDICAL_RECORD_CREATED_ROUTING_KEY);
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
                "medicalRecordCreatedEvent", MedicalRecordCreatedEvent.class,
                "clinicNotificationEvent", ClinicNotificationEvent.class
        ));

        JacksonJsonMessageConverter converter = new JacksonJsonMessageConverter();
        converter.setClassMapper(classMapper);
        return converter;
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory,
                                         MessageConverter rabbitMessageConverter) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(rabbitMessageConverter);
        return rabbitTemplate;
    }
}

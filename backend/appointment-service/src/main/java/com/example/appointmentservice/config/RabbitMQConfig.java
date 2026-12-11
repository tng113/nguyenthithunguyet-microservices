package com.example.appointmentservice.config;

import com.example.appointmentservice.dto.AppointmentBookedEvent;
import com.example.appointmentservice.dto.AppointmentCancelledEvent;
import com.example.appointmentservice.dto.ClinicNotificationEvent;
import com.example.appointmentservice.dto.MedicalRecordCreatedEvent;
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

    public static final String EMAIL_QUEUE = "email.queue";
    public static final String APPOINTMENT_EXCHANGE = "wellnest.appointment.events";
    public static final String APPOINTMENT_CREATED_QUEUE = "appointment.created.employee.queue";
    public static final String APPOINTMENT_CREATED_ROUTING_KEY = "appointment.created";
    public static final String APPOINTMENT_CANCELLED_QUEUE = "appointment.cancelled.employee.queue";
    public static final String APPOINTMENT_CANCELLED_ROUTING_KEY = "appointment.cancelled";
    public static final String MEDICAL_RECORD_CREATED_APPOINTMENT_QUEUE = "medical.record.created.appointment.queue";
    public static final String MEDICAL_RECORD_CREATED_ROUTING_KEY = "medical.record.created";
    public static final String CLINIC_NOTIFICATION_QUEUE = "clinic.notification.queue";
    public static final String CLINIC_NOTIFICATION_PATTERN = "clinic.notification.*";
    public static final String APPOINTMENT_DEAD_LETTER_QUEUE = "appointment.created.dead-letter.queue";
    public static final String APPOINTMENT_DEAD_LETTER_ROUTING_KEY = "appointment.created.dead-letter";

    @Bean
    public Queue emailQueue() {
        return QueueBuilder.durable(EMAIL_QUEUE).build();
    }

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
    public Queue medicalRecordCreatedAppointmentQueue() {
        return QueueBuilder.durable(MEDICAL_RECORD_CREATED_APPOINTMENT_QUEUE)
                .deadLetterExchange(APPOINTMENT_EXCHANGE)
                .deadLetterRoutingKey(APPOINTMENT_DEAD_LETTER_ROUTING_KEY)
                .build();
    }

    @Bean
    public Binding medicalRecordCreatedAppointmentBinding(
            @Qualifier("medicalRecordCreatedAppointmentQueue") Queue medicalRecordCreatedAppointmentQueue,
            TopicExchange appointmentExchange) {
        return BindingBuilder.bind(medicalRecordCreatedAppointmentQueue)
                .to(appointmentExchange)
                .with(MEDICAL_RECORD_CREATED_ROUTING_KEY);
    }

    @Bean
    public Queue clinicNotificationQueue() {
        return QueueBuilder.durable(CLINIC_NOTIFICATION_QUEUE)
                .deadLetterExchange(APPOINTMENT_EXCHANGE)
                .deadLetterRoutingKey(APPOINTMENT_DEAD_LETTER_ROUTING_KEY)
                .build();
    }

    @Bean
    public Binding clinicNotificationBinding(
            @Qualifier("clinicNotificationQueue") Queue clinicNotificationQueue,
            TopicExchange appointmentExchange) {
        return BindingBuilder.bind(clinicNotificationQueue)
                .to(appointmentExchange)
                .with(CLINIC_NOTIFICATION_PATTERN);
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
                "appointmentCancelledEvent", AppointmentCancelledEvent.class,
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

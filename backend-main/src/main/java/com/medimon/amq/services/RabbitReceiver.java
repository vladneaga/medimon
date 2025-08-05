package com.medimon.amq.services;

import com.medimon.entity.VitalParameterMessage;
import com.medimon.repository.AccountRepository;
import com.medimon.repository.VitalParameterMessageRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

/**
 * Service class for handling incoming messages from RabbitMQ.
 * This class contains methods annotated with {@code @RabbitListener} to listen to various queues for different types
 * of vital parameter messages.
 * When receiving a message, it validates the sender, forwards the data to WebSocket
 * topics, and saves the message to the database.
 */
@Service
public class RabbitReceiver {
    private static final Logger logger = LoggerFactory.getLogger(RabbitReceiver.class);

    private final SimpMessagingTemplate webSocketMessagingTemplate;
    private final AccountRepository accountRepository;
    private final VitalParameterMessageRepository vitalParameterMessageRepository;

    private RabbitReceiver(
            @Autowired SimpMessagingTemplate webSocketMessagingTemplate,
            AccountRepository accountRepository,
            VitalParameterMessageRepository vitalParameterMessageRepository) {
        this.webSocketMessagingTemplate = webSocketMessagingTemplate;
        this.accountRepository = accountRepository;
        this.vitalParameterMessageRepository = vitalParameterMessageRepository;
    }

    /**
     * Listens to the "topic.temperature" queue for temperature messages.
     * If the client exists, the temperature message is forwarded to
     * the appropriate WebSocket topic and saved in the database.
     *
     * @param message the temperature {@link VitalParameterMessage} received from RabbitMQ
     */
    @RabbitListener(
            bindings =
            @QueueBinding(
                    value = @Queue(value = "topic.temperature", durable = "true"),
                    exchange = @Exchange(value = "vitals.topic.measurements", type = ExchangeTypes.TOPIC),
                    key = "topic.temperature"))
    public void receiveTemp(VitalParameterMessage message) {
        logger.info("Received temperature message: {}", message);
        if (accountRepository.findByUsername(message.getClientId()).isPresent()) {
            webSocketMessagingTemplate.convertAndSend("/topic/temperature/" + message.getClientId(), message);
            vitalParameterMessageRepository.save(message);
            logger.debug("Temperature message processed and saved for client: {}", message.getClientId());
        } else {
            logger.warn("Temperature message received for unknown client: {}", message.getClientId());
        }
    }

    /**
     * Listens to the "topic.spo" queue for SPO2 messages.
     * If the client exists, the message is sent to the corresponding WebSocket topic and saved in the database.
     *
     * @param message the SPO2 {@link VitalParameterMessage} received from RabbitMQ
     */
    @RabbitListener(
            bindings =
            @QueueBinding(
                    value = @Queue(value = "topic.spo", durable = "true"),
                    exchange = @Exchange(value = "vitals.topic.measurements", type = ExchangeTypes.TOPIC),
                    key = "topic.spo"))
    public void receiveSpo(VitalParameterMessage message) {
        logger.info("Received SPO2 message: {}", message);
        if (accountRepository.findByUsername(message.getClientId()).isPresent()) {
            webSocketMessagingTemplate.convertAndSend("/topic/spo/" + message.getClientId(), message);
            vitalParameterMessageRepository.save(message);
            logger.debug("SPO2 message processed and saved for client: {}", message.getClientId());
        } else {
            logger.warn("SPO2 message received for unknown client: {}", message.getClientId());
        }
    }

    /**
     * Listens to the "topic.ecg" queue for ECG messages.
     * If the client exists, the ECG message is forwarded to the corresponding WebSocket topic.
     *
     * @param message the ECG {@link VitalParameterMessage} received from RabbitMQ
     */
    @RabbitListener(
            bindings =
            @QueueBinding(
                    value = @Queue(value = "topic.ecg", durable = "true"),
                    exchange = @Exchange(value = "vitals.topic.measurements", type = ExchangeTypes.TOPIC),
                    key = "topic.ecg"))
    public void receiveEcg(VitalParameterMessage message) {
        logger.info("Received ECG batch [{} values] for {}",
                message.getEcgValues().size(), message.getClientId());
        if (accountRepository.findByUsername(message.getClientId()).isPresent()) {
            webSocketMessagingTemplate.convertAndSend("/topic/ecg/" + message.getClientId(), message);
            vitalParameterMessageRepository.save(message);
            logger.debug("ECG message processed and saved for client: {}", message.getClientId());
        } else {
            logger.warn("ECG message received for unknown client: {}", message.getClientId());
        }
    }

    /**
     * Listens to the "topic.pulse" queue for pulse messages.
     * If the client exists, the pulse message is forwarded to both the SPO2 and pulse WebSocket topics.
     *
     * @param message the pulse {@link VitalParameterMessage} received from RabbitMQ
     */
    @RabbitListener(
            bindings =
            @QueueBinding(
                    value = @Queue(value = "topic.pulse", durable = "true"),
                    exchange = @Exchange(value = "vitals.topic.measurements", type = ExchangeTypes.TOPIC),
                    key = "topic.pulse"))
    public void receivePulse(VitalParameterMessage message) {
        logger.info("Received pulse message: {}", message);
        if (accountRepository.findByUsername(message.getClientId()).isPresent()) {
            webSocketMessagingTemplate.convertAndSend("/topic/pulse/" + message.getClientId(), message);
            vitalParameterMessageRepository.save(message);
            logger.debug("Pulse message processed and saved for client: {}", message.getClientId());
        } else {
            logger.warn("Pulse message received for unknown client: {}", message.getClientId());
        }
    }
}

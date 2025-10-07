package com.example.mensageria.consumer;

import com.example.mensageria.model.OrderCreatedMessage;
import com.example.mensageria.config.RabbitConfig;
import com.rabbitmq.client.Channel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

@Component
public class OrderConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderConsumer.class);

    @RabbitListener(queues = RabbitConfig.QUEUE_NAME, containerFactory = "rabbitListenerContainerFactory")
    public void processOrderCreated(OrderCreatedMessage message,
                                    Channel channel,
                                    @Header(AmqpHeaders.DELIVERY_TAG) long tag) {
        try {
            log.info("Processing message: {}", message);
            // Simulação de lógica de negócio (ex: atualizar estoque, enviar email, etc.)
            channel.basicAck(tag, false); // confirma processamento
        } catch (Exception ex) {
            log.error("Erro ao processar mensagem: {}", ex.getMessage());
            boolean requeue = false; // define se a mensagem deve voltar à fila
            try {
                channel.basicNack(tag, false, requeue);
            } catch (Exception e) {
                log.error("Erro no NACK: {}", e.getMessage());
            }
        }
    }
}

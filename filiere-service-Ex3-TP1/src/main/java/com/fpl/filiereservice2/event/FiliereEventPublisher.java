package com.fpl.filiereservice2.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import tools.jackson.databind.json.JsonMapper;

@Component
public class FiliereEventPublisher {

    private static final Logger log =
            LoggerFactory.getLogger(FiliereEventPublisher.class);

    public static final String TOPIC = "faculte.filieres.v1";

    private final KafkaTemplate<String, String> kafka;
    private final JsonMapper json;

    public FiliereEventPublisher(
            KafkaTemplate<String, String> kafka,
            JsonMapper json
    ) {
        this.kafka = kafka;
        this.json = json;
    }

    @TransactionalEventListener(
            phase = TransactionPhase.AFTER_COMMIT
    )
    public void publish(FiliereEvent event) {

        try {
            String message = json.writeValueAsString(event);

            kafka.send(
                    TOPIC,
                    event.id().toString(),
                    message
            ).whenComplete((result, error) -> {

                if (error == null) {
                    log.info(
                            "Kafka : {} id={}",
                            event.type(),
                            event.id()
                    );
                } else {
                    log.error(
                            "Publication Kafka echouee",
                            error
                    );
                }
            });

        } catch (Exception ex) {
            log.error(
                    "Serialisation de l'evenement impossible",
                    ex
            );
        }
    }
}
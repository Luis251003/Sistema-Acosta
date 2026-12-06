package com.upc.acosta.app.config;

import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.MessagingErrorCode;
import com.google.firebase.messaging.Notification;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
        classes = FirebaseConfig.class,
        properties = "firebase.credentials-path=secrets/firebase-service-account.json"
)
class FirebaseConfigTest {

    @Autowired
    private FirebaseMessaging firebaseMessaging;

    @Test
    void credencialesValidas() throws Exception {
        Message msg = Message.builder()
                .setTopic("prueba")
                .setNotification(Notification.builder()
                        .setTitle("Prueba")
                        .setBody("Hola")
                        .build())
                .build();

        String respuesta = firebaseMessaging.send(msg, true); // true = dryRun

        assertNotNull(respuesta);
        System.out.println("Respuesta de Firebase: " + respuesta);
    }
}
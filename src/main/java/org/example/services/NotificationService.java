package org.example.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.net.InetSocketAddress;
import java.net.Proxy;
import org.springframework.http.client.SimpleClientHttpRequestFactory;

@Service
public class NotificationService {

    @Value("${telegram.bot-token}")
    private String BOT_TOKEN;


    @Async
    public void sendTelegramMessage(String text, String targetChatId) {
        String url = org.springframework.web.util.UriComponentsBuilder
                .fromHttpUrl("https://api.telegram.org/bot" + BOT_TOKEN + "/sendMessage")
                .queryParam("chat_id", targetChatId)
                .queryParam("text", text)
                .encode()
                .toUriString();

        try {
            RestTemplate restTemplate = new RestTemplate();
            System.out.println("Отправка в ТГ: " + url);

            restTemplate.getForObject(url, String.class);
            System.out.println("Сообщение успешно ушло!");
        } catch (Exception e) {
            System.err.println("Ошибка сети: " + e.getMessage());
        }
    }

}

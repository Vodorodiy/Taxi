package org.example.services;

import lombok.extern.slf4j.Slf4j;
import org.example.dto.NotificationEvent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.util.retry.Retry;

import java.time.Duration;

@Slf4j
@Service
public class NotificationService {

    @Value("${app.telegram.bot-token:NOT_FOUND}")
    private String BOT_TOKEN;

    private final WebClient webClient;

    public NotificationService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.build();
    }

    @KafkaListener(topics = "taxi-notifications", groupId = "notification-group")
    public void handleNotification(NotificationEvent event) {
        log.info("Событие из Kafka получено. Подготовка отправки для чата: {}", event.getChatId());
        sendTelegramMessage(event.getMessage(), event.getChatId());
    }

    public void sendTelegramMessage(String text, String targetChatId) {
        String url = UriComponentsBuilder
                .fromHttpUrl("https://api.telegram.org/bot" + BOT_TOKEN + "/sendMessage")
                .queryParam("chat_id", targetChatId)
                .queryParam("text", text)
                .encode()
                .toUriString();

        log.info("Сформированный URL: {}", url);
        log.info("Отправка сообщения в Telegram API...");

        webClient.get()
                .uri(url)
                .retrieve()
                .bodyToMono(String.class)
                .retryWhen(Retry.backoff(3, Duration.ofSeconds(2)) // 3 попытки, пауза растет (2с, 4с, 8с)
                        .doBeforeRetry(retrySignal ->
                                log.warn("Повторная попытка отправки в Telegram... Попытка №{}", retrySignal.totalRetries() + 1)
                        )
                )

                .doOnSuccess(response -> log.info("Сообщение успешно доставлено в Telegram!"))
                .doOnError(error -> log.error("КРИТИЧЕСКАЯ ОШИБКА: Не удалось отправить сообщение после всех попыток: {}", error.getMessage()))
                .subscribe();
    }
}

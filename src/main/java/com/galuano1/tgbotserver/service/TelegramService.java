package com.galuano1.tgbotserver.service;

import com.galuano1.tgbotserver.dto.SendMessageRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class TelegramService {

    private static final Logger logger = LoggerFactory.getLogger(TelegramService.class);

    @Value("${telegram.bot.api.url}")
    private String telegramApiUrl;

    @Value("${telegram.bot.token}")
    private String botToken;

    private final RestTemplate restTemplate;

    @Autowired
    public TelegramService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }
    
    /**
     * Send a text message to a specific chat
     * 
     * @param chatId The chat ID to send the message to
     * @param text The text message to send
     */
    public void sendMessage(String chatId, String text) {
        try {
            String url = telegramApiUrl + botToken + "/sendMessage";
            
            SendMessageRequest request = new SendMessageRequest(chatId, text);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<SendMessageRequest> entity = new HttpEntity<>(request, headers);
            
            logger.info("Sending message to chat {}: {}", chatId, text);
            restTemplate.postForObject(url, entity, String.class);
            logger.info("Message sent successfully");
            
        } catch (Exception e) {
            logger.error("Error sending message to Telegram: {}", e.getMessage(), e);
        }
    }
}


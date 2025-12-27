package com.galuano1.tgbotserver.controller;

import com.galuano1.tgbotserver.dto.MessageEntity;
import com.galuano1.tgbotserver.dto.TelegramMessage;
import com.galuano1.tgbotserver.dto.TelegramUpdate;
import com.galuano1.tgbotserver.service.TelegramService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/webhook")
public class WebhookController {
    
    private static final Logger logger = LoggerFactory.getLogger(WebhookController.class);
    
    @Value("${telegram.bot.chatId}")
    private String configuredChatId;
    
    @Autowired
    private TelegramService telegramService;
    
    /**
     * Webhook endpoint to receive updates from Telegram
     * 
     * @param update The update object from Telegram
     * @return ResponseEntity with OK status
     */
    @PostMapping
    public ResponseEntity<String> handleWebhook(@RequestBody TelegramUpdate update) {
        logger.info("Received webhook update: {}", update.getUpdateId());
        
        try {
            TelegramMessage message = update.getMessage();
            
            if (message != null && message.getText() != null) {
                logger.info("Message text: {}", message.getText());
                
                // Check if the bot is mentioned/tagged in the message
                if (isBotMentioned(message)) {
                    logger.info("Bot was mentioned in the message");
                    
                    // Get the chat ID from the message
                    String chatId = message.getChat().getId().toString();
                    
                    // Send "Hello world" response
                    telegramService.sendMessage(chatId, "Hello world");
                }
            }
            
        } catch (Exception e) {
            logger.error("Error processing webhook: {}", e.getMessage(), e);
        }
        
        return ResponseEntity.ok("OK");
    }
    
    /**
     * Check if the bot is mentioned in the message
     * This checks for mentions in the message entities
     * 
     * @param message The Telegram message
     * @return true if bot is mentioned, false otherwise
     */
    private boolean isBotMentioned(TelegramMessage message) {
        if (message.getEntities() == null || message.getEntities().isEmpty()) {
            return false;
        }
        
        // Check if any entity is a mention type
        for (MessageEntity entity : message.getEntities()) {
            if ("mention".equals(entity.getType()) || "text_mention".equals(entity.getType())) {
                logger.info("Found mention entity of type: {}", entity.getType());
                return true;
            }
        }
        
        return false;
    }
}


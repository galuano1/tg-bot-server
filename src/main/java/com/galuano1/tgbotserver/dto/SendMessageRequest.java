package com.galuano1.tgbotserver.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SendMessageRequest {

    @JsonProperty("chat_id")
    private String chatId;

    @JsonProperty("text")
    private String text;
}


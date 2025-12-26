package com.redfury.phone2book.service;

import com.redfury.phone2book.exception.LlmParseException;
import com.redfury.phone2book.exception.LlmUnavailableException;
import com.redfury.phone2book.model.CommandDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.client.ResourceAccessException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LlmServiceTest {

    private ChatClient chatClientMock;
    private LlmService llmService;

    @BeforeEach
    void setUp() {
        ChatClient.Builder builderMock = mock(ChatClient.Builder.class);
        chatClientMock = mock(ChatClient.class);

        when(builderMock.build()).thenReturn(chatClientMock);
        llmService = new LlmService(builderMock);
    }

    @Test
    void parse_withValidFallbackCommand_shouldReturnCommandDTO() {
        String prompt = "Add John 12345";

        // simulate LLM failure
        when(chatClientMock.prompt()).thenThrow(new RuntimeException("LLM unavailable"));

        CommandDTO cmd = llmService.parse(prompt);

        assertEquals("ADD", cmd.getAction());
        assertEquals("John", cmd.getName());
        assertEquals("12345", cmd.getPhone());
    }

    @Test
    void parse_withUnknownCommand_shouldThrowLlmParseException() {
        String prompt = "Blah something unknown";

        when(chatClientMock.prompt()).thenThrow(new RuntimeException("LLM error"));

        assertThrows(LlmParseException.class, () -> llmService.parse(prompt));
    }

    @Test
    void parse_withResourceAccessException_shouldThrowLlmUnavailableException() {
        String prompt = "Add John 12345";

        // simulate LLM unreachable
        when(chatClientMock.prompt()).thenThrow(ResourceAccessException.class);

        assertThrows(LlmUnavailableException.class, () -> llmService.parse(prompt));
    }

}

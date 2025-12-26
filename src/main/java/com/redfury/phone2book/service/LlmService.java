package com.redfury.phone2book.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.redfury.phone2book.service.matcher.ContactInformationMatcher;
import com.redfury.phone2book.exception.LlmParseException;
import com.redfury.phone2book.exception.LlmUnavailableException;
import com.redfury.phone2book.model.CommandDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

/**
 * Service to parse natural language commands into {@link CommandDTO} for phonebook operations.
 * <p>
 * Uses an LLM (Large Language Model) for parsing. If the LLM fails or returns invalid JSON,
 * a fallback parser is used to attempt extracting the action, name, and phone number using regex patterns.
 */
@Slf4j
@Service
public class LlmService {

    private static final String SYSTEM_PROMPT = """
                    You are a phone book assistant.
                    
                    Convert user input into JSON with fields:
                    - action: ADD | GET | DELETE | UPDATE
                    - name: contact name
                    - phone: phone number (only for ADD and UPDATE)
                    
                    Rules:
                    - UPDATE is used when the user wants to change an existing phone number
                    - Respond ONLY with valid JSON
                    - No explanations
                    
                    Examples:
                    
                    Input: "Add John 12345"
                    Output: {"action":"ADD","name":"John","phone":"12345"}
                    
                    Input: "Please add a record for Joanna with the number 222333444."
                    Output: {"action":"ADD","name":"Joanna","phone":"222333444"}
                    
                    Input: "What is the phone number for Joanna?"
                    Output: {"action":"GET","name":"Joanna"}
                    
                    Input: "Update Joanna phone to 555777"
                    Output: {"action":"UPDATE","name":"Joanna","phone":"555777"}
                    
                    Input: "Delete Alex"
                    Output: {"action":"DELETE","name":"Alex"}
                    
                    Input: "Remove contact Andrey"
                    Output: {"action":"DELETE","name":"Andrey"}
                    
                    Input: "Delete Alex with phone 12345"
                    Output: {"action":"DELETE","name":"Alex", "phone":"12345"}
                    """;

    private final ChatClient chatClient;
    private final ObjectMapper mapper = new ObjectMapper();

    public LlmService(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    /**
     * Parses a user's natural language prompt into a {@link CommandDTO}.
     *
     * @param userPrompt the user command as plain text
     * @return a {@link CommandDTO} representing the action, contact name, and optionally phone
     * @throws LlmUnavailableException if the LLM service cannot be reached
     * @throws LlmParseException       if the LLM response cannot be parsed and fallback fails
     */
    public CommandDTO parse(String userPrompt) {
        log.info("LLM parsing request: [{}]", userPrompt);
        try {
            String response = chatClient.prompt()
                    .system(SYSTEM_PROMPT)
                    .user(userPrompt)
                    .call()
                    .content();
            log.debug("LLM raw response: {}", response);

            return mapper.readValue(response, CommandDTO.class);

        } catch (ResourceAccessException ex) {
            throw new LlmUnavailableException("LLM service has a problem with resource access. Please try again later.");
        } catch (JsonProcessingException ex) {
            log.warn("LLM returned invalid JSON, fallback parser will be used", ex);
            return fallbackParser(userPrompt);
        } catch (Exception ex) {
            log.error("Unexpected LLM error, fallback parser will be used", ex);
            return fallbackParser(userPrompt);
        }
    }

    /**
     * Fallback parser that extracts action, name, and phone number from plain text
     * using regex patterns. Throws {@link LlmParseException} if command cannot be identified.
     *
     * @param prompt the user command as plain text
     * @return a {@link CommandDTO} parsed from the text
     * @throws LlmParseException if the action cannot be recognized
     */
    private CommandDTO fallbackParser(String prompt) {

        CommandDTO cmd = new CommandDTO();
        String lower = prompt.toLowerCase();

        // ---- Detect action
        if (lower.contains("add")) {
            cmd.setAction("ADD");
        } else if (lower.contains("delete") || lower.contains("remove")) {
            cmd.setAction("DELETE");
        } else if (lower.contains("update") || lower.contains("change")) {
            cmd.setAction("UPDATE");
        } else if(lower.contains("get") || lower.contains("show")) {
            cmd.setAction("GET");
        } else {
            throw new LlmParseException("Command not recognized. Please try again.");
        }

        cmd.setName(ContactInformationMatcher.extractName(prompt));
        cmd.setPhone(ContactInformationMatcher.extractPhone(prompt));

        return cmd;
    }
}

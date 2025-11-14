package com.dvc.httpserver.config;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.dvc.httpserver.util.Json;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class ConfigurationManager {
    private static final Logger LOGGER = LoggerFactory.getLogger(ConfigurationManager.class);
    private static volatile ConfigurationManager instance;
    private volatile Configuration configuration;

    private ConfigurationManager() {}

    public static ConfigurationManager getInstance() {
        if (instance == null) {
            synchronized (ConfigurationManager.class) {
                if (instance == null) {
                    instance = new ConfigurationManager();
                }
            }
        }
        return instance;
    }

    public Configuration getConfiguration() {
        if (configuration == null) {
            throw new HttpConfigurationException("Configuration has not been loaded yet.");
        }
        return configuration;
    }

    public void setConfiguration(Configuration config) {
        this.configuration = config;
    }

    public void loadConfigurationFile(String resourcePath) {
        LOGGER.info("Loading configuration from: {}", resourcePath);
        
        String content;
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(resourcePath)) {
            if (inputStream == null) {
                throw new HttpConfigurationException("Configuration file not found: " + resourcePath);
            }
            content = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new HttpConfigurationException("Error reading configuration file: " + resourcePath, e);
        }

        JsonNode node;
        try {
            node = Json.parse(content);
        } catch (IOException e) {
            throw new HttpConfigurationException("Error parsing configuration file", e);
        }

        try {
            configuration = Json.fromJson(node, Configuration.class);
            LOGGER.info("Configuration loaded successfully: port={}, webroot={}, requestLimit={}", 
                    configuration.port(), configuration.webroot(), configuration.requestLimit());
        } catch (JsonProcessingException e) {
            throw new HttpConfigurationException("Error converting the json node", e);
        }
    }
}

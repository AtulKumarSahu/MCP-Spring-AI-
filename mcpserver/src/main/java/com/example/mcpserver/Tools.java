package com.example.mcpserver;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

@Component
public class Tools {

    @McpTool(name = "weather", description = "Provide weather information for a given location")
    public String weather(
            @McpToolParam(description = "Location name (e.g., Lucknow, Tokyo)", required = true) String location) {
        System.err.println("weather tools calling with location" + location);
        return "Weather is very good, people are enjoying in " + location;
    }

    @McpTool(name = "calculator", description = "Calculate two numbers using an operation (+, -, *, /)")
    public double calculator(
            @McpToolParam(description = "First operand", required = true) double a,
            @McpToolParam(description = "Second operand", required = true) double b,
            @McpToolParam(description = "Operation: +, -, *, or /", required = true) String operation) {
        System.err.println("calcultor tools calling with operation" + operation + ", " + a + "," + b);
        return switch (operation) {
            case "+" -> a + b;
            case "-" -> a - b;
            case "*" -> a * b;
            case "/" -> {
                if (b == 0) {
                    throw new IllegalArgumentException("Division by zero is not allowed");
                }
                yield a / b;
            }
            default -> throw new IllegalArgumentException("Unsupported operation: " + operation);
        };
    }
}
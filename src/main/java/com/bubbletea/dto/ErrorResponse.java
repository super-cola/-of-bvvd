package com.bubbletea.dto;

public record ErrorResponse(int status, String error, String message) {}

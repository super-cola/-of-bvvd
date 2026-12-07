package com.bubbletea.dto;

import com.bubbletea.model.CustomerType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CustomerRequest(@NotBlank @Size(max = 60) String name, @NotNull CustomerType type) {}

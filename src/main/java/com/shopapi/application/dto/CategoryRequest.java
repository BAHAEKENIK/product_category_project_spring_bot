package com.shopapi.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CategoryRequest {

    @NotBlank(message = "name must not be blank")
    @Size(min = 2, max = 80, message = "name length must be between 2 and 80")
    private String name;

    @Size(max = 255, message = "description must not exceed 255 characters")
    private String description;
}

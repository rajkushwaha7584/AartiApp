package in.Aarti.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AartiRequest {
    @NotBlank(message = "Deity name cannot be empty")
    private String deityName;
}
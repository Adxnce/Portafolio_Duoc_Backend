package cl.backend.campusconnect.dto;

import java.time.OffsetDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserResponseDTO {

    private Integer id;
    private String email;
    private String name;
    private String lastName;
    private String role;
    private Boolean state;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;

}

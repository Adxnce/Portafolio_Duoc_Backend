package cl.backend.campusconnect.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProfileRequestDTO {

    private String firstName;
    private String lastName;
    private String academicDescription;
    private String availability;
    private String portfolioLink;

}

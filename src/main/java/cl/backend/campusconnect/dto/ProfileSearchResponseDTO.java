package cl.backend.campusconnect.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProfileSearchResponseDTO {

    private Integer id;
    private Integer userId;
    private String firstName;
    private String lastName;
    private String academicDescription;
    private String availability;
    private String portfolioLink;
    private List<AbilityProfileResponseDTO> abilities;

}

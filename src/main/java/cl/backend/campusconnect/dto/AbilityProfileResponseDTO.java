package cl.backend.campusconnect.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AbilityProfileResponseDTO {

    private Integer id;
    private Integer abilityId;
    private String abilityName;
    private String level;

}

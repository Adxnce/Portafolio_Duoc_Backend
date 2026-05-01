package cl.backend.campusconnect.config;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import cl.backend.campusconnect.model.AbilityEntity;
import cl.backend.campusconnect.repository.HabilityRepository;

@Component
public class DataInitializer implements ApplicationRunner {

    @Autowired
    private HabilityRepository habilityRepository;

    private static final List<String> INITIAL_ABILITIES = List.of(
            "Java",
            "Python",
            "JavaScript",
            "TypeScript",
            "React",
            "Spring Boot",
            "Node.js",
            "SQL",
            "PostgreSQL",
            "Docker",
            "Git",
            "REST APIs",
            "Angular",
            "Kubernetes",
            "Linux"
    );

    @Override
    public void run(ApplicationArguments args) {
        for (String name : INITIAL_ABILITIES) {
            if (!habilityRepository.existsByName(name)) {
                habilityRepository.save(AbilityEntity.builder().name(name).build());
            }
        }
    }

}

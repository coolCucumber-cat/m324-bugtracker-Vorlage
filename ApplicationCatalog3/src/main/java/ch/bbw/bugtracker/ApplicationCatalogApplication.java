package ch.bbw.bugtracker;

import ch.clip.trackzilla.common.PersonDto;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.logging.Logger;

@SpringBootApplication
public class ApplicationCatalogApplication {

	private Logger log = Logger.getLogger(String.valueOf(ApplicationCatalogApplication.class));


	public static void main(String... args) {
		SpringApplication.run(ApplicationCatalogApplication.class, args);

	}



	@Bean
	public CommandLineRunner demoData(ApplicationRepository applicationRepository) {
		// https://spring.io/guides/gs/accessing-data-jpa/
		return (args) -> {

			PersonDto owner1 = new PersonDto(1, "john", "Doe", "Business - Owner");
			PersonDto owner2 = new PersonDto(2, "Carla", "May", "Business - Owner");

			Application app1 = new Application("Bug Tracker", "An app to track defects.", owner1);
			Application app2 = new Application("Project Tracker", "An app to track project management tasks.", owner2);
			applicationRepository.save(app1);
			applicationRepository.save(app2);

			log.info("Saved App - id: " + app1.getId() + ", owner: " + owner1.fullName() + " (" + owner1.role() + ")");
			log.info("Saved App - id: " + app2.getId() + ", owner: " + owner2.fullName() + " (" + owner2.role() + ")");



		};
	}
}

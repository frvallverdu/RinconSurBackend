package cl.duoc.rincon_sur_backend;
// Esta clase inicia Spring Boot. Desde aquí se cargan la configuración, los servicios y las rutas del backend.

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class RinconSurBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(RinconSurBackendApplication.class, args);
	}

}

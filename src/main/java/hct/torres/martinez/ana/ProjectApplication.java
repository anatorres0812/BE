
package hct.torres.martinez.ana;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ProjectApplication {

    public static void main(String[] args) {

        SpringApplication.run(ProjectApplication.class, args);

        System.out.println("--------------------------------------");
        System.out.println("       VALEXPRESS INICIADO");
        System.out.println("       SERVIDOR: 8080");
        System.out.println("--------------------------------------");
    }
}

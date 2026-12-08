# Spring PetClinic: de Java 8 a Java 21 + Spring Boot 3

Caso práctico de migración asistida por IA, de [Axonflow](https://axonflow.es/servicios/migracion-java-antiguo).

Partimos de [spring-framework-petclinic](https://github.com/spring-petclinic/spring-framework-petclinic) en el commit `9fcf4b1` (marzo de 2020: Java 8, Spring 5.2, configuración XML) y lo llevamos a Java 21, Spring Boot 3.5, Hibernate 6 y Jakarta EE 10, con los 62 tests en verde y la aplicación probada en marcha.

- **Informe antes/después, problemas encontrados y alcance**: [docs/INFORME-MIGRACION.md](docs/INFORME-MIGRACION.md)
- **Historial**: un commit por paso (`git log`), el primero es la base sin tocar.

```bash
mvn test
mvn package && java -jar target/petclinic.war   # http://localhost:8080
```

Licencia Apache 2.0, igual que el proyecto original (ver `LICENSE` y `NOTICE.md`).

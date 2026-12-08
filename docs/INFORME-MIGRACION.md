# Informe de migración: Spring PetClinic, de Java 8 a Java 21 + Spring Boot 3

Caso práctico de Axonflow. Partimos de un proyecto open source real (Apache 2.0) en el estado de marzo de 2020 y lo llevamos a una pila soportada hoy, **sin perder ni un test** y comprobando la app en marcha.

## Resumen

| | Antes | Después |
|---|---|---|
| Java | 8 | 21 |
| Framework | Spring Framework 5.2.4 (XML) | Spring Boot 3.5.16 / Spring 6.2 (Java + properties) |
| Persistencia | Hibernate 5.4, Spring Data Moore | Hibernate 6.6, Spring Data 2024.1 |
| API de Java EE | `javax.*` (Java EE 8) | `jakarta.*` (Jakarta EE 10) |
| Arranque | WAR en un Tomcat externo | WAR/JAR ejecutable (`java -jar`), también desplegable en Tomcat 10.1 |
| Tests | 62 verdes | 62 verdes |
| Build en JDK 21 | **se rompía** (JaCoCo 0.8.2 no soporta Java 21) | OK, `mvn test` en unos 16 s |
| Configuración XML de Spring | 5 ficheros (293 líneas) | 0 (1 `application.properties` + 2 clases Java) |
| Referencias `javax.*` a migrar | 63 | 0 |
| Cambio total | | 67 ficheros: +300 / −1.752 líneas (38 de Java: +208 / −160) |

Base de partida: commit `9fcf4b1` de `spring-petclinic/spring-framework-petclinic`. Una versión anterior (nov. 2018) **ni siquiera compila hoy**: depende de un repositorio de milestones de Spring que ya no existe. Es un caso típico de «proyecto antiguo que no se puede reconstruir».

## Método

1. **Línea base antes de tocar nada**: compilar y ejecutar los 62 tests en JDK 21. Resultado: el build se cae por JaCoCo; sin JaCoCo, 62/62 verdes.
2. **Un commit por paso, con los tests en verde tras cada uno**: así cualquier fallo se atribuye a un cambio concreto.
3. **Verificación real al final**: se empaqueta el WAR, se arranca y se llaman las páginas, el JSON, el XML y un alta de dueño.

## Pasos

| Commit | Qué se hizo | Tests |
|---|---|---|
| Base | PetClinic sin cambios | 62/62 (con JaCoCo desactivado) |
| Paso 1 | JaCoCo 0.8.2 → 0.8.13: el build vuelve a funcionar en JDK 21 | 62/62 |
| Paso 2 | Java 21, Spring 5.2 → 6.2, Hibernate 5.4 → 6.6, Spring Data → 2024.1, `javax` → `jakarta`, Ehcache → Caffeine, JAXB y JSTL a Jakarta | 62/62 |
| Paso 3 | Spring Boot 3.5: se eliminan `PetclinicInitializer` y 5 XML de contexto; perfiles `jpa` / `jdbc` / `spring-data-jpa` con `@Profile`; arranque ejecutable | 62/62 + app probada |

## Problemas encontrados (lo que un servicio de migración tiene que anticipar)

1. **Dependencias que ya no se pueden descargar**: el repositorio de milestones de Spring (HTTP) está bloqueado/retirado. Hay que sustituir artefactos que cambiaron de nombre (`spring-data-releasetrain` → `spring-data-bom`).
2. **Plugin de cobertura incompatible con Java 21** (JaCoCo 0.8.2): el build fallaba antes de ejecutar un solo test.
3. **Ehcache 2 desaparece en Spring 6**: se sustituyó por Caffeine manteniendo la caducidad de 60 s.
4. **Spring 6.1 ya no deduce el nombre de los parámetros** de `@PathVariable`/`@RequestParam`: hay que compilar con `-parameters`. El error aparece solo en tiempo de ejecución y en un único test.
5. **`javax` → `jakarta` no es solo un cambio de imports**: afecta a JPA, validación, servlets, JAXB, JSTL y al servidor (Tomcat 10.1).
6. **Spring 6 ya no usa la extensión de la URL para negociar el tipo de contenido**: `/vets.xml` empezó a devolver JSON sin ningún error. Los tests no lo detectaban; lo vimos al probar la app arrancada.
7. **Los tests de integración cargaban una configuración de pruebas por escaneo de componentes** y un mock de `ClinicService` tapaba al servicio real: 25 fallos engañosos. Se resolvió con `@TestConfiguration`.
8. **Mocks declarados en XML** (`Mockito.mock` por factory-method) ya no se resuelven con tipo en Spring 6.

## Qué hizo la IA y qué hubo que revisar

- **IA**: inventario de dependencias y de usos de `javax`, sustitución masiva de imports, reescritura del `pom.xml` y de la configuración XML a Java/properties, ejecución de los tests tras cada paso, diagnóstico de los 8 problemas anteriores y redacción de este informe.
- **Revisión humana (pendiente de firma)**: cada diff antes de dar el paso por bueno. En este caso no se usaron recetas de OpenRewrite: los cambios se hicieron a mano con compilador y tests delante, lo que sirve de referencia para estimar el trabajo en proyectos mayores.
- **Tiempo**: línea base, tres pasos, arranque real e informe en una sola sesión de unos 50 minutos de trabajo activo. Es un proyecto pequeño (57 clases Java, 11 de test); en un sistema real el tiempo escala con el número de dependencias y la cobertura de tests, no con las líneas de código.

## Lo que NO se ha migrado (alcance honesto)

- **Front-end**: Bootstrap 3.3.6 y jQuery 2.2.4 se mantienen tal cual (no tienen soporte). Es una migración aparte.
- **MySQL y PostgreSQL**: los scripts siguen en `src/main/resources/db/`, pero solo se ha probado HSQLDB en memoria. Los perfiles Maven de base de datos se retiraron.
- **Build de LESS (wro4j 1.8)**: funciona, pero es un plugin sin mantenimiento; candidato a sustituir.
- **Seguridad**: no se ha hecho análisis de vulnerabilidades ni revisión de licencias de las dependencias nuevas.
- Se eliminaron `.travis.yml` y el plan de JMeter por obsoletos.

## Cómo reproducirlo

```bash
mvn test                       # 62 tests
mvn package && java -jar target/petclinic.war
# http://localhost:8080  -> perfiles: --spring.profiles.active=jpa | jdbc | spring-data-jpa
```

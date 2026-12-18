# Spring Security Playground

Proyecto práctico para profundizar en la seguridad de aplicaciones backend desarrolladas con **Java, Spring Boot y Spring Security**, desde los mecanismos básicos de autenticación hasta la integración con un servidor de autorización externo mediante OAuth 2.0 y OpenID Connect (OIDC).

El proyecto se ha desarrollado de forma incremental, manteniendo en el historial de Git las distintas etapas de aprendizaje. La configuración actual utiliza **Keycloak como servidor de autorización** y **Spring Boot como OAuth2 Resource Server**.

## Tecnologías

- Java 21
- Spring Boot 4
- Spring Security 7
- Spring Security OAuth2 Resource Server
- Keycloak
- OAuth 2.0 y OpenID Connect (OIDC)
- JWT, RSA y JWKS
- Maven
- JUnit 5
- Docker Compose
- Postman

## Evolución del proyecto

### 1. Autenticación y autorización con Spring Security

- Configuración de la seguridad por defecto de Spring Boot.
- Personalización de `SecurityFilterChain`.
- Autenticación mediante HTTP Basic.
- Gestión de usuarios en memoria mediante `InMemoryUserDetailsManager`.
- Codificación de contraseñas mediante BCrypt.
- Diferencia entre autenticación y autorización.
- Gestión de roles y authorities (`ROLE_USER`, `ROLE_ADMIN`).
- Consulta de la identidad y los permisos del usuario autenticado.
- Diferenciación entre respuestas HTTP `401 Unauthorized` y `403 Forbidden`.
- Configuración de sesiones y comprensión de la diferencia entre aplicaciones stateful y stateless.
- Introducción a CSRF y su relación con los mecanismos de autenticación.

### 2. Seguridad a nivel de método

Además de proteger los endpoints mediante `SecurityFilterChain`, se ha incorporado seguridad a nivel de método mediante `@EnableMethodSecurity` y `@PreAuthorize`.

Ejemplo de autorización basada en roles:

```java
@PreAuthorize("hasRole('ADMIN')")
```

Ejemplo de autorización basada en el rol y la identidad del usuario:

```java
@PreAuthorize("hasRole('ADMIN') or #username == authentication.name")
```

Esta segunda regla permite que un administrador consulte la información de cualquier usuario, mientras que un usuario ordinario solo puede consultar su propia información.

### 3. Generación y validación de JWT

En una etapa anterior del proyecto se implementó un mecanismo propio de generación y validación de JWT utilizando `JwtEncoder` y `JwtDecoder`.

Los conceptos trabajados incluyen:

- Estructura de un JWT firmado: `header.payload.signature`.
- Codificación y decodificación mediante Base64URL.
- Diferencia entre codificación, cifrado, hash y firma digital.
- Generación de un par de claves RSA de 2048 bits.
- Firma digital mediante RS256 y verificación con la clave pública.
- Generación de tokens mediante `NimbusJwtEncoder`.
- Validación mediante `NimbusJwtDecoder`.
- Claims estándar: `sub`, `iss`, `aud`, `iat` y `exp`.
- Inclusión de roles como claims personalizados.
- Validación del emisor, destinatario y periodo de validez del token.
- Envío de tokens mediante la cabecera `Authorization: Bearer <token>`.
- Conversión de claims en authorities de Spring Security.
- Separación de cadenas de filtros mediante `@Order` y `securityMatcher()`.

Se creó un endpoint `/api/token` protegido mediante HTTP Basic para emitir JWT propios y se configuró el resto de la API como Resource Server stateless.

Esta implementación se ha sustituido por Keycloak en la versión actual. El código de aquella etapa permanece accesible en el historial de Git y se conservan los tests de JWT.

### 4. OAuth 2.0 y OpenID Connect con Keycloak

Se ha integrado Keycloak como proveedor externo de identidad y servidor de autorización, trabajando los siguientes conceptos:

- Diferencia entre OAuth 2.0 (autorización delegada) y OpenID Connect (capa de identidad y autenticación).
- Separación de responsabilidades entre Authorization Server, Client y Resource Server.
- Configuración de realms, usuarios, roles y clientes en Keycloak.
- Configuración de un cliente público, sin client secret.
- Authorization Code Flow con PKCE (Proof Key for Code Exchange).
- Generación de `code_verifier` y `code_challenge` con el método S256.
- Uso de redirect URIs y del parámetro `state`.
- Descubrimiento de endpoints mediante OpenID Connect Discovery.
- Obtención de claves públicas mediante JWKS y selección de clave mediante `kid`.
- Diferencias entre Access Token, Refresh Token e ID Token.
- Configuración de un Audience Mapper para identificar la API destinataria del Access Token.
- Reutilización de la sesión de autenticación mediante SSO y solicitud de un nuevo login mediante `prompt=login`.

### 5. Integración de Keycloak con Spring Security

En la implementación actual, Spring Boot delega en Keycloak la autenticación inicial de los usuarios, la gestión de sus credenciales y la emisión de tokens.

Spring Security sigue siendo responsable de validar los Access Tokens recibidos y de aplicar las reglas de autorización de la API.

Se ha trabajado:

- Autoconfiguración de `JwtDecoder` mediante `issuer-uri` y `audiences`.
- Validación de firma, issuer, audience y validez temporal de los JWT.
- Obtención de las claves públicas de Keycloak a través de JWKS.
- Configuración stateless mediante `SessionCreationPolicy.STATELESS`.
- Extracción de roles anidados en el claim `realm_access.roles`.
- Conversión de roles a `GrantedAuthority` mediante un `JwtAuthenticationConverter` personalizado.
- Utilización del claim `preferred_username` como nombre del principal para los ejercicios de autorización.
- Mantenimiento de las reglas de autorización por roles y a nivel de método.
- Eliminación del emisor de JWT propio, del endpoint `/api/token` y de los usuarios en memoria.

## Arquitectura actual

```mermaid
sequenceDiagram
    actor U as Usuario
    participant C as Postman (OAuth2 Client)
    participant K as Keycloak (Authorization Server)
    participant R as Spring Boot (Resource Server)

    C->>K: Authorization request + code_challenge
    K->>U: Login
    U->>K: Credenciales
    K-->>C: Authorization Code (redirect)
    C->>K: Authorization Code + code_verifier
    K-->>C: Access Token, Refresh Token, ID Token
    C->>R: GET /api/profile + Bearer Access Token
    R->>K: Discovery y JWKS (cuando sea necesario)
    K-->>R: Metadatos y claves públicas
    Note over R: Validación JWT y autorización
    R-->>C: Respuesta HTTP
```

El cliente obtiene los tokens de Keycloak. La API recibe únicamente el Access Token y lo valida localmente utilizando las claves públicas del emisor. No necesita enviar el token a Keycloak en cada petición para verificarlo.

### Tipos de token

| Token | Finalidad | Destinatario o uso |
| --- | --- | --- |
| Access Token | Autorizar el acceso a recursos protegidos | API / Resource Server |
| Refresh Token | Obtener nuevos Access Tokens sin repetir el login, mientras siga siendo válido | Endpoint de tokens de Keycloak |
| ID Token | Proporcionar al cliente información sobre la identidad autenticada | OAuth2/OIDC Client |

## Puesta en marcha

### Requisitos

- JDK 21
- Maven
- Docker y Docker Compose
- Postman (o un cliente OAuth2 equivalente)

### 1. Clonar el repositorio

```bash
git clone https://github.com/rmarintech/spring-security-playground.git
cd spring-security-playground
```

### 2. Arrancar Keycloak

```bash
docker compose up -d
```

Consola de administración: <http://localhost:8081>

La infraestructura está definida en `docker-compose.yml`. El entorno se ha preparado para desarrollo local; utiliza las credenciales de administración configuradas en dicho archivo.

### 3. Configurar Keycloak

Si se arranca con una instancia nueva y sin datos del realm, es necesario realizar la configuración inicial en la consola de administración.

#### Realm y usuarios

Crear un realm llamado `playground` y los roles de realm `USER` y `ADMIN`.

| Usuario | Contraseña de laboratorio | Rol de realm |
| --- | --- | --- |
| `user` | `1234` | `USER` |
| `admin` | `1234` | `ADMIN` |

Asignar a cada usuario su rol correspondiente y establecer la contraseña como no temporal. Estos usuarios pertenecen al realm `playground`, no al realm de administración `master`.

#### Cliente OAuth2/OIDC

Crear un cliente OpenID Connect con la siguiente configuración:

| Parámetro | Valor |
| --- | --- |
| Client ID | `playground-client` |
| Client authentication | OFF (cliente público) |
| Standard flow | ON |
| Direct access grants | OFF |
| Implicit flow | OFF |
| PKCE | S256 |
| Valid redirect URIs | URL de callback exacta que utilice Postman |

Para el laboratorio con Postman puede utilizarse `https://oauth.pstmn.io/v1/browser-callback` o `https://oauth.pstmn.io/v1/callback`, según la configuración del cliente. Registrar únicamente la URL que corresponda al flujo utilizado.

#### Audience Mapper

En **Clients → playground-client → Client scopes → playground-client-dedicated**, añadir un mapper de tipo `Audience`:

| Parámetro | Valor |
| --- | --- |
| Name | `playground-api-audience` |
| Included Client Audience | Vacío |
| Included Custom Audience | `playground-api` |
| Add to access token | ON |
| Add to ID token | OFF |

El Access Token deberá incluir `playground-api` en su claim `aud`. El ID Token seguirá destinado a `playground-client`.

### 4. Configurar Spring Boot

La configuración del Resource Server se encuentra en `src/main/resources/application.yaml`:

```yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: http://localhost:8081/realms/playground
          audiences:
            - playground-api
```

- `issuer-uri`: identifica el servidor emisor de confianza y permite descubrir su endpoint JWKS.
- `audiences`: establece el destinatario esperado del Access Token.

Arrancar la aplicación:

```bash
mvn spring-boot:run
```

API: <http://localhost:8080>

## Obtener un Access Token con Postman

En la pestaña **Authorization**, seleccionar OAuth 2.0 y configurar un nuevo token:

| Parámetro | Valor |
| --- | --- |
| Grant Type | Authorization Code (With PKCE) |
| Authorize using browser | Activado |
| Callback URL | La misma URL registrada en Keycloak |
| Auth URL | `http://localhost:8081/realms/playground/protocol/openid-connect/auth` |
| Access Token URL | `http://localhost:8081/realms/playground/protocol/openid-connect/token` |
| Client ID | `playground-client` |
| Client Secret | Vacío |
| Code Challenge Method | SHA-256 |
| Code Verifier | Generado por Postman |
| Scope | `openid profile email` |
| State | Valor aleatorio y único por autorización |
| Client Authentication | Send client credentials in body |

Pulsar **Get New Access Token**, iniciar sesión con un usuario del realm `playground` y utilizar **Use Token** para enviar el Access Token en las peticiones.

Si Keycloak reutiliza una sesión existente, añadir `prompt=login` a la petición de autorización para forzar una nueva autenticación y poder cambiar de usuario.

### Endpoints de Keycloak

| Endpoint | URL relativa al realm `/realms/playground` |
| --- | --- |
| OpenID Connect Discovery | `/.well-known/openid-configuration` |
| Authorization | `/protocol/openid-connect/auth` |
| Token | `/protocol/openid-connect/token` |
| JWKS | `/protocol/openid-connect/certs` |

## API REST y autorización

| Método | Endpoint | Acceso sin token | Usuario `USER` | Usuario `ADMIN` |
| --- | --- | --- | --- | --- |
| GET | `/api/public` | 200 | 200 | 200 |
| GET | `/api/private` | 401 | 200 | 200 |
| GET | `/api/profile` | 401 | 200 | 200 |
| GET | `/api/admin` | 401 | 403 | 200 |
| GET | `/api/userinfo/user` | 401 | 200 | 200 |
| GET | `/api/userinfo/admin` | 401 | 403 | 200 |

La tabla describe el comportamiento esperado con tokens válidos y las restricciones por rol e identidad. Durante el laboratorio se comprobó el acceso a `/api/profile` con ambos usuarios y, con el usuario `user`, la denegación de `/api/admin` y `/api/userinfo/admin`, así como el acceso permitido a `/api/userinfo/user`.

### Ejemplo de petición

```http
GET /api/profile HTTP/1.1
Host: localhost:8080
Authorization: Bearer <access_token>
```

Ejemplo de respuesta con el usuario `admin`:

```json
{
  "username": "admin",
  "authorities": [
    "ROLE_default-roles-playground",
    "ROLE_offline_access",
    "ROLE_uma_authorization",
    "ROLE_ADMIN",
    "FACTOR_BEARER"
  ],
  "authenticated": true,
  "adminInfo": "Confidential admin information"
}
```

El usuario `user` recibe `ROLE_USER` en lugar de `ROLE_ADMIN` y no obtiene la información confidencial del administrador.

## Conversión de claims de Keycloak

Ejemplo simplificado del payload de un Access Token (sin datos sensibles ni firma):

```json
{
  "iss": "http://localhost:8081/realms/playground",
  "aud": ["playground-api", "account"],
  "azp": "playground-client",
  "preferred_username": "admin",
  "realm_access": {
    "roles": ["ADMIN"]
  },
  "scope": "openid profile email"
}
```

Spring Security no convierte automáticamente los roles anidados de Keycloak en authorities `ROLE_*`. Para resolverlo se ha implementado un `JwtAuthenticationConverter` personalizado que:

1. Obtiene el claim `realm_access`.
2. Extrae su colección `roles`.
3. Convierte cada rol en una `SimpleGrantedAuthority` con el prefijo `ROLE_`.
4. Establece `preferred_username` como claim del principal.

De esta forma, `ADMIN` se convierte en `ROLE_ADMIN`, compatible con `hasRole("ADMIN")` y `@PreAuthorize("hasRole('ADMIN')")`.

La implementación actual convierte los roles del realm. No incorpora los scopes como authorities `SCOPE_*` ni los roles específicos de otros clientes (`resource_access`).

## Tests

Ejecutar los tests:

```bash
mvn clean test
```

Se conservan los tests de JWT desarrollados durante las etapas anteriores para practicar la criptografía y la validación de tokens, incluyendo:

- Verificación de un JWT correctamente firmado.
- Rechazo de un JWT firmado con una clave diferente.
- Rechazo de un JWT expirado.
- Rechazo de un JWT cuyo payload se ha manipulado sin regenerar la firma.

La integración con Keycloak y las reglas de acceso descritas se han comprobado manualmente mediante Postman. Los tests automatizados existentes han pasado tras la migración a Keycloak.

## Consideraciones de seguridad

Este repositorio es un laboratorio de aprendizaje, no una configuración lista para producción.

- Keycloak se ejecuta en modo de desarrollo y utiliza HTTP local.
- Las contraseñas de ejemplo son exclusivamente para pruebas locales.
- No se deben versionar secretos reales, claves privadas ni tokens completos.
- Un JWT firmado no está necesariamente cifrado: su payload puede decodificarse sin verificar la firma.
- La API no utiliza sesiones HTTP para conservar el estado de autenticación. La sesión de SSO de Keycloak es independiente.
- CSRF se desactiva en el Resource Server porque el ejercicio utiliza Bearer Tokens enviados explícitamente en la cabecera HTTP, no credenciales de autenticación enviadas automáticamente mediante cookies.
- Para identificar usuarios de forma persistente en producción, es preferible utilizar el par `iss` y `sub` en lugar de un username modificable.
- La autorización de producción debería seguir el principio de mínimo privilegio y denegar por defecto rutas no previstas.

## Próximos pasos

- Client Credentials Flow para la comunicación máquina a máquina entre microservicios.
- Configuración y autorización mediante client roles y service accounts.
- Combinación de roles y scopes en el conversor de authorities.
- Tests de integración automatizados con Keycloak.

## Autor

**Rubén Marín** — [rmarintech](https://github.com/rmarintech)

# 🔐 Spring Security Playground

![Java 21](https://img.shields.io/badge/Java-21-E76F00?style=flat-square&logo=openjdk&logoColor=white)
![Spring Boot 4](https://img.shields.io/badge/Spring%20Boot-4-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![Spring Security 7](https://img.shields.io/badge/Spring%20Security-7-6DB33F?style=flat-square&logo=springsecurity&logoColor=white)
![Keycloak](https://img.shields.io/badge/Keycloak-IAM-4D4D4D?style=flat-square&logo=keycloak&logoColor=white)
![OAuth 2.0](https://img.shields.io/badge/OAuth%202.0-OIDC-2563EB?style=flat-square)
![Docker Compose](https://img.shields.io/badge/Docker-Compose-2496ED?style=flat-square&logo=docker&logoColor=white)

Proyecto práctico para profundizar en la seguridad de aplicaciones backend desarrolladas con **Java, Spring Boot y Spring Security**, desde los mecanismos básicos de autenticación hasta la integración con un servidor de autorización externo mediante OAuth 2.0 y OpenID Connect (OIDC).

El proyecto se ha desarrollado de forma incremental, manteniendo en el historial de Git las distintas etapas de aprendizaje. La configuración actual utiliza **Keycloak como servidor de autorización** y **Spring Boot como OAuth2 Resource Server**. Se han implementado y probado dos flujos de OAuth 2.0: **Authorization Code con PKCE**, para el acceso de usuarios, y **Client Credentials**, para la comunicación máquina a máquina (M2M).

## 🛠️ Tecnologías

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

## 📚 Evolución del proyecto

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

### 4. OAuth 2.0 y OpenID Connect con Keycloak: Authorization Code + PKCE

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

### 6. Comunicación entre microservicios: Client Credentials Flow

Se ha ampliado el laboratorio para simular la comunicación de un microservicio (`order-service`) con la API protegida, utilizando Postman como cliente técnico. No se ha implementado todavía un segundo microservicio Java.

- Configuración de un cliente confidencial en Keycloak y autenticación mediante `client_id` y `client_secret`.
- Habilitación de una cuenta de servicio (Service Account) sin intervención de usuarios humanos.
- Obtención de un Access Token mediante `grant_type=client_credentials` y autenticación HTTP Basic del cliente ante Keycloak.
- Identificación de la cuenta de servicio mediante `sub`, `azp`, `client_id` y `preferred_username`.
- Configuración de un Audience Mapper específico para `order-service`.
- Creación del rol de realm `SERVICE` y asignación a la cuenta de servicio.
- Reutilización del `JwtDecoder` y del conversor de roles existente, sin introducir una segunda cadena de filtros.
- Implementación del endpoint `/api/internal`, protegido mediante `hasRole("SERVICE")`.
- Separación de los permisos de usuarios humanos (`USER`, `ADMIN`) y cuentas de servicio (`SERVICE`).
- Comprobación de respuestas `401` cuando el token no está destinado a la API y `403` cuando carece del rol requerido.

## 🏗️ Arquitectura actual

Keycloak actúa como Authorization Server en ambos casos. Spring Boot recibe y valida los Access Tokens y aplica las mismas reglas de seguridad independientemente del flujo utilizado para obtenerlos.

### 👤 Caso 1. Acceso de usuarios: Authorization Code + PKCE

Un usuario (`admin` o `user`) se autentica en Keycloak mediante el cliente público `playground-client`. El cliente obtiene un Authorization Code y lo intercambia por los tokens, presentando el `code_verifier` correspondiente al `code_challenge` enviado al iniciar el flujo.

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

### 🤖 Caso 2. Acceso entre servicios: Client Credentials

El cliente confidencial `order-service` se autentica directamente ante Keycloak con sus propias credenciales. El Access Token representa a su cuenta de servicio, no a un usuario humano. No hay navegador, redirect URI, Authorization Code ni PKCE.

```mermaid
sequenceDiagram
    participant C as order-service (simulado con Postman)
    participant K as Keycloak (Authorization Server)
    participant R as Spring Boot (Resource Server)

    C->>K: POST /token + Basic Auth del cliente
    Note over C,K: grant_type=client_credentials
    Note over K: Autenticación del cliente y roles de Service Account
    K-->>C: Access Token (aud: playground-api, rol: SERVICE)
    C->>R: GET /api/internal + Bearer Access Token
    R->>K: Discovery y JWKS (cuando sea necesario)
    K-->>R: Metadatos y claves públicas
    Note over R: Validación JWT y comprobación de ROLE_SERVICE
    R-->>C: 200 OK
```

En este flujo, cuando el Access Token caduca, el cliente puede solicitar otro utilizando sus credenciales. En la configuración del laboratorio no se emiten Refresh Tokens ni ID Tokens para `order-service`.

### ⚖️ Comparación de los dos flujos

| Característica | Authorization Code + PKCE | Client Credentials |
| --- | --- | --- |
| Caso de uso | Acceso en nombre de un usuario | Acceso en nombre de una aplicación (M2M) |
| Cliente | `playground-client` | `order-service` |
| Tipo de cliente | Público | Confidencial |
| Autenticación | Login del usuario en Keycloak | Client ID y Client Secret |
| Navegador y redirect URI | Sí | No |
| Authorization Code y PKCE | Sí | No |
| Access Token | Sí | Sí |
| Refresh Token | Sí, en el laboratorio | No, en el laboratorio |
| ID Token | Sí, con el scope `openid` | No |
| Audience de la API | `playground-api` | `playground-api` |
| Principal de Spring Security | `admin` o `user` | `service-account-order-service` |
| Roles de aplicación | `ADMIN`, `USER` | `SERVICE` |

Ambos flujos comparten el mismo issuer, el mecanismo de firma y validación JWT y la conversión de roles en authorities. La diferencia es la identidad en cuyo nombre se solicita el token y los permisos que se le asignan.

### 🎟️ Tipos de token

| Token | Finalidad | Destinatario o uso |
| --- | --- | --- |
| Access Token | Autorizar el acceso a recursos protegidos | API / Resource Server |
| Refresh Token | Obtener nuevos Access Tokens sin repetir el login, mientras siga siendo válido | Endpoint de tokens de Keycloak |
| ID Token | Proporcionar al cliente información sobre la identidad autenticada | OAuth2/OIDC Client |

## 🚀 Puesta en marcha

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

Crear un realm llamado `playground` y los roles de realm `USER`, `ADMIN` y `SERVICE`. Los dos primeros se asignan a usuarios humanos y el tercero a la cuenta de servicio.

| Usuario | Contraseña de laboratorio | Rol de realm |
| --- | --- | --- |
| `user` | `1234` | `USER` |
| `admin` | `1234` | `ADMIN` |

Asignar a cada usuario su rol correspondiente y establecer la contraseña como no temporal. Estos usuarios pertenecen al realm `playground`, no al realm de administración `master`.

#### Cliente público: `playground-client` (Authorization Code + PKCE)

Crear un cliente OpenID Connect con la siguiente configuración:

| Parámetro | Valor |
| --- | --- |
| Client ID | `playground-client` |
| Client authentication | OFF (cliente público) |
| Standard flow | ON |
| Direct access grants | OFF |
| Implicit flow | OFF |
| Service account roles | OFF |
| PKCE | S256 |
| Valid redirect URIs | URL de callback exacta que utilice Postman |

Para el laboratorio con Postman puede utilizarse `https://oauth.pstmn.io/v1/browser-callback` o `https://oauth.pstmn.io/v1/callback`, según la configuración del cliente. Registrar únicamente la URL que corresponda al flujo utilizado.

#### Cliente confidencial: `order-service` (Client Credentials)

Crear otro cliente OpenID Connect en el mismo realm:

| Parámetro | Valor |
| --- | --- |
| Client ID | `order-service` |
| Client authentication | ON (cliente confidencial) |
| Authorization | OFF |
| Standard flow | OFF |
| Direct access grants | OFF |
| Implicit flow | OFF |
| Service account roles | ON |
| Device Authorization Grant / CIBA | OFF |
| Valid redirect URIs | Vacío |

En la pestaña **Credentials**, obtener el Client Secret generado por Keycloak. Mantenerlo fuera del código, del README y del repositorio.

En **Clients → order-service → Service account roles → Assign role**, seleccionar los roles de realm y asignar `SERVICE` a la cuenta de servicio. No asignarle `USER` ni `ADMIN`.

| Identidad | Tipo | Rol de aplicación |
| --- | --- | --- |
| `user` | Usuario humano | `USER` |
| `admin` | Usuario humano | `ADMIN` |
| `service-account-order-service` | Cuenta de servicio | `SERVICE` |

#### Audience Mapper para ambos clientes

En cada uno de los clientes, acceder a **Client scopes → scope dedicado → Mappers** y añadir un mapper de tipo `Audience`:

- `playground-client` → `playground-client-dedicated`.
- `order-service` → `order-service-dedicated`.

Utilizar la siguiente configuración en ambos mappers:

| Parámetro | Valor |
| --- | --- |
| Name | `playground-api-audience` |
| Included Client Audience | Vacío |
| Included Custom Audience | `playground-api` |
| Add to access token | ON |
| Add to ID token | OFF |

Los Access Tokens de ambos clientes deberán incluir `playground-api` en su claim `aud`, además de otras audiences que pueda añadir Keycloak (por ejemplo, `account`). El ID Token emitido en el flujo de usuarios seguirá destinado a `playground-client`.

Tras modificar un mapper o asignar roles, es necesario solicitar un Access Token nuevo: los tokens emitidos anteriormente no cambian. La ausencia de `playground-api` provoca un `401` en nuestra API, aunque el token proceda del realm correcto.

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

## 🔑 Obtener un Access Token con Postman

### 👤 Caso 1. Authorization Code + PKCE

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

### 🤖 Caso 2. Client Credentials

Crear una petición independiente en Postman para simular `order-service`:

```http
POST http://localhost:8081/realms/playground/protocol/openid-connect/token
Content-Type: application/x-www-form-urlencoded
```

En la pestaña **Authorization**, seleccionar **Basic Auth**:

| Parámetro | Valor |
| --- | --- |
| Username | `order-service` |
| Password | Client Secret de `order-service` |

Aquí HTTP Basic se utiliza para autenticar al cliente ante Keycloak, no para autenticar a un usuario en Spring Boot.

En **Body → x-www-form-urlencoded**, añadir:

| Key | Value |
| --- | --- |
| `grant_type` | `client_credentials` |

No enviar el cuerpo como JSON ni como `form-data`. En el laboratorio, una petición correcta devuelve `200 OK` con una respuesta similar a la siguiente:

```json
{
  "access_token": "<access_token>",
  "expires_in": 300,
  "refresh_expires_in": 0,
  "token_type": "Bearer",
  "scope": "profile email"
}
```

Copiar únicamente el valor de `access_token` en **Authorization → Bearer Token** de una petición a la API:

```http
GET http://localhost:8080/api/internal
Authorization: Bearer <access_token>
```

Respuesta esperada con un token vigente, audience correcta y rol `SERVICE`:

```text
Internal service information
```

Los Access Tokens del laboratorio tienen una duración de 300 segundos. Si un token caduca, volver a solicitarlo mediante el flujo que corresponda. El antiguo endpoint `POST /api/token` de Spring Boot ya no está disponible para emitir tokens.

### Endpoints de Keycloak

| Endpoint | URL relativa al realm `/realms/playground` |
| --- | --- |
| OpenID Connect Discovery | `/.well-known/openid-configuration` |
| Authorization | `/protocol/openid-connect/auth` |
| Token | `/protocol/openid-connect/token` |
| JWKS | `/protocol/openid-connect/certs` |

## 🛡️ API REST y autorización

| Método | Endpoint | Sin token | `USER` | `ADMIN` | `SERVICE` |
| --- | --- | --- | --- | --- | --- |
| GET | `/api/public` | 200 | 200 | 200 | 200 |
| GET | `/api/private` | 401 | 200 | 200 | 403 |
| GET | `/api/profile` | 401 | 200 | 200 | 403 |
| GET | `/api/admin` | 401 | 403 | 200 | 403 |
| GET | `/api/userinfo/user` | 401 | 200 | 200 | 403 |
| GET | `/api/userinfo/admin` | 401 | 403 | 200 | 403 |
| GET | `/api/internal` | 401 | 403 | 403 | 200 |

La tabla muestra el comportamiento esperado para estas identidades, con tokens válidos y roles no solapados. No implica que todas las combinaciones se hayan ejecutado manualmente; los resultados confirmados se detallan en la sección **Tests**.

### Endpoint protegido para servicios

Se ha añadido en `SecurityController`:

```java
@GetMapping("/api/internal")
public String internalEndpoint() {
    return "Internal service information";
}
```

En `SecurityConfig`, antes de la regla genérica `anyRequest()`:

```java
.requestMatchers("/api/internal").hasRole("SERVICE")
```

La autorización de este endpoint depende del rol `SERVICE`, no del grant type en sí. Por tanto, ni `ADMIN` ni `USER` conceden este acceso por sí solos. El aislamiento del laboratorio se consigue asignando `SERVICE` únicamente a la cuenta de servicio. No se está validando expresamente el grant type ni el identificador `azp` en esa regla.

La regla de `userinfo` sigue siendo la autorización a nivel de método descrita en la evolución del proyecto; para reforzar en producción el aislamiento completo de las rutas de usuarios, convendría exigir también `USER` o `ADMIN` cuando corresponda.

### Ejemplo de petición con un usuario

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

## 🔄 Conversión de claims de Keycloak

### 👤 Caso 1. Access Token de un usuario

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

### 🤖 Caso 2. Access Token de una cuenta de servicio

```json
{
  "iss": "http://localhost:8081/realms/playground",
  "aud": ["playground-api", "account"],
  "azp": "order-service",
  "client_id": "order-service",
  "preferred_username": "service-account-order-service",
  "realm_access": {
    "roles": ["SERVICE"]
  },
  "scope": "profile email"
}
```

En ambos ejemplos se han omitido claims y roles predeterminados que no son necesarios para explicar el ejercicio. El claim `sub` identifica de forma estable al usuario o a la cuenta de servicio en el realm; `azp` identifica al cliente que ha obtenido el token y `aud` a sus destinatarios previstos. No son conceptos equivalentes.

### Conversor común

Spring Security no convierte automáticamente los roles anidados de Keycloak en authorities `ROLE_*`. Para resolverlo se ha implementado un `JwtAuthenticationConverter` personalizado que:

1. Obtiene el claim `realm_access`.
2. Extrae su colección `roles`.
3. Convierte cada rol en una `SimpleGrantedAuthority` con el prefijo `ROLE_`.
4. Establece `preferred_username` como claim del principal.

De esta forma, `ADMIN`, `USER` y `SERVICE` se convierten en `ROLE_ADMIN`, `ROLE_USER` y `ROLE_SERVICE`, respectivamente. Son compatibles con `hasRole(...)` y con las anotaciones `@PreAuthorize`. El mismo conversor funciona con los tokens de ambos flujos, sin necesidad de implementar un conversor adicional para cuentas de servicio.

La implementación actual convierte los roles del realm. No incorpora los scopes como authorities `SCOPE_*` ni los roles específicos de otros clientes (`resource_access`).

## 🧪 Tests

Ejecutar los tests:

```bash
mvn clean test
```

Se conservan los tests de JWT desarrollados durante las etapas anteriores para practicar la criptografía y la validación de tokens, incluyendo:

- Verificación de un JWT correctamente firmado.
- Rechazo de un JWT firmado con una clave diferente.
- Rechazo de un JWT expirado.
- Rechazo de un JWT cuyo payload se ha manipulado sin regenerar la firma.

### ✅ Pruebas manuales con Postman

**Authorization Code + PKCE**

| Prueba | Resultado comprobado |
| --- | --- |
| `/api/profile` con token válido de Keycloak antes de adaptar el conversor de roles | 403 con restricción de roles; 200 con `authenticated()` |
| `/api/profile` con `admin` tras adaptar el conversor | 200, `ROLE_ADMIN` e información confidencial |
| `/api/profile` con `user` | 200, `ROLE_USER` sin información confidencial |
| `/api/admin` con `user` | 403 |
| `/api/userinfo/admin` con `user` | 403 |
| `/api/userinfo/user` con `user` | 200 |

**Client Credentials**

| Prueba | Resultado comprobado |
| --- | --- |
| Obtención del token con credenciales de `order-service` | 200 |
| `/api/profile` con token de `order-service` sin la audience `playground-api` | 401 |
| `/api/profile` tras añadir la audience, sin roles de usuario | 403 |
| `/api/internal` con `order-service` y `ROLE_SERVICE` | 200, `Internal service information` |
| `/api/internal` con `admin` | 403 |
| `/api/internal` con `user` | 403 |
| `/api/internal` sin token | 401 |

Las pruebas permiten distinguir entre un token rechazado durante la autenticación (`401`) y un token válido que no concede el permiso necesario (`403`). También confirman la separación de permisos en `/api/internal`.

Los tests automatizados existentes pasaron tras la migración inicial a Keycloak. Las comprobaciones de Client Credentials de esta ampliación son manuales; queda pendiente confirmar la nueva ejecución de `mvn clean test` e incorporar tests de integración automatizados que cubran ambos flujos.

## ⚠️ Consideraciones de seguridad

Este repositorio es un laboratorio de aprendizaje, no una configuración lista para producción.

- Keycloak se ejecuta en modo de desarrollo y utiliza HTTP local.
- Las contraseñas de ejemplo son exclusivamente para pruebas locales.
- No se deben versionar secretos reales, claves privadas ni tokens completos. El Client Secret de `order-service` se debe proteger y rotar si se expone; en producción debe gestionarse mediante un almacén de secretos.
- Los Bearer Tokens conceden acceso a quien los posee mientras sean válidos. Utilizar HTTPS fuera del entorno local y evitar registrarlos en logs o compartirlos.
- En Client Credentials, el servicio debe solicitar tokens con sus propias credenciales, reutilizarlos mientras sean válidos y renovarlos antes de caducar; no necesita iniciar sesión como un usuario.
- En producción, utilizar roles o scopes específicos de cada API y operación, limitar las audiences y aplicar el mínimo privilegio a las cuentas de servicio. El rol de realm `SERVICE` es una simplificación didáctica.
- Un JWT firmado no está necesariamente cifrado: su payload puede decodificarse sin verificar la firma.
- La API no utiliza sesiones HTTP para conservar el estado de autenticación. La sesión de SSO de Keycloak es independiente.
- CSRF se desactiva en el Resource Server porque el ejercicio utiliza Bearer Tokens enviados explícitamente en la cabecera HTTP, no credenciales de autenticación enviadas automáticamente mediante cookies.
- Para identificar usuarios de forma persistente en producción, es preferible utilizar el par `iss` y `sub` en lugar de un username modificable.
- La autorización de producción debería seguir el principio de mínimo privilegio y denegar por defecto rutas no previstas.

## 🗺️ Próximos pasos

- Implementar un segundo microservicio Java que obtenga y reutilice Access Tokens mediante Spring Security OAuth2 Client y Client Credentials, y consuma `/api/internal` sin intervención de Postman.
- Practicar la autorización mediante client roles (`resource_access`) y permisos específicos por microservicio, además de los roles de realm ya utilizados.
- Combinar roles y scopes en el conversor de authorities.
- Revisar las rutas y aplicar una política explícita de denegación por defecto y separación de permisos entre usuarios y servicios.
- Automatizar las pruebas de integración de ambos flujos con Keycloak.
- Facilitar la reproducción del laboratorio mediante una exportación del realm sin secretos reales.

## 👨‍💻 Autor

**Rubén Marín** — [rmarintech](https://github.com/rmarintech)

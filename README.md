# 🔐 Spring Security Playground

![Java 21](https://img.shields.io/badge/Java-21-E76F00?style=flat-square&logo=openjdk&logoColor=white)
![Spring Boot 4](https://img.shields.io/badge/Spring%20Boot-4-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![Spring Security 7](https://img.shields.io/badge/Spring%20Security-7-6DB33F?style=flat-square&logo=springsecurity&logoColor=white)
![Keycloak](https://img.shields.io/badge/Keycloak-IAM-4D4D4D?style=flat-square&logo=keycloak&logoColor=white)
![OAuth 2.0](https://img.shields.io/badge/OAuth%202.0-OIDC-2563EB?style=flat-square)
![Docker Compose](https://img.shields.io/badge/Docker-Compose-2496ED?style=flat-square&logo=docker&logoColor=white)

Proyecto práctico para profundizar en la seguridad de aplicaciones backend desarrolladas con **Java, Spring Boot y Spring Security**, desde los mecanismos básicos de autenticación hasta la integración con un servidor de autorización externo mediante OAuth 2.0 y OpenID Connect (OIDC).

El proyecto se ha desarrollado de forma incremental, manteniendo en el historial de Git las distintas etapas de aprendizaje. La configuración actual utiliza **Keycloak como servidor de autorización** y dos aplicaciones Spring Boot independientes: `spring-security-playground` como **OAuth2 Resource Server** y `order-service` como **OAuth2 Client y Resource Server simultáneamente**. Se han implementado y probado dos flujos de OAuth 2.0: **Authorization Code con PKCE**, para el acceso de usuarios, y **Client Credentials**, para la comunicación máquina a máquina (M2M).

## 🛠️ Tecnologías

- Java 21
- Spring Boot 4
- Spring Security 7
- Spring Security OAuth2 Resource Server
- Spring Security OAuth2 Client
- RestClient y `OAuth2ClientHttpRequestInterceptor`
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

En una primera etapa se simuló la comunicación de un microservicio (`order-service`) con la API protegida utilizando Postman como cliente técnico. Posteriormente se implementó el microservicio Java real, conservando las pruebas manuales como referencia.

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

### 7. Comunicación M2M automatizada con Spring Security OAuth2 Client

Se ha creado `order-service` como una segunda aplicación Spring Boot dentro del mismo repositorio Git, con su propio `pom.xml` y puerto `8082`. No se ha convertido el repositorio en un proyecto Maven multimódulo.

- Configuración de `ClientRegistration` mediante YAML y descubrimiento de los endpoints de Keycloak mediante `issuer-uri`.
- Gestión del Client Secret mediante un fichero `secrets.yaml` local, excluido del repositorio con `.gitignore`.
- Configuración de `AuthorizedClientServiceOAuth2AuthorizedClientManager` y de un `OAuth2AuthorizedClientProvider` para Client Credentials.
- Obtención automática del token, almacenamiento en `OAuth2AuthorizedClientService` y reutilización mientras sea válido.
- Obtención bajo demanda de un nuevo Access Token cuando el anterior se acerca a su expiración, sin necesidad de Refresh Token.
- Prueba experimental de renovación con una duración de 90 segundos y un margen de seguridad de 60 segundos; restauración posterior a 300 segundos.
- Primera llamada mediante `RestClient` y `setBearerAuth()`; posterior automatización con `OAuth2ClientHttpRequestInterceptor`.
- Selección del registro OAuth2 y del principal mediante atributos de la petición saliente, usando una identidad estable de servicio.
- Separación de responsabilidades entre configuración OAuth2, configuración HTTP, cliente dedicado y controlador REST.
- Sustitución del `ApplicationRunner` experimental (`TokenRunner`) por una llamada bajo demanda desde `/api/orders/internal`.

### 8. Microservicio como OAuth2 Client y Resource Server

Se ha protegido también la API de entrada de `order-service`, que durante la fase experimental permitía temporalmente el acceso anónimo al endpoint de prueba.

- Incorporación de OAuth2 Resource Server a `order-service`, manteniendo OAuth2 Client.
- Configuración de un mismo issuer de confianza y audiences diferentes para ambas APIs: `order-api` y `playground-api`.
- Validación del JWT entrante, configuración stateless y reutilización del conversor de roles de Keycloak.
- Configuración del Audience Mapper `order-api-audience` en el cliente público `playground-client`, que es el cliente que solicita los tokens de usuario.
- Comprobación de que un token sin la audience requerida recibe `401`, aunque se haya emitido en el realm correcto.
- Comprobación del acceso a `order-service` con un token de usuario válido y de la comunicación saliente con un token distinto que representa a la cuenta de servicio.

El token entrante no se propaga al siguiente microservicio. El interceptor solicita o reutiliza un token propio de `order-service` mediante Client Credentials. La propagación del token original (Token Relay) queda como siguiente ejercicio.

## 🏗️ Arquitectura actual

Keycloak actúa como Authorization Server para los dos flujos. El laboratorio dispone de dos aplicaciones Spring Boot independientes:

| Componente | Puerto | Responsabilidad | Audience entrante |
| --- | --- | --- | --- |
| Keycloak | 8081 | Authorization Server | — |
| `spring-security-playground` | 8080 | OAuth2 Resource Server | `playground-api` |
| `order-service` | 8082 | OAuth2 Client y Resource Server | `order-api` |

```mermaid
flowchart LR
    U[Usuario / Postman] -->|Access Token de usuario| O[order-service :8082]
    U -->|Access Token de usuario| R[spring-security-playground :8080]
    U <-->|Authorization Code + PKCE| K[Keycloak :8081]
    O <-->|Client Credentials| K
    O -->|Access Token de servicio| R
    K -.->|JWKS| O
    K -.->|JWKS| R
```

La llamada directa del usuario a la API del puerto 8080 se conserva para practicar los permisos de usuario; la llamada desde `order-service` utiliza una identidad técnica independiente.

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
    participant C as order-service (OAuth2 Client)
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

En este flujo, cuando el Access Token caduca, el cliente puede solicitar otro utilizando sus credenciales. En la configuración del laboratorio no se emiten Refresh Tokens ni ID Tokens para `order-service`. La secuencia se probó inicialmente desde Postman; actualmente `OAuth2AuthorizedClientManager` y el interceptor de `RestClient` automatizan estas operaciones.

### 🔗 Caso 3. Petición de usuario y comunicación M2M encadenada

`order-service` valida el token del usuario antes de ejecutar la llamada al Resource Server. Para la petición saliente obtiene o reutiliza su propio token mediante Client Credentials.

```mermaid
sequenceDiagram
    actor U as Usuario / Postman
    participant K as Keycloak :8081
    participant O as order-service :8082
    participant R as Resource Server :8080
    U->>K: Authorization Code + PKCE
    K-->>U: Access Token de usuario (aud: order-api, playground-api)
    U->>O: GET /api/orders/internal + Bearer token de usuario
    Note over O: Valida firma, issuer, audience y expiracion
    O->>O: OrderController / InternalApiClient / RestClient
    alt No hay un token de servicio reutilizable
        O->>K: POST /token (client_credentials)
        K-->>O: Access Token de servicio (aud: playground-api, rol: SERVICE)
    else Token de servicio reutilizable
        Note over O: Recupera el token almacenado
    end
    O->>R: GET /api/internal + Bearer token de servicio
    Note over R: Valida JWT y ROLE_SERVICE
    R-->>O: 200 OK
    O-->>U: Internal service information
```

Los dos Access Tokens tienen identidades y permisos distintos. El Resource Server final identifica a `service-account-order-service`, no al usuario que inició la petición. No se transmiten al Resource Server las credenciales de Keycloak del cliente técnico.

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
| Audiences de las APIs en el laboratorio | `playground-api`, `order-api` | `playground-api` |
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

#### Audience Mappers y separación de destinatarios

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

Añadir un segundo mapper de tipo `Audience` **solo en `playground-client-dedicated`**:

| Parámetro | Valor |
| --- | --- |
| Name | `order-api-audience` |
| Included Client Audience | Vacío |
| Included Custom Audience | `order-api` |
| Add to access token | ON |
| Add to ID token | OFF |

| Cliente que solicita el token | Mappers de audience | Destinatarios de aplicación |
| --- | --- | --- |
| `playground-client` | `playground-api-audience`, `order-api-audience` | Ambas APIs |
| `order-service` | `playground-api-audience` | API del puerto 8080 |

El mapper se configura en el cliente que solicita el token, no necesariamente en el servicio destinatario. Añadir `order-api` únicamente al scope dedicado de `order-service` modificaría los tokens de su cuenta de servicio, no los tokens de los usuarios obtenidos con `playground-client`.

Tras modificar un mapper o asignar roles, es necesario solicitar un Access Token nuevo: los tokens emitidos anteriormente no cambian. La ausencia de la audience requerida provoca un `401` en el Resource Server correspondiente, aunque el token proceda del realm correcto. Mantener el Access Token Lifespan de `order-service` en 300 segundos para reproducir la configuración final.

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

### 5. Configurar y arrancar `order-service`

Estructura de los dos proyectos:

```text
spring-security-playground/
├── src/                      # Resource Server (8080)
├── pom.xml
├── docker-compose.yml
├── .gitignore
├── README.md
└── order-service/            # OAuth2 Client + Resource Server (8082)
    ├── pom.xml
    ├── secrets.yaml          # Local, excluido de Git
    └── src/
        └── main/
            ├── java/com/rubenmarin/orderservice/
            │   ├── OrderServiceApplication.java
            │   ├── config/
            │   │   ├── OAuth2ClientConfig.java
            │   │   ├── RestClientConfig.java
            │   │   └── SecurityConfig.java
            │   ├── client/InternalApiClient.java
            │   └── controller/OrderController.java
            └── resources/application.yaml
```

`order-service/src/main/resources/application.yaml` combina las propiedades de cliente y servidor:

```yaml
spring:
  application:
    name: order-service
  config:
    import: optional:file:./secrets.yaml
  security:
    oauth2:
      client:
        registration:
          order-service:
            provider: keycloak
            client-id: order-service
            client-secret: ${ORDER_SERVICE_CLIENT_SECRET}
            authorization-grant-type: client_credentials
            client-authentication-method: client_secret_basic
        provider:
          keycloak:
            issuer-uri: http://localhost:8081/realms/playground
      resourceserver:
        jwt:
          issuer-uri: http://localhost:8081/realms/playground
          audiences:
            - order-api
server:
  port: 8082
```

Crear `order-service/secrets.yaml` con el Client Secret obtenido de Keycloak (sustituir el valor de ejemplo localmente):

```yaml
ORDER_SERVICE_CLIENT_SECRET: "REEMPLAZAR_POR_EL_SECRETO_LOCAL"
```

El fichero debe permanecer fuera de `src/main/resources` para no empaquetarlo dentro del JAR. El `.gitignore` de la raíz contiene:

```gitignore
/order-service/secrets.yaml
```

Comprobar desde la raíz:

```bash
git check-ignore order-service/secrets.yaml
```

También es posible proporcionar `ORDER_SERVICE_CLIENT_SECRET` como variable de entorno, sin crear el fichero. El import es opcional, pero el secreto es necesario para autenticar al cliente.

Con Keycloak y la aplicación del puerto 8080 en ejecución, abrir otro terminal y arrancar el segundo proyecto:

```bash
cd order-service
mvn spring-boot:run
```

El directorio de trabajo debe ser `order-service` para que la ruta relativa del secreto se resuelva correctamente. En IntelliJ, configurar dicho directorio en la configuración de ejecución.

API de órdenes: <http://localhost:8082>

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

### 🔗 Caso 3. Acceder a ambos microservicios con un token de usuario

Obtener un token de `admin` o `user` mediante el caso 1, después de configurar el mapper `order-api-audience`. Enviar únicamente ese Access Token a `order-service`:

```http
GET http://localhost:8082/api/orders/internal
Authorization: Bearer <access_token_de_usuario>
```

Respuesta comprobada con un token válido de administrador:

```text
Internal service information
```

No se necesita enviar el Client Secret ni el Access Token de la cuenta de servicio desde Postman. `order-service` los gestiona internamente. Sin token, con un token caducado o sin `order-api` en `aud`, la petición se rechaza con `401`.

### Endpoints de Keycloak

| Endpoint | URL relativa al realm `/realms/playground` |
| --- | --- |
| OpenID Connect Discovery | `/.well-known/openid-configuration` |
| Authorization | `/protocol/openid-connect/auth` |
| Token | `/protocol/openid-connect/token` |
| JWKS | `/protocol/openid-connect/certs` |

## 🛡️ API REST y autorización

### Resource Server principal (`8080`)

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

### API de `order-service` (`8082`)

| Método | Endpoint | Sin token | Token sin `order-api` | Token de administrador válido |
| --- | --- | --- | --- | --- |
| GET | `/api/orders/internal` | 401 | 401 | 200 |

Se ha verificado la validación del token entrante y la incorporación del conversor de roles. La política de autorización propuesta para este endpoint es `hasAnyRole("ADMIN", "USER")` en lugar de `authenticated()`. Las pruebas manuales de esta etapa confirman el acceso del administrador y los rechazos de autenticación; no se ha registrado una nueva comprobación específica de todos los roles en esta API.

## ⚙️ Gestión automática de Access Tokens y comunicación HTTP

### Componentes de `order-service`

| Clase / componente | Responsabilidad |
| --- | --- |
| `OAuth2ClientConfig` | Configura el manager y el provider de Client Credentials. |
| `ClientRegistrationRepository` | Proporciona la configuración OAuth2 del cliente. |
| `OAuth2AuthorizedClientService` | Almacena y recupera los clientes autorizados con sus tokens (en memoria por defecto en este laboratorio). |
| `OAuth2AuthorizedClientManager` | Coordina la obtención, reutilización y renovación bajo demanda. |
| `RestClientConfig` | Configura el cliente HTTP y el interceptor OAuth2. |
| `SecurityConfig` | Valida JWT entrantes y aplica las reglas de acceso. |
| `InternalApiClient` | Encapsula la llamada al Resource Server del puerto 8080. |
| `OrderController` | Expone el endpoint de entrada y delega en `InternalApiClient`. |

El manager se configura con un provider de Client Credentials, independiente de la petición HTTP entrante:

```java
OAuth2AuthorizedClientProvider provider =
        OAuth2AuthorizedClientProviderBuilder.builder()
                .clientCredentials()
                .build();

AuthorizedClientServiceOAuth2AuthorizedClientManager manager =
        new AuthorizedClientServiceOAuth2AuthorizedClientManager(
                clientRegistrationRepository, authorizedClientService);
manager.setAuthorizedClientProvider(provider);
```

En `RestClientConfig`, el interceptor automatiza la obtención del token y añade la cabecera `Authorization: Bearer`:

```java
OAuth2ClientHttpRequestInterceptor interceptor =
        new OAuth2ClientHttpRequestInterceptor(authorizedClientManager);
interceptor.setPrincipalResolver(new RequestAttributePrincipalResolver());

return RestClient.builder()
        .baseUrl("http://localhost:8080")
        .requestInterceptor(interceptor)
        .build();
```

El código de `InternalApiClient` no gestiona directamente los tokens:

```java
public String getInternalInformation() {
    return restClient.get()
            .uri("/api/internal")
            .attributes(clientRegistrationId("order-service"))
            .attributes(principal("order-service"))
            .retrieve()
            .body(String.class);
}
```

Los métodos `clientRegistrationId` y `principal` se importan de `RequestAttributeClientRegistrationIdResolver` y `RequestAttributePrincipalResolver`, respectivamente. Identifican el registro OAuth2 y la identidad local a la que se asocia el token almacenado; no son cabeceras enviadas al Resource Server. El principal fijo permite reutilizar la identidad técnica incluso cuando diferentes usuarios acceden al controlador.

### Ciclo de vida del token

```mermaid
flowchart TD
    A[Peticion saliente mediante RestClient] --> B[Interceptor OAuth2]
    B --> C[OAuth2AuthorizedClientManager]
    C --> D{Token reutilizable?}
    D -->|Si| E[Recuperar token almacenado]
    D -->|No| F[Solicitar token a Keycloak]
    F --> G[Almacenar nuevo token]
    E --> H[Anadir Authorization Bearer]
    G --> H
    H --> I[Resource Server]
```

La renovación ocurre cuando se solicita autorización para una nueva petición, no mediante una tarea programada. El provider de Client Credentials utiliza un margen de seguridad de 60 segundos por defecto. Se comprobó experimentalmente con `TokenRunner` que un token válido se reutilizaba (`Same token: true`) y que, al reducir temporalmente su duración a 90 segundos y esperar 35 segundos, se obtenía otro (`Token renewed: true`). Después se restauraron los 300 segundos y se eliminó el runner temporal; no hay esperas artificiales en el flujo actual.

## 🔄 Conversión de claims de Keycloak

### 👤 Caso 1. Access Token de un usuario

Ejemplo simplificado del payload de un Access Token (sin datos sensibles ni firma):

```json
{
  "iss": "http://localhost:8081/realms/playground",
  "aud": ["playground-api", "order-api", "account"],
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

De esta forma, `ADMIN`, `USER` y `SERVICE` se convierten en `ROLE_ADMIN`, `ROLE_USER` y `ROLE_SERVICE`, respectivamente. Son compatibles con `hasRole(...)` y con las anotaciones `@PreAuthorize`. El mismo conversor funciona con los tokens de ambos flujos, sin necesidad de implementar un conversor adicional para cuentas de servicio. La lógica se ha reutilizado también en el `SecurityConfig` de `order-service`.

La implementación actual convierte los roles del realm. No incorpora los scopes como authorities `SCOPE_*` ni los roles específicos de otros clientes (`resource_access`).

## 🧪 Tests

Ejecutar los tests de los dos proyectos de forma independiente, desde la raíz del repositorio:

```bash
mvn clean test
cd order-service
mvn clean test
cd ..
```

Para las pruebas manuales de integración, mantener Keycloak y ambas aplicaciones en ejecución, con el secreto local configurado.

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

**Comunicación real entre microservicios y doble función de `order-service`**

| Prueba | Resultado comprobado |
| --- | --- |
| Arranque de `order-service` con configuración OAuth2 y secreto local | Correcto |
| Obtención del token mediante `OAuth2AuthorizedClientManager` | Correcto |
| Llamada mediante `RestClient` y Bearer explícito | `Internal service information` |
| Dos autorizaciones consecutivas con el mismo principal y token vigente | `Same token: true` |
| Renovación bajo demanda en el ejercicio de 90 segundos | `Token renewed: true` |
| Llamada mediante el interceptor, sin gestionar el token explícitamente | `Internal service information` |
| Llamada bajo demanda después de eliminar `TokenRunner` | 200 |
| `/api/orders/internal` sin token tras activar Resource Server | 401 |
| `/api/orders/internal` con token sin `order-api` | 401 |
| `/api/orders/internal` con nuevo token de administrador que incluye `order-api` | 200 |
| `/api/orders/internal` con token caducado y después con uno nuevo, tras incorporar el conversor | 401 y posteriormente 200 |

Los tests automatizados existentes pasaron tras la migración inicial a Keycloak. Las comprobaciones de las fases posteriores recogidas aquí son pruebas manuales y experimentos ejecutados desde Java; no se da por confirmada una ejecución automatizada reciente de ambas suites sin un resultado registrado. Queda pendiente incorporar tests de integración automatizados que cubran los dos flujos y la comunicación encadenada.

## ⚠️ Consideraciones de seguridad

Este repositorio es un laboratorio de aprendizaje, no una configuración lista para producción.

- Keycloak se ejecuta en modo de desarrollo y utiliza HTTP local.
- Las contraseñas de ejemplo son exclusivamente para pruebas locales.
- No se deben versionar secretos reales, claves privadas ni tokens completos. El Client Secret de `order-service` se debe proteger y rotar si se expone; en producción debe gestionarse mediante un almacén de secretos.
- Los Bearer Tokens conceden acceso a quien los posee mientras sean válidos. Utilizar HTTPS fuera del entorno local y evitar registrarlos en logs o compartirlos.
- En Client Credentials, el servicio debe solicitar tokens con sus propias credenciales, reutilizarlos mientras sean válidos y renovarlos antes de caducar; no necesita iniciar sesión como un usuario.
- En producción, utilizar roles o scopes específicos de cada API y operación, limitar las audiences y aplicar el mínimo privilegio a las cuentas de servicio. El rol de realm `SERVICE` es una simplificación didáctica.
- Un JWT firmado no está necesariamente cifrado: su payload puede decodificarse sin verificar la firma.
- Ambas APIs utilizan configuración stateless para autenticar peticiones mediante JWT. La sesión de SSO de Keycloak y el almacenamiento local de tokens salientes por el cliente OAuth2 son mecanismos independientes de las sesiones HTTP entrantes.
- El fichero local `secrets.yaml` está excluido de Git y del JAR, pero no está cifrado. Restringir el acceso al fichero y utilizar un gestor de secretos en producción.
- El endpoint de `order-service` ya no permite acceso anónimo. La autenticación del usuario y la autorización de la llamada saliente son responsabilidades distintas; el servicio debe comprobar que el usuario puede ejecutar la operación antes de usar sus propias credenciales.
- El interceptor OAuth2 debe utilizarse únicamente con destinos de confianza. No enviar el Bearer Token a URLs arbitrarias o proporcionadas por usuarios.
- En el laboratorio los tokens de usuario incluyen dos audiences para facilitar los ejercicios. En producción, limitar los destinatarios al mínimo necesario y valorar tokens específicos por API.
- CSRF se desactiva en el Resource Server porque el ejercicio utiliza Bearer Tokens enviados explícitamente en la cabecera HTTP, no credenciales de autenticación enviadas automáticamente mediante cookies.
- Para identificar usuarios de forma persistente en producción, es preferible utilizar el par `iss` y `sub` en lugar de un username modificable.
- La autorización de producción debería seguir el principio de mínimo privilegio y denegar por defecto rutas no previstas.

## 🗺️ Próximos pasos

- Implementar **Token Relay** como alternativa a Client Credentials para propagar la identidad del usuario al siguiente microservicio cuando corresponda; comparar ambos mecanismos y sus requisitos de audience y autorización.
- Confirmar la matriz completa de permisos en el endpoint de entrada de `order-service` y reforzar la autorización según el principio de mínimo privilegio.
- Practicar la autorización mediante client roles (`resource_access`) y permisos específicos por microservicio, además de los roles de realm ya utilizados.
- Combinar roles y scopes en el conversor de authorities.
- Revisar las rutas y aplicar una política explícita de denegación por defecto y separación de permisos entre usuarios y servicios.
- Automatizar las pruebas de integración de ambos flujos con Keycloak.
- Facilitar la reproducción del laboratorio mediante una exportación del realm sin secretos reales.

## 👨‍💻 Autor

**Rubén Marín** — [rmarintech](https://github.com/rmarintech)

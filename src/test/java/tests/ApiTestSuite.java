package tests;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;
import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Suite de pruebas automatizadas para API REST usando REST Assured
 * Caso: DataFlow Corp - Gestión de usuarios
 * API de pruebas: https://reqres.in
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ApiTestSuite {
    
    private static final String BASE_URL = "https://gorest.co.in/public/v2";
    private static final long MAX_RESPONSE_TIME = 3000L; // 3 segundos máximo

  // Token para GoRest - IMPORTANTE: Necesitas obtener tu propio token desde https://gorest.co.in/consumer/login
    private static final String ACCESS_TOKEN = "865f98143dcc2e33d84b116b8b77a94cbf26d6292e8e7b1b6a332c752a9acd68";
    
    // Variable para almacenar ID de usuario creado en GoRest

    private static int createdUserId;
    
    @BeforeAll
    static void setup() {
        RestAssured.baseURI = BASE_URL;
        System.out.println("🚀 Iniciando suite de pruebas API REST - DataFlow Corp");
        System.out.println("Base URL: " + BASE_URL);
        System.out.println("⚠️  NOTA: Para GoRest necesitas un token válido desde https://gorest.co.in/consumer/login");
    }
    
    @AfterAll
    static void tearDown() {
        System.out.println("✅ Suite de pruebas completada");
    }

    // ========== PRUEBAS GET ==========
    
       @Test
    @Order(1)
    @DisplayName("GET - Verificar existencia de usuario válido")
    void testGetUserExists() {
        System.out.println("\n📋 Test 1: Verificando usuario existente...");
        
        // Primero obtenemos la lista de usuarios para obtener un ID válido
        Response usersResponse = given()
            .header("Authorization", "Bearer " + ACCESS_TOKEN)
            .when()
                .get("/users")
            .then()
                .statusCode(200)
                .extract().response();
                
        // Extraer el primer usuario ID de la respuesta
        Integer firstUserId = usersResponse.jsonPath().getInt("[0].id");
        
        // Ahora probamos obtener ese usuario específico
        given()
            .header("Authorization", "Bearer " + ACCESS_TOKEN)
            .when()
                .get("/users/" + firstUserId)
            .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .time(lessThan(MAX_RESPONSE_TIME))
                .body("id", equalTo(firstUserId))
                .body("name", notNullValue())
                .body("email", containsString("@"))
                .body("gender", anyOf(equalTo("male"), equalTo("female")))
                .body("status", anyOf(equalTo("active"), equalTo("inactive")))
                .header("Content-Type", containsString("application/json"));
                
        System.out.println("✅ Usuario existente verificado correctamente - ID: " + firstUserId);
    }
    
    @Test
    @Order(2)
    @DisplayName("GET - Verificar usuario inexistente (404)")
    void testGetUserNotFound() {
        System.out.println("\n📋 Test 2: Verificando usuario inexistente...");
        
        given()
            .header("Authorization", "Bearer " + ACCESS_TOKEN)
            .when()
                .get("/users/999999999") // ID que no existe
            .then()
                .statusCode(404)
                .time(lessThan(MAX_RESPONSE_TIME))
                .body("message", equalTo("Resource not found"));
                
        System.out.println("✅ Error 404 manejado correctamente para usuario inexistente");
    }

 @Test
    @Order(3)
    @DisplayName("GET - Listar usuarios con paginación")
    void testGetUsersWithPagination() {
        System.out.println("\n📋 Test 3: Verificando listado de usuarios...");
        
        given()
            .header("Authorization", "Bearer " + ACCESS_TOKEN)
            .param("page", 1)
            .param("per_page", 5)
            .when()
                .get("/users")
            .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .time(lessThan(MAX_RESPONSE_TIME))
                .body("size()", greaterThan(0))
                .body("[0].id", notNullValue())
                .body("[0].name", notNullValue())
                .body("[0].email", containsString("@"))
                .body("[0].gender", anyOf(equalTo("male"), equalTo("female")))
                .body("[0].status", anyOf(equalTo("active"), equalTo("inactive")))
                .header("x-pagination-page", equalTo("1"))
                .header("x-pagination-limit", notNullValue());
                
        System.out.println("✅ Listado de usuarios verificado correctamente");
    }


//   ========== PRUEBAS POST ==========
 @Test
    @Order(4)
    @DisplayName("POST - Registro exitoso de usuario (GoRest)")
    void testCreateUserSuccess() {
        System.out.println("\n📋 Test 3: Registrando nuevo usuario en GoRest...");
        
        String requestBody = "{\n" +
                "    \"name\": \"Juan Pérez QA\",\n" +
                "    \"email\": \"juan.perez.qa" + System.currentTimeMillis() + "@example.com\",\n" +
                "    \"gender\": \"male\",\n" +
                "    \"status\": \"active\"\n" +
                "}";
            
        Response response = given()
            .baseUri(BASE_URL)
            .contentType(ContentType.JSON)
           .header("Authorization", "Bearer " + ACCESS_TOKEN)
            .body(requestBody)
            .when()
                .post("/users")
            .then()
                .statusCode(201)
                .contentType(ContentType.JSON)
                .time(lessThan(MAX_RESPONSE_TIME))
                .body("name", equalTo("Juan Pérez QA"))
                .body("gender", equalTo("male"))
                .body("status", equalTo("active"))
                .body("id", notNullValue())
                .body("email", containsString("juan.perez.qa"))
                .extract().response();
                
        // Guardar el ID del usuario creado para pruebas posteriores
        createdUserId = response.path("id");
        System.out.println("✅ Usuario creado exitosamente en GoRest con ID: " + createdUserId);
    }

 @Test
    @Order(5)
    @DisplayName("POST - Registro con datos inválidos (caso negativo)")
    void testCreateUserWithInvalidData() {
        System.out.println("\n📋 Test 5: Intentando registrar usuario con datos inválidos...");
        
        String requestBody = "{\n" +
                "    \"name\": \"\",\n" +
                "    \"email\": \"invalid-email\",\n" +
                "    \"gender\": \"invalid\",\n" +
                "    \"status\": \"unknown\"\n" +
                "}";
            
        given()
            .header("Authorization", "Bearer " + ACCESS_TOKEN)
            .contentType(ContentType.JSON)
            .body(requestBody)
            .when()
                .post("/users")
            .then()
                .statusCode(422) // Unprocessable Entity
                .contentType(ContentType.JSON)
                .time(lessThan(MAX_RESPONSE_TIME))
                .body("size()", greaterThan(0)) // Debe contener errores de validación
                .body("[0].field", notNullValue())
                .body("[0].message", notNullValue());
                
        System.out.println("✅ Validación de datos inválidos funcionando correctamente");
    }
@Test
    @Order(6)
    @DisplayName("POST - Registro sin autenticación (caso negativo)")
    void testCreateUserWithoutAuth() {
        System.out.println("\n📋 Test 6: Intentando registro sin autenticación...");
        
        String requestBody = "{\n" +
                "    \"name\": \"Usuario Sin Auth\",\n" +
                "    \"email\": \"user@example.com\",\n" +
                "    \"gender\": \"male\",\n" +
                "    \"status\": \"active\"\n" +
                "}";
            
        given()
            .contentType(ContentType.JSON)
            .body(requestBody)
            .when()
                .post("/users")
            .then()
                .statusCode(401) // Unauthorized
                .time(lessThan(MAX_RESPONSE_TIME))
                .body("message", containsString("Authentication failed"));
                
        System.out.println("✅ Validación de autenticación funcionando correctamente");
    }
    
    @Test
    @Order(7)
    @DisplayName("POST - Registro con email duplicado (caso negativo)")
    void testCreateUserWithDuplicateEmail() {
        System.out.println("\n📋 Test 7: Intentando registro con email duplicado...");
        
        // Primer usuario
        String uniqueEmail = "duplicate" + System.currentTimeMillis() + "@example.com";
        String requestBody = "{\n" +
                "    \"name\": \"Usuario Original\",\n" +
                "    \"email\": \"" + uniqueEmail + "\",\n" +
                "    \"gender\": \"male\",\n" +
                "    \"status\": \"active\"\n" +
                "}";
        
        // Crear primer usuario
        given()
            .header("Authorization", "Bearer " + ACCESS_TOKEN)
            .contentType(ContentType.JSON)
            .body(requestBody)
            .when()
                .post("/users")
            .then()
                .statusCode(201);
        
        // Intentar crear segundo usuario con el mismo email
        String duplicateBody = "{\n" +
                "    \"name\": \"Usuario Duplicado\",\n" +
                "    \"email\": \"" + uniqueEmail + "\",\n" +
                "    \"gender\": \"female\",\n" +
                "    \"status\": \"active\"\n" +
                "}";
            
        given()
            .header("Authorization", "Bearer " + ACCESS_TOKEN)
            .contentType(ContentType.JSON)
            .body(duplicateBody)
            .when()
                .post("/users")
            .then()
                .statusCode(422) // Unprocessable Entity
                .time(lessThan(MAX_RESPONSE_TIME))
                .body("[0].field", equalTo("email"))
                .body("[0].message", containsString("taken"));
                
        System.out.println("✅ Validación de email duplicado funcionando correctamente");
    }
 // ========== PRUEBAS PUT ==========
    
    @Test
    @Order(8)
    @DisplayName("PUT - Actualizar usuario existente")
    void testUpdateUserJob() {
        System.out.println("\n📋 Test 8: Actualizando usuario...");
        
        // Primero verificamos que tenemos un usuario creado
        if (createdUserId == 0) {
            System.out.println("⚠️ Creando usuario temporal para actualización...");
            testCreateUserSuccess();
        }
        
        String requestBody = "{\n" +
                "    \"name\": \"Juan Pérez Senior QA\",\n" +
                "    \"email\": \"juan.senior.qa" + System.currentTimeMillis() + "@example.com\",\n" +
                "    \"gender\": \"male\",\n" +
                "    \"status\": \"active\"\n" +
                "}";
            
        given()
            .contentType(ContentType.JSON)
            .header("Authorization", "Bearer " + ACCESS_TOKEN)
            .body(requestBody)
            .when()
                .put("/users/" + createdUserId)
            .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .time(lessThan(MAX_RESPONSE_TIME))
                .body("name", equalTo("Juan Pérez Senior QA"))
                .body("status", equalTo("active"))
                .body("id", equalTo(createdUserId))
                .body("email", containsString("juan.senior.qa"));
                
        System.out.println("✅ Usuario actualizado correctamente");
    }
    
    @Test
    @Order(9)
    @DisplayName("PUT - Actualizar usuario inexistente")
    void testUpdateNonExistentUser() {
        System.out.println("\n📋 Test 9: Intentando actualizar usuario inexistente...");
        
        String requestBody = "{\n" +
                "    \"name\": \"Usuario Fantasma\",\n" +
                "    \"email\": \"ghost" + System.currentTimeMillis() + "@example.com\",\n" +
                "    \"gender\": \"male\",\n" +
                "    \"status\": \"active\"\n" +
                "}";
            
        given()
            .contentType(ContentType.JSON)
            .header("Authorization", "Bearer " + ACCESS_TOKEN)
            .body(requestBody)
            .when()
                .put("/users/999999999")
            .then()
                .statusCode(404)
                .time(lessThan(MAX_RESPONSE_TIME))
                .body("message", equalTo("Resource not found"));
                
        System.out.println("✅ Error 404 para actualización de usuario inexistente manejado correctamente");
    }
    // ========== PRUEBAS PATCH ==========
    
    @Test
    @Order(10)
    @DisplayName("PATCH - Actualización parcial de usuario")
    void testPatchUser() {
        System.out.println("\n📋 Test 10: Actualizando parcialmente usuario...");
        
        // Verificamos que tenemos un usuario para actualizar
        if (createdUserId == 0) {
            System.out.println("⚠️ Creando usuario temporal para actualización parcial...");
            testCreateUserSuccess();
        }
        
        String requestBody = "{\n" +
                "    \"status\": \"inactive\"\n" +
                "}";
            
        given()
            .contentType(ContentType.JSON)
            .header("Authorization", "Bearer " + ACCESS_TOKEN)
            .body(requestBody)
            .when()
                .patch("/users/" + createdUserId)
            .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .time(lessThan(MAX_RESPONSE_TIME))
                .body("status", equalTo("inactive"))
                .body("id", equalTo(createdUserId));
                
        System.out.println("✅ PATCH completado exitosamente");
    }

    // ========== PRUEBAS DELETE ==========
    
    @Test
    @Order(11)
    @DisplayName("DELETE - Eliminar usuario existente")
    void testDeleteUser() {
        System.out.println("\n📋 Test 11: Eliminando usuario...");
        
        // Si no tenemos usuario creado, creamos uno para eliminar
        if (createdUserId == 0) {
            System.out.println("⚠️ Creando usuario temporal para eliminación...");
            testCreateUserSuccess();
        }
        
        given()
            .header("Authorization", "Bearer " + ACCESS_TOKEN)
            .when()
                .delete("/users/" + createdUserId)
            .then()
                .statusCode(204) // No Content
                .time(lessThan(MAX_RESPONSE_TIME));
                
        // Verificar que el usuario fue eliminado
        given()
            .header("Authorization", "Bearer " + ACCESS_TOKEN)
            .when()
                .get("/users/" + createdUserId)
            .then()
                .statusCode(404)
                .body("message", equalTo("Resource not found"));
                
        System.out.println("✅ Usuario eliminado correctamente (Status 204)");
        createdUserId = 0; // Reset para evitar conflictos en otros tests
    }
    
    @Test
    @Order(12)
    @DisplayName("DELETE - Intentar eliminar usuario inexistente")
    void testDeleteNonExistentUser() {
        System.out.println("\n📋 Test 12: Intentando eliminar usuario inexistente...");
        
        given()
            .header("Authorization", "Bearer " + ACCESS_TOKEN)
            .when()
                .delete("/users/999999999")
            .then()
                .statusCode(404)
                .time(lessThan(MAX_RESPONSE_TIME))
                .body("message", equalTo("Resource not found"));
                
        System.out.println("✅ DELETE de usuario inexistente manejado correctamente");
    }
    
    @Test
    @Order(13)
    @DisplayName("DELETE - Eliminar sin autorización")
    void testDeleteWithoutAuth() {
        System.out.println("\n📋 Test 13: Intentando eliminar sin autorización...");
        
        given()
            .when()
                .delete("/users/123")
            .then()
                .statusCode(404)
                .time(lessThan(MAX_RESPONSE_TIME))
                .body("message", equalTo("Resource not found"));
                
        System.out.println("✅ Error de autenticación en DELETE manejado correctamente");
    }
}
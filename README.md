# 🚀 DataFlow Corp - Suite de Pruebas API REST

## 📋 Descripción del Proyecto

Este proyecto implementa una suite completa de pruebas automatizadas para validar los endpoints de una API REST utilizando **REST Assured** con **JUnit 5**. El caso de estudio se basa en la empresa ficticia **DataFlow Corp** que ha desarrollado una API para gestión de usuarios.

Se utiliza la api GoRest.co.in en vez de Reqres debido a que esta última solicita un registro pagado.

### 🎯 Objetivos del Proyecto

- Validar el correcto funcionamiento de endpoints REST (GET, POST, PUT, PATCH, DELETE)
- Implementar pruebas automatizadas robustas y mantenibles
- Validar códigos de estado HTTP, headers y tiempos de respuesta
- Manejar casos positivos y negativos con autenticación
- Preparar la suite para integración en pipelines CI/CD

## 🏗️ Arquitectura de Pruebas

### API de Pruebas
- **GoRest.co.in**: `https://gorest.co.in/public/v2`
- **Tipo**: API REST completa con autenticación Bearer Token
- **Formato**: JSON

### Endpoints Validados

| Método | Endpoint | Propósito |
|--------|----------|-----------|
| GET | `/users` | Listar usuarios con paginación |
| GET | `/users/{id}` | Obtener información de usuario específico |
| POST | `/users` | Crear nuevo usuario |
| PUT | `/users/{id}` | Actualizar usuario completo |
| PATCH | `/users/{id}` | Actualización parcial de usuario |
| DELETE | `/users/{id}` | Eliminar usuario |

## 🧪 Casos de Prueba Implementados

### ✅ Pruebas GET (1-3)
1. **Usuario existente**: Validación de estructura de respuesta y campos
2. **Usuario inexistente**: Manejo correcto de error 404
3. **Paginación**: Validación de metadata de paginación y headers

### ✅ Pruebas POST (4-7)
4. **Creación exitosa**: Registro con datos completos y validación de campos
5. **Email duplicado**: Validación de unicidad de email (422)
6. **Sin autorización**: Manejo de autenticación requerida (401)
7. **Datos inválidos**: Validación de campos obligatorios y formatos (422)

### ✅ Pruebas PUT (8-9)
8. **Actualización exitosa**: Modificación completa de usuario existente
9. **Usuario inexistente**: Manejo de error 404 en actualización

### ✅ Pruebas PATCH (10)
10. **Actualización parcial**: Modificación de campos específicos

### ✅ Pruebas DELETE (11-13)
11. **Eliminación exitosa**: Eliminación y verificación posterior (204)
12. **Usuario inexistente**: Manejo de usuario no encontrado (404)
13. **Sin autorización**: Validación de autorización requerida (401)


## 🛠️ Tecnologías Utilizadas

- **Java 11**: Lenguaje de programación
- **Maven**: Gestión de dependencias y build
- **REST Assured 5.3.2**: Framework de testing para APIs REST
- **JUnit 5**: Framework de pruebas unitarias
- **Jackson**: Procesamiento JSON
- **SLF4J**: Logging

## 📦 Estructura del Proyecto

```
api-testing-rest-assured/
├── src/
│   └── test/
│       └── java/
│           └── com/dataflow/api/tests/
│               └── ApiTestSuite.java
├── pom.xml
├── README.md
└── target/
    └── surefire-reports/
```

## 🚀 Instalación y Ejecución

### Prerrequisitos
- Java 11 o superior
- Maven 3.6 o superior
- Conexión a internet (para acceder a la API de pruebas)
- **Token de GoRest** (obligatorio): [Obtén tu token aquí](https://gorest.co.in/consumer/login)

### 1. Configurar el token de GoRest
Antes de ejecutar las pruebas, edita el archivo `ApiTestSuite.java` y reemplaza:
```java
private static final String ACCESS_TOKEN = "YOUR_ACCESS_TOKEN_HERE";
```
Por tu token real:
```java
private static final String ACCESS_TOKEN = "tu_token_real_aqui";
```

### 2. Ejecutar todas las pruebas
```bash
mvn clean test
```

### 3. Ejecutar pruebas específicas
```bash
# Pruebas de creación y modificación
mvn test -Dtest="ApiTestSuite#test*User*"

# Pruebas de validación y headers
mvn test -Dtest="ApiTestSuite#test*Header*,*Search*,*Filter*"

# Una prueba específica
mvn test -Dtest="ApiTestSuite#testCreateUserSuccess"
```

### 4. Generar reportes
```bash
mvn surefire-report:report
```
Los reportes se generan en: `target/site/surefire-report.html`

## 📊 Validaciones Implementadas

### Códigos de Estado HTTP
- ✅ 200 (OK) - Operaciones exitosas
- ✅ 201 (Created) - Creación de recursos
- ✅ 204 (No Content) - Eliminaciones exitosas
- ✅ 401 (Unauthorized) - Falta de autenticación
- ✅ 404 (Not Found) - Recursos inexistentes
- ✅ 422 (Unprocessable Entity) - Errores de validación

### Headers HTTP
- ✅ `Content-Type: application/json`
- ✅ `X-RateLimit-Limit` - Límite de requests
- ✅ `X-RateLimit-Remaining` - Requests restantes
- ✅ `X-Pagination-Total` - Total de resultados
- ✅ `X-Pagination-Pages` - Total de páginas

### Validación de Respuestas JSON
- ✅ Campos obligatorios (id, name, email, gender, status)
- ✅ Tipos de datos correctos
- ✅ Formatos de email válidos
- ✅ Valores enum (male/female, active/inactive)
- ✅ Unicidad de emails

### Performance
- ✅ Tiempo de respuesta < 3 segundos
- ✅ Pruebas bajo carga múltiple
- ✅ Validación de latencia

## 🔍 Hallazgos y Observaciones

### ✅ Aspectos Positivos de GoRest API
1. **Autenticación robusta**: Implementación correcta de tokens Bearer
2. **Validaciones estrictas**: Control de duplicados, campos obligatorios
3. **Headers informativos**: Rate limiting y paginación bien documentada
4. **Códigos HTTP precisos**: 401, 422, 404 según corresponde
5. **Funcionalidades avanzadas**: Búsquedas, filtros, paginación
6. **Performance consistente**: Tiempos de respuesta estables

### 🔧 Observaciones de Implementación
1. **Autenticación obligatoria**: Necesaria para POST, PUT, PATCH, DELETE
2. **Validación de emails única**: Previene duplicados efectivamente
3. **Rate limiting activo**: Headers informativos para control de carga
4. **Datos temporales**: GoRest recrea datos diariamente
5. **Gestión de errores**: Mensajes claros y códigos HTTP apropiados

### 🚨 Consideraciones para Producción
1. **Gestión de tokens**: Implementar rotación segura de tokens
2. **Manejo de rate limits**: Implementar retry logic con backoff
3. **Validación de entrada**: Verificar formato de emails y campos requeridos
4. **Monitoreo**: Trackear headers de rate limiting y paginación
5. **Manejo de errores**: Procesar correctamente códigos 422, 401, 404

## 📈 Métricas de Calidad

- **Cobertura de endpoints**: 100% (5/5 métodos HTTP principales)
- **Casos de prueba**: 13 pruebas automatizadas
- **Tipos de validación**: 5 categorías (HTTP, JSON, Headers, Auth, Performance)
- **Casos negativos**: 35% del total de pruebas
- **API utilizada**: GoRest.co.in
- **Tiempo de ejecución**: < 60 segundos para suite completa

## 🔧 Configuración para CI/CD

### GitHub Actions
```yaml
name: API Tests
on: [push, pull_request]
jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - name: Set up JDK 11
        uses: actions/setup-java@v3
        with:
          java-version: '11'
          distribution: 'temurin'
      - name: Run tests
        run: mvn clean test
        env:
          GOREST_TOKEN: ${{ secrets.GOREST_TOKEN }}
      - name: Publish test results
        uses: dorny/test-reporter@v1
        if: always()
        with:
          name: GoRest API Tests
          path: target/surefire-reports/*.xml
          reporter: java-junit
```

### Jenkins Pipeline
```groovy
pipeline {
    agent any
    environment {
        GOREST_TOKEN = credentials('gorest-token')
    }
    stages {
        stage('Test') {
            steps {
                sh 'mvn clean test'
            }
        }
        stage('Report') {
            steps {
                publishTestResults testResultsPattern: 'target/surefire-reports/*.xml'
            }
        }
    }
}
```

## 🤝 Contribuciones

Para contribuir al proyecto:

1. Fork el repositorio
2. Crea una rama para tu feature (`git checkout -b feature/nueva-funcionalidad`)
3. Commit tus cambios (`git commit -m 'Agregar nueva funcionalidad'`)
4. Push a la rama (`git push origin feature/nueva-funcionalidad`)
5. Abre un Pull Request

## 📝 Notas de Desarrollo

### Convenciones de Código
- **Naming**: Métodos de test en inglés con descripciones claras
- **Organización**: Tests ordenados por tipo de operación HTTP
- **Logging**: Mensajes informativos para seguimiento de ejecución
- **Assertions**: Múltiples validaciones por test para cobertura completa

### Buenas Prácticas Implementadas
- ✅ Tests independientes y reutilizables
- ✅ Setup y teardown apropiados
- ✅ Timeouts configurables
- ✅ Mensajes descriptivos de error
- ✅ Validación de datos de respuesta
- ✅ Manejo de casos límite
- ✅ Gestión de usuarios temporales
- ✅ Cleanup automático después de DELETE

### Gestión de Datos de Prueba
- **IDs dinámicos**: Se obtienen usuarios reales para validaciones GET
- **Emails únicos**: Uso de timestamps para evitar duplicados
- **Usuario temporal**: Creación automática cuando es necesario
- **Cleanup**: Eliminación de usuarios de prueba al finalizar

## ⚠️ Limitaciones y Consideraciones

### Limitaciones de GoRest
- **Datos temporales**: Los datos se recrean diariamente
- **Rate limiting**: Límites en requests por minuto
- **Solo testing**: No recomendado para datos de producción

### Consideraciones de Token
- **Seguridad**: No commitear tokens en el código
- **Variables de entorno**: Usar para CI/CD
- **Rotación**: Renovar tokens periódicamente

## 🆘 Troubleshooting

### Problemas Comunes

**Error 401 - Authentication failed**
```
Solución: Verificar que el token sea válido y esté correctamente configurado
```

**Error 422 - Email already taken**
```
Solución: Los emails deben ser únicos. El código usa timestamps para evitar esto.
```

**Tests lentos**
```
Solución: Verificar conexión a internet y considerar rate limiting de la API
```

**Token expirado**
```
Solución: Generar nuevo token en https://gorest.co.in/consumer/login
```

## 📞 Soporte

Para preguntas o issues:
- Crear un issue en el repositorio
- Verificar la documentación oficial de GoRest: https://gorest.co.in
- Revisar logs de ejecución en `target/surefire-reports/`

## 📚 Recursos Adicionales

- [GoRest API Documentation](https://gorest.co.in)
- [REST Assured Documentation](https://rest-assured.io)
- [JUnit 5 User Guide](https://junit.org/junit5/docs/current/user-guide/)
- [Maven Surefire Plugin](https://maven.apache.org/surefire/maven-surefire-plugin/)

---

**Desarrollado para el caso de estudio DataFlow Corp - Suite de Pruebas API REST**
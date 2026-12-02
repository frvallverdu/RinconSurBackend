# Backend de Rincón Sur

API REST del sistema de registro y segmentación de ingresos de la tienda Rincón Sur. El backend está desarrollado con Java 21 y Spring Boot; guarda usuarios e ingresos en MySQL y protege las rutas con Spring Security y JWT.

## Integrantes

- Francisco Vallverdu
- Diego Ramos

## Funcionalidades

- Registrar cuentas de trabajador y autenticar usuarios.
- Crear el primer usuario ADMIN con variables de entorno cuando todavía no exista uno en la base.
- Consultar y actualizar el perfil autenticado.
- Registrar, listar, actualizar y eliminar ingresos.
- Permitir que ADMIN liste, edite, active, desactive y elimine usuarios.
- Proteger rutas mediante token JWT y validar que la cuenta siga activa y conserve el rol del token.
- Evitar ingresos duplicados cuando la app repite un envío offline, usando el ID local.

## Requisitos

- JDK 21.
- MySQL iniciado.
- PowerShell o una terminal equivalente.

La configuración actual de MySQL está en src/main/resources/application.properties:

- Host y puerto: localhost:3306.
- Base de datos: rincon_sur_db.
- Usuario configurado: root.
- Contraseña configurada actualmente: vacía.

Ajusta la URL, usuario y contraseña si tu instalación de MySQL usa otros datos. La URL crea la base automáticamente si no existe.

## Variables de entorno

El backend necesita tres valores configurados antes de iniciar:

| Variable | Para qué sirve |
|---|---|
| JWT_SECRET | Clave secreta del servidor para firmar y validar los JWT. Debe ser Base64 y representar al menos 32 bytes al decodificarse. |
| ADMIN_EMAIL | Correo del administrador inicial. Solo se usa para crear ese administrador si todavía no existe uno. |
| ADMIN_PASSWORD | Contraseña inicial del administrador. Se convierte en hash antes de guardarse en MySQL. |

### Configurarlas en PowerShell

Abre PowerShell en la carpeta del backend y ejecuta:

    $bytes = New-Object byte[] 32
    $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
    $rng.GetBytes($bytes)
    $env:JWT_SECRET = [Convert]::ToBase64String($bytes)
    $rng.Dispose()

    $env:ADMIN_EMAIL = "admin@admin.cl"
    $env:ADMIN_PASSWORD = "<elige-una-clave-para-el-admin>"

    .\mvnw.cmd spring-boot:run

Reemplaza el valor de ADMIN_PASSWORD por una contraseña que elijas. No compartas ni subas esa contraseña.

Guarda el valor Base64 generado para JWT_SECRET fuera del repositorio. En otra ventana de PowerShell, asigna el mismo valor guardado:

    $env:JWT_SECRET = "<pega-aqui-el-valor-Base64-guardado>"

No vuelvas a generar una clave en cada inicio: si cambia JWT_SECRET, los tokens que ya recibió la app dejan de ser válidos.

Las variables definidas con $env: duran mientras esa ventana de PowerShell permanezca abierta. Si la cierras, debes volver a configurarlas antes de iniciar el backend.

### Cómo se crea el administrador

- Si ya existe un usuario ADMIN en MySQL, el inicializador no crea otro.
- Si no existe y las dos variables ADMIN_EMAIL y ADMIN_PASSWORD tienen valor, crea la cuenta inicial.
- Si ambas están vacías, el backend avisa que no creó el administrador.
- Si solo una está configurada, el inicio falla para evitar una cuenta incompleta.
- Las cuentas creadas posteriormente mediante el endpoint de registro reciben el rol TRABAJADOR.

## Diferencia entre JWT_SECRET y el token

JWT_SECRET es una clave privada del backend. Se usa para firmar los tokens y comprobar que no fueron alterados. No se envía a la aplicación Android.

El token JWT se genera cuando una persona inicia sesión correctamente. La aplicación lo recibe en la respuesta y lo envía en las solicitudes protegidas mediante el encabezado Authorization: Bearer. El token puede cambiar o expirar; JWT_SECRET permanece configurado en el servidor.

No incluyas JWT_SECRET, contraseñas, tokens ni archivos de firma .jks en el repositorio.

## Endpoints

Las rutas de autenticación y administración están bajo estos controladores:

| Método | Ruta | Acceso |
|---|---|---|
| POST | /api/auth/login | Público |
| POST | /api/auth/registro | Público |
| GET | /api/auth/perfil | Usuario autenticado |
| PUT | /api/auth/perfil | Usuario autenticado |
| GET | /api/ingresos | Usuario autenticado |
| POST | /api/ingresos | Usuario autenticado |
| PUT | /api/ingresos/{id} | Usuario autenticado |
| DELETE | /api/ingresos/{id} | Usuario autenticado |
| GET | /api/admin/usuarios | ADMIN |
| PUT | /api/admin/usuarios/{id} | ADMIN |
| PATCH | /api/admin/usuarios/{id}/desactivar | ADMIN |
| PATCH | /api/admin/usuarios/{id}/activar | ADMIN |
| DELETE | /api/admin/usuarios/{id} | ADMIN |

La aplicación Android usa la dirección base del equipo que ejecuta el backend, en el puerto 8080. Por ejemplo, desde un teléfono en la misma Wi-Fi puede ser http://192.168.4.79:8080. En el emulador Android, la dirección al computador anfitrión es http://10.0.2.2:8080.

## Ejecutar

1. Inicia MySQL.
2. Abre PowerShell en la carpeta del backend.
3. Configura JWT_SECRET, ADMIN_EMAIL y ADMIN_PASSWORD siguiendo la sección anterior.
4. Ejecuta:

       .\mvnw.cmd spring-boot:run

5. Spring Boot inicia en el puerto 8080. Puedes revisar los mensajes de arranque en la consola.

Para crear el paquete de compilación:

    .\mvnw.cmd clean package

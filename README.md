# Tarea 4: Login y gestión de usuarios

Java (Swing y AWT) + MySQL por JDBC, con diseño estilo Invaultify, efectos de sonido y soft delete. Powered by Melvis Yael Comas.

## Qué hay en la carpeta

| Archivo / carpeta | Para qué sirve |
|---|---|
| `src/` | El código del programa, las imágenes y los sonidos. |
| `lib/mysql-connector-j-9.0.0.jar` | El conector de MySQL que dio el profesor. |
| `sql/crear_tablas.sql` | Crea la base `almacenitlafinal` con las tablas del diagrama del profesor. |
| `sql/actualizar_tablas.sql` | Agrega `created_at`, `updated_at` y `deleted_at` a unas tablas que ya existían. |
| `.env.example` | Ejemplo de los datos de conexión. Se copia como `.env` (que no se sube a GitHub). |
| `ejecutar.sh` | Compila y abre el programa. |

## Ejecutar (Terminal de Mac, en este orden)

**1. Encender MySQL**
```bash
brew services start mysql
```

**2. Crear la base de datos** (solo la primera vez)
```bash
mysql -u root < ~/Downloads/Tarea4GestionUsuarios/sql/crear_tablas.sql
```

**3. Crear el archivo .env** (solo la primera vez)
```bash
cp ~/Downloads/Tarea4GestionUsuarios/.env.example ~/Downloads/Tarea4GestionUsuarios/.env
```

**4. Ejecutar el programa**
```bash
~/Downloads/Tarea4GestionUsuarios/ejecutar.sh
```
Usuarios de ejemplo: `admin` / `admin123`, `juan.perez` / `juan123`.

## Soft delete

El botón ELIMINAR no borra la fila de MySQL: le pone la fecha en `deleted_at`.
El usuario deja de verse en el programa y ya no puede iniciar sesión, pero sus datos siguen en la tabla.
Para verlo:
```bash
mysql -u tarea4 -ptarea4 almacenitlafinal -e "SELECT idUser, UserName, created_at, updated_at, deleted_at FROM usuarios;"
```
También se puede ver en VS Code con la extensión SQLTools (conexión "almacenitlafinal (MySQL local)").

## Base de datos del profesor

El servidor `mysql-2773bfae-mysql-p1.g.aivencloud.com` ya no existe (el DNS responde que no se encuentra),
por eso el programa usa la base local, que tiene las mismas tablas y columnas.
Si el profesor da un servidor nuevo, solo se cambian las tres líneas del `.env`. El código no se toca.

## Subir a GitHub

```bash
cd ~/Downloads/Tarea4GestionUsuarios
git init
git add .
git status
git commit -m "Tarea 4: login y gestión de usuarios con Java Swing y MySQL"
git branch -M main
git remote add origin https://github.com/M3lvycm/Tarea4---P1.git
git push -u origin main
```
En `git status` el archivo `.env` NO debe aparecer (está en `.gitignore`).

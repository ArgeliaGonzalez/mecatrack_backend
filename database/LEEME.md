# Base de datos de MecaTrack

Ejecuta los scripts en SQL Server, en este orden (SSMS o Azure Data Studio):

1. `mecatrack_schema.sql`  – crea la base `MecaTrackDB` y las tablas.
2. `mecatrack_seed.sql`    – datos de ejemplo (docente, periodo, 3 grupos y 40 alumnos). Se puede ejecutar varias veces.

Acceso de prueba:
- Correo: `docente.mecatrack@universidad.edu.mx`
- Contraseña: `MecaTrack2026!`

Usuario de SQL Server: el backend usa `DB_USER` / `DB_PASSWORD` del archivo `.env`; ese usuario debe tener permisos
sobre `MecaTrackDB` (por ejemplo `db_owner`).

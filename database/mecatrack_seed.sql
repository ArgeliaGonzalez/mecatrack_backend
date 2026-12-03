/* =====================================================================
   MecaTrack · Datos de ejemplo (seed)
   Ejecutar DESPUÉS de database/mecatrack_schema.sql.
   Es idempotente: se puede ejecutar varias veces sin duplicar datos.

   Acceso de prueba:
     correo:     docente.mecatrack@universidad.edu.mx
     contraseña: MecaTrack2026!

   Grupos que crea (todos del docente de prueba):
     - Sistemas Embebidos · 7° A  (3 unidades, 24 alumnos, datos completos)
     - Control Avanzado   · 7° A  (6 unidades, 8 alumnos, unidades 1-4 capturadas)
     - Inglés VI          · 7° B  (3 cortes, 8 alumnos, solo Corte 1 y sin asistencia: acta parcial)

   Reglas de riesgo usadas (las mismas que aplica el backend):
     Alto  = 2+ unidades reprobadas, promedio < 70 o asistencia < 75 %
     Medio = 1 unidad reprobada, asistencia < 80 % o promedio < 80
     Bajo  = el resto. Con asistencia desconocida (acta sin asistencia) no se evalúa.
   ===================================================================== */
USE MecaTrackDB;
GO

/* ---- RESET OPCIONAL: borra TODOS los datos. Quita los comentarios solo si quieres empezar de cero ----
DELETE FROM dbo.AlertasRiesgo;       DELETE FROM dbo.SeguimientosAlumno;  DELETE FROM dbo.AccionesPrioritarias;
DELETE FROM dbo.CalificacionesUnidad; DELETE FROM dbo.InscripcionesMateria; DELETE FROM dbo.TrayectoriaSemestralAlumno;
DELETE FROM dbo.ReportesGenerados;   DELETE FROM dbo.ImportacionesDatos;  DELETE FROM dbo.UnidadesMateria;
DELETE FROM dbo.MateriasGrupos;      DELETE FROM dbo.Alumnos;             DELETE FROM dbo.PeriodosLectivos;
DELETE FROM dbo.Usuarios;
GO
*/

/* 1. Docente de prueba (el backend compara "{noop}" + contraseña) */
IF NOT EXISTS (SELECT 1 FROM dbo.Usuarios WHERE CorreoAcademico = N'docente.mecatrack@universidad.edu.mx')
BEGIN
    INSERT INTO dbo.Usuarios (NombreCompleto, CorreoAcademico, PasswordHash, Departamento, Rol, CuentaVerificada)
    VALUES (N'Dr. Mario Méndez', N'docente.mecatrack@universidad.edu.mx', N'{noop}MecaTrack2026!',
            N'Ingeniería en Mecatrónica', N'Docente', 1);
END
GO

/* 2. Periodo activo */
IF NOT EXISTS (SELECT 1 FROM dbo.PeriodosLectivos WHERE NombrePeriodo = N'Septiembre - Diciembre 2026')
BEGIN
    INSERT INTO dbo.PeriodosLectivos (NombrePeriodo, FechaInicio, FechaFin, Activo)
    VALUES (N'Septiembre - Diciembre 2026', '2026-09-01', '2026-12-18', 1);
END
GO

/* 3. Materias y grupos */
DECLARE @IdUsuario INT = (SELECT TOP 1 IdUsuario FROM dbo.Usuarios WHERE CorreoAcademico = N'docente.mecatrack@universidad.edu.mx');
DECLARE @IdPeriodo INT = (SELECT TOP 1 IdPeriodo FROM dbo.PeriodosLectivos WHERE NombrePeriodo = N'Septiembre - Diciembre 2026');

IF NOT EXISTS (SELECT 1 FROM dbo.MateriasGrupos WHERE NombreMateria = N'Sistemas Embebidos' AND GrupoSemestre = N'7° A' AND IdPeriodo = @IdPeriodo)
    INSERT INTO dbo.MateriasGrupos (IdUsuario, IdPeriodo, Carrera, NombreMateria, GrupoSemestre)
    VALUES (@IdUsuario, @IdPeriodo, N'Ingeniería en Mecatrónica', N'Sistemas Embebidos', N'7° A');

IF NOT EXISTS (SELECT 1 FROM dbo.MateriasGrupos WHERE NombreMateria = N'Control Avanzado' AND GrupoSemestre = N'7° A' AND IdPeriodo = @IdPeriodo)
    INSERT INTO dbo.MateriasGrupos (IdUsuario, IdPeriodo, Carrera, NombreMateria, GrupoSemestre)
    VALUES (@IdUsuario, @IdPeriodo, N'Ingeniería en Mecatrónica', N'Control Avanzado', N'7° A');

IF NOT EXISTS (SELECT 1 FROM dbo.MateriasGrupos WHERE NombreMateria = N'Inglés VI' AND GrupoSemestre = N'7° B' AND IdPeriodo = @IdPeriodo)
    INSERT INTO dbo.MateriasGrupos (IdUsuario, IdPeriodo, Carrera, NombreMateria, GrupoSemestre)
    VALUES (@IdUsuario, @IdPeriodo, N'Ingeniería en Mecatrónica', N'Inglés VI', N'7° B');
GO

/* 4. Unidades de cada materia */
DECLARE @IdPeriodo INT = (SELECT TOP 1 IdPeriodo FROM dbo.PeriodosLectivos WHERE NombrePeriodo = N'Septiembre - Diciembre 2026');
DECLARE @GSE INT = (SELECT TOP 1 IdMateriaGrupo FROM dbo.MateriasGrupos WHERE NombreMateria = N'Sistemas Embebidos' AND GrupoSemestre = N'7° A' AND IdPeriodo = @IdPeriodo);
DECLARE @GCA INT = (SELECT TOP 1 IdMateriaGrupo FROM dbo.MateriasGrupos WHERE NombreMateria = N'Control Avanzado' AND GrupoSemestre = N'7° A' AND IdPeriodo = @IdPeriodo);
DECLARE @GIN INT = (SELECT TOP 1 IdMateriaGrupo FROM dbo.MateriasGrupos WHERE NombreMateria = N'Inglés VI' AND GrupoSemestre = N'7° B' AND IdPeriodo = @IdPeriodo);

INSERT INTO dbo.UnidadesMateria (IdMateriaGrupo, NumeroUnidad, NombreTema, CalificacionMinimaAprobatoria)
SELECT v.IdG, v.Num, v.Tema, 70.00
FROM (VALUES
    (@GSE, 1, N'Microcontroladores'),    (@GSE, 2, N'Comunicación serial'),  (@GSE, 3, N'Sistemas operativos en tiempo real'),
    (@GCA, 1, N'Modelado de sistemas'),  (@GCA, 2, N'Control clásico'),      (@GCA, 3, N'Espacio de estados'),
    (@GCA, 4, N'Control óptimo'),        (@GCA, 5, N'Control adaptativo'),   (@GCA, 6, N'Control robusto'),
    (@GIN, 1, N'Corte 1'),               (@GIN, 2, N'Corte 2'),              (@GIN, 3, N'Corte 3')
) v(IdG, Num, Tema)
WHERE NOT EXISTS (SELECT 1 FROM dbo.UnidadesMateria um WHERE um.IdMateriaGrupo = v.IdG AND um.NumeroUnidad = v.Num);
GO

/* 5. Alumnos, inscripciones, calificaciones, trayectoria, alertas y acciones prioritarias */
DECLARE @IdUsuario INT = (SELECT TOP 1 IdUsuario FROM dbo.Usuarios WHERE CorreoAcademico = N'docente.mecatrack@universidad.edu.mx');
DECLARE @IdPeriodo INT = (SELECT TOP 1 IdPeriodo FROM dbo.PeriodosLectivos WHERE NombrePeriodo = N'Septiembre - Diciembre 2026');

DECLARE @Grupos TABLE (G NVARCHAR(4) PRIMARY KEY, IdMateriaGrupo INT NOT NULL);
INSERT INTO @Grupos (G, IdMateriaGrupo)
SELECT N'SE', IdMateriaGrupo FROM dbo.MateriasGrupos WHERE NombreMateria = N'Sistemas Embebidos' AND GrupoSemestre = N'7° A' AND IdPeriodo = @IdPeriodo;
INSERT INTO @Grupos (G, IdMateriaGrupo)
SELECT N'CA', IdMateriaGrupo FROM dbo.MateriasGrupos WHERE NombreMateria = N'Control Avanzado' AND GrupoSemestre = N'7° A' AND IdPeriodo = @IdPeriodo;
INSERT INTO @Grupos (G, IdMateriaGrupo)
SELECT N'IN', IdMateriaGrupo FROM dbo.MateriasGrupos WHERE NombreMateria = N'Inglés VI' AND GrupoSemestre = N'7° B' AND IdPeriodo = @IdPeriodo;

DECLARE @Datos TABLE (
    G NVARCHAR(4), Mat NVARCHAR(30), Nom NVARCHAR(150),
    U1 DECIMAL(5,2), U2 DECIMAL(5,2), U3 DECIMAL(5,2), U4 DECIMAL(5,2), U5 DECIMAL(5,2), U6 DECIMAL(5,2),
    Pct DECIMAL(5,2), TAsist INT, TAus INT, Prom DECIMAL(5,2), Rep INT, Riesgo NVARCHAR(20), Tend BIT,
    T1 DECIMAL(5,2), T2 DECIMAL(5,2), T3 DECIMAL(5,2), T4 DECIMAL(5,2), T5 DECIMAL(5,2), T6 DECIMAL(5,2), T7 DECIMAL(5,2),
    A1 NVARCHAR(20), A2 NVARCHAR(20), A3 NVARCHAR(20), A4 NVARCHAR(20),
    Factor NVARCHAR(80), Reco NVARCHAR(400)
);

INSERT INTO @Datos VALUES
    (N'SE', N'240103', N'Luis Ángel Torres', 68.00, 74.00, 80.00, NULL, NULL, NULL, 75.00, 24, 8, 74.00, 1, N'Medio', 1, 80.50, 81.60, 75.50, 78.80, 74.50, 75.70, 74.00, N'Medio', N'Medio', NULL, N'Medio', N'Unidades reprobadas', N'Canalizar a Tutoría académica y programar asesoría de reforzamiento en la unidad reprobada.'),
    (N'SE', N'261002', N'Valeria Castillo Núñez', 74.00, 87.00, 92.00, NULL, NULL, NULL, 94.00, 30, 2, 84.33, 0, N'Bajo', 0, 82.10, 79.70, 81.20, 83.30, 84.90, 86.50, 84.33, NULL, NULL, NULL, NULL, N'Tendencia descendente', N'Dar seguimiento cercano: su promedio ha bajado respecto a semestres anteriores.'),
    (N'SE', N'261003', N'Diego Ramírez Soto', 80.00, 79.00, 68.00, NULL, NULL, NULL, 89.00, 28, 4, 75.67, 1, N'Medio', 0, 70.00, 71.10, 73.90, 76.70, 76.80, 75.10, 75.67, NULL, NULL, N'Medio', N'Medio', N'Unidades reprobadas', N'Canalizar a Tutoría académica y programar asesoría de reforzamiento en la unidad reprobada.'),
    (N'SE', N'261004', N'Andrea Morales Vega', 77.00, 68.00, 78.00, NULL, NULL, NULL, 91.00, 29, 3, 74.33, 1, N'Medio', 0, 73.70, 77.30, 75.90, 75.20, 74.20, 72.50, 74.33, NULL, NULL, N'Medio', N'Medio', N'Unidades reprobadas', N'Canalizar a Tutoría académica y programar asesoría de reforzamiento en la unidad reprobada.'),
    (N'SE', N'261005', N'Jorge Luis Fuentes', 98.00, 76.00, 92.00, NULL, NULL, NULL, 98.00, 31, 1, 88.67, 0, N'Bajo', 0, 82.40, 81.40, 86.90, 86.70, 89.40, 90.40, 88.67, NULL, NULL, NULL, NULL, N'Tendencia descendente', N'Dar seguimiento cercano: su promedio ha bajado respecto a semestres anteriores.'),
    (N'SE', N'261006', N'Mariana Ortega Cruz', 78.00, 82.00, 93.00, NULL, NULL, NULL, 90.00, 29, 3, 84.33, 0, N'Bajo', 1, 94.30, 91.40, 92.70, 88.70, 87.10, 86.50, 84.33, NULL, NULL, NULL, NULL, N'Tendencia descendente', N'Dar seguimiento cercano: su promedio ha bajado respecto a semestres anteriores.'),
    (N'SE', N'261007', N'Emilio Navarro Paz', 68.00, 67.00, 70.00, NULL, NULL, NULL, 86.00, 28, 4, 68.33, 2, N'Alto', 1, 76.10, 77.00, 74.40, 71.50, 72.80, 70.20, 68.33, NULL, N'Medio', N'Alto', N'Alto', N'Unidades reprobadas', N'Canalizar a Tutoría académica y programar asesoría de reforzamiento en la unidad reprobada.'),
    (N'SE', N'261008', N'Daniela Guzmán Ríos', 86.00, 95.00, 96.00, NULL, NULL, NULL, 95.00, 30, 2, 92.33, 0, N'Bajo', 1, 98.00, 98.00, 98.00, 97.80, 97.70, 92.40, 92.33, NULL, NULL, NULL, NULL, N'Tendencia descendente', N'Dar seguimiento cercano: su promedio ha bajado respecto a semestres anteriores.'),
    (N'SE', N'261009', N'Fernando Salazar Peña', 69.00, 75.00, 71.00, NULL, NULL, NULL, 82.00, 26, 6, 71.67, 1, N'Medio', 0, 64.50, 67.80, 70.10, 69.30, 72.80, 68.80, 71.67, NULL, NULL, N'Medio', N'Medio', N'Unidades reprobadas', N'Canalizar a Tutoría académica y programar asesoría de reforzamiento en la unidad reprobada.'),
    (N'SE', N'261010', N'Camila Ibarra Lara', 81.00, 84.00, 94.00, NULL, NULL, NULL, 93.00, 30, 2, 86.33, 0, N'Bajo', 0, 85.00, 83.10, 84.60, 85.00, 84.60, 86.20, 86.33, NULL, NULL, NULL, NULL, N'Tendencia descendente', N'Dar seguimiento cercano: su promedio ha bajado respecto a semestres anteriores.'),
    (N'SE', N'261011', N'Ricardo Domínguez Cano', 83.00, 61.00, 78.00, NULL, NULL, NULL, 89.00, 28, 4, 74.00, 1, N'Medio', 0, 73.10, 72.30, 73.40, 71.30, 75.50, 75.70, 74.00, NULL, NULL, N'Medio', N'Medio', N'Unidades reprobadas', N'Canalizar a Tutoría académica y programar asesoría de reforzamiento en la unidad reprobada.'),
    (N'SE', N'261012', N'Paola Estrada Ruiz', 95.00, 84.00, 86.00, NULL, NULL, NULL, 93.00, 30, 2, 88.33, 0, N'Bajo', 0, 92.00, 91.40, 89.80, 88.20, 90.30, 90.60, 88.33, NULL, NULL, NULL, NULL, N'Tendencia descendente', N'Dar seguimiento cercano: su promedio ha bajado respecto a semestres anteriores.'),
    (N'SE', N'261013', N'Héctor Valdez Mora', 88.00, 98.00, 91.00, NULL, NULL, NULL, 90.00, 29, 3, 92.33, 0, N'Bajo', 0, 85.80, 85.60, 88.90, 89.90, 90.70, 89.00, 92.33, NULL, NULL, NULL, NULL, N'Tendencia descendente', N'Dar seguimiento cercano: su promedio ha bajado respecto a semestres anteriores.'),
    (N'SE', N'261014', N'Ximena Aguilar Bravo', 64.00, 65.00, 65.00, NULL, NULL, NULL, 72.00, 23, 9, 64.67, 3, N'Alto', 1, 72.40, 71.30, 69.60, 69.70, 65.40, 64.80, 64.67, N'Medio', N'Medio', N'Alto', N'Alto', N'Unidades reprobadas', N'Canalizar a Tutoría académica y programar asesoría de reforzamiento en la unidad reprobada.'),
    (N'SE', N'261015', N'Alan Gutiérrez Leal', 71.00, 62.00, 72.00, NULL, NULL, NULL, 80.00, 26, 6, 68.33, 1, N'Alto', 1, 80.00, 78.10, 73.20, 74.20, 71.70, 68.70, 68.33, NULL, N'Medio', N'Alto', N'Alto', N'Unidades reprobadas', N'Canalizar a Tutoría académica y programar asesoría de reforzamiento en la unidad reprobada.'),
    (N'SE', N'261016', N'Regina Campos Duarte', 51.00, 57.00, 57.00, NULL, NULL, NULL, 78.00, 25, 7, 55.00, 3, N'Alto', 1, 60.00, 60.80, 62.40, 60.40, 60.00, 60.00, 55.00, NULL, N'Medio', N'Alto', N'Alto', N'Unidades reprobadas', N'Canalizar a Tutoría académica y programar asesoría de reforzamiento en la unidad reprobada.'),
    (N'SE', N'261017', N'Oscar Villanueva Ruiz', 65.00, 56.00, 72.00, NULL, NULL, NULL, 78.00, 25, 7, 64.33, 2, N'Alto', 1, 69.80, 71.20, 72.50, 70.40, 65.80, 65.40, 64.33, N'Medio', N'Alto', N'Alto', N'Alto', N'Unidades reprobadas', N'Canalizar a Tutoría académica y programar asesoría de reforzamiento en la unidad reprobada.'),
    (N'SE', N'261018', N'Natalia Rojas Medina', 88.00, 90.00, 83.00, NULL, NULL, NULL, 92.00, 29, 3, 87.00, 0, N'Bajo', 0, 87.00, 83.80, 83.60, 85.50, 89.00, 88.80, 87.00, NULL, NULL, NULL, NULL, N'Tendencia descendente', N'Dar seguimiento cercano: su promedio ha bajado respecto a semestres anteriores.'),
    (N'SE', N'261019', N'Iván Cervantes Díaz', 80.00, 72.00, 89.00, NULL, NULL, NULL, 94.00, 30, 2, 80.33, 0, N'Bajo', 0, 76.70, 78.90, 76.50, 80.60, 77.90, 81.00, 80.33, NULL, NULL, NULL, NULL, N'Tendencia descendente', N'Dar seguimiento cercano: su promedio ha bajado respecto a semestres anteriores.'),
    (N'SE', N'261020', N'Karla Padilla Soto', 75.00, 87.00, 91.00, NULL, NULL, NULL, 94.00, 30, 2, 84.33, 0, N'Bajo', 0, 88.30, 85.40, 88.90, 87.50, 83.00, 86.40, 84.33, NULL, NULL, NULL, NULL, N'Tendencia descendente', N'Dar seguimiento cercano: su promedio ha bajado respecto a semestres anteriores.'),
    (N'SE', N'261021', N'Mauricio Beltrán Ochoa', 62.00, 64.00, 84.00, NULL, NULL, NULL, 83.00, 27, 5, 70.00, 2, N'Alto', 0, 67.20, 68.80, 70.10, 66.70, 70.10, 67.40, 70.00, NULL, N'Medio', N'Alto', N'Alto', N'Unidades reprobadas', N'Canalizar a Tutoría académica y programar asesoría de reforzamiento en la unidad reprobada.'),
    (N'SE', N'261022', N'Julieta Lozano Reyes', 90.00, 80.00, 71.00, NULL, NULL, NULL, 96.00, 31, 1, 80.33, 0, N'Bajo', 0, 80.80, 77.20, 78.30, 76.90, 79.00, 79.20, 80.33, NULL, NULL, NULL, NULL, N'Tendencia descendente', N'Dar seguimiento cercano: su promedio ha bajado respecto a semestres anteriores.'),
    (N'SE', N'261023', N'Samuel Acosta Brito', 65.00, 57.00, 60.00, NULL, NULL, NULL, 74.00, 24, 8, 60.67, 3, N'Alto', 0, 60.00, 60.00, 60.00, 60.00, 60.00, 62.30, 60.67, NULL, N'Medio', N'Alto', N'Alto', N'Unidades reprobadas', N'Canalizar a Tutoría académica y programar asesoría de reforzamiento en la unidad reprobada.'),
    (N'SE', N'261024', N'Lucía Fernández Gil', 98.00, 95.00, 82.00, NULL, NULL, NULL, 94.00, 30, 2, 91.67, 0, N'Bajo', 1, 98.00, 96.30, 98.00, 92.60, 94.50, 90.20, 91.67, NULL, NULL, NULL, NULL, N'Tendencia descendente', N'Dar seguimiento cercano: su promedio ha bajado respecto a semestres anteriores.'),
    (N'CA', N'240101', N'Carlos Mendoza Ruiz', 85.00, 78.00, 90.00, 77.00, NULL, NULL, 87.50, 28, 4, 82.50, 0, N'Bajo', 0, 84.40, 80.60, 85.30, 83.00, 84.80, 83.80, 82.50, NULL, NULL, NULL, NULL, N'Tendencia descendente', N'Dar seguimiento cercano: su promedio ha bajado respecto a semestres anteriores.'),
    (N'CA', N'262002', N'Adrián Pacheco Luna', 92.00, 97.00, 78.00, 91.00, NULL, NULL, 88.00, 28, 4, 89.50, 0, N'Bajo', 0, 91.50, 91.90, 94.10, 92.70, 91.30, 92.70, 89.50, NULL, NULL, NULL, NULL, N'Tendencia descendente', N'Dar seguimiento cercano: su promedio ha bajado respecto a semestres anteriores.'),
    (N'CA', N'262003', N'Ana Karen Solís', 71.00, 90.00, 82.00, 73.00, NULL, NULL, 91.00, 29, 3, 79.00, 0, N'Medio', 1, 85.20, 85.00, 82.40, 83.80, 82.30, 78.30, 79.00, NULL, N'Medio', N'Medio', N'Medio', N'Calificación baja', N'Ofrecer asesoría de reforzamiento y dar seguimiento al desempeño en la siguiente evaluación.'),
    (N'CA', N'262004', N'Bruno Escobar Vela', 84.00, 84.00, 88.00, 88.00, NULL, NULL, 91.00, 29, 3, 86.00, 0, N'Bajo', 0, 84.20, 85.70, 89.10, 87.00, 88.20, 87.00, 86.00, NULL, NULL, NULL, NULL, N'Tendencia descendente', N'Dar seguimiento cercano: su promedio ha bajado respecto a semestres anteriores.'),
    (N'CA', N'262005', N'Renata Maldonado Ríos', 63.00, 79.00, 68.00, 75.00, NULL, NULL, 86.00, 28, 4, 71.25, 2, N'Alto', 0, 72.70, 72.70, 73.40, 71.40, 72.50, 68.40, 71.25, N'Medio', N'Medio', N'Alto', N'Alto', N'Unidades reprobadas', N'Canalizar a Tutoría académica y programar asesoría de reforzamiento en la unidad reprobada.'),
    (N'CA', N'262006', N'Tomás Quintero Haro', 100.00, 76.00, 91.00, 96.00, NULL, NULL, 94.00, 30, 2, 90.75, 0, N'Bajo', 0, 94.60, 92.10, 94.10, 92.40, 88.30, 90.30, 90.75, NULL, NULL, NULL, NULL, N'Tendencia descendente', N'Dar seguimiento cercano: su promedio ha bajado respecto a semestres anteriores.'),
    (N'CA', N'262007', N'Brenda Cisneros Mena', 82.00, 81.00, 92.00, 95.00, NULL, NULL, 90.00, 29, 3, 87.50, 0, N'Bajo', 0, 86.50, 89.00, 86.00, 90.90, 87.80, 89.90, 87.50, NULL, NULL, NULL, NULL, N'Tendencia descendente', N'Dar seguimiento cercano: su promedio ha bajado respecto a semestres anteriores.'),
    (N'CA', N'262008', N'Gael Montes Barrera', 60.00, 58.00, 61.00, 63.00, NULL, NULL, 67.00, 21, 11, 60.50, 4, N'Alto', 0, 60.80, 61.00, 60.00, 62.70, 60.00, 60.50, 60.50, N'Medio', N'Medio', N'Alto', N'Alto', N'Unidades reprobadas', N'Canalizar a Tutoría académica y programar asesoría de reforzamiento en la unidad reprobada.'),
    (N'IN', N'240102', N'Sofía Herrera López', 65.00, NULL, NULL, NULL, NULL, NULL, 0.00, 0, 0, 65.00, 1, N'Alto', 0, 60.90, 64.10, 62.30, 65.20, 63.20, 62.40, 65.00, N'Medio', N'Alto', N'Alto', N'Alto', N'Unidades reprobadas', N'Canalizar a Tutoría académica y programar asesoría de reforzamiento en la unidad reprobada.'),
    (N'IN', N'263002', N'Itzel Carrillo Pozos', 82.00, NULL, NULL, NULL, NULL, NULL, 0.00, 0, 0, 82.00, 0, N'Bajo', 0, 81.30, 79.80, 79.60, 78.70, 79.90, 83.90, 82.00, NULL, NULL, NULL, NULL, N'Tendencia descendente', N'Dar seguimiento cercano: su promedio ha bajado respecto a semestres anteriores.'),
    (N'IN', N'263003', N'Pablo Zamora Nieto', 78.00, NULL, NULL, NULL, NULL, NULL, 0.00, 0, 0, 78.00, 0, N'Medio', 0, 78.90, 77.10, 77.40, 76.20, 79.80, 76.70, 78.00, N'Medio', N'Medio', NULL, N'Medio', N'Calificación baja', N'Ofrecer asesoría de reforzamiento y dar seguimiento al desempeño en la siguiente evaluación.'),
    (N'IN', N'263004', N'Elena Robles Cardona', 85.00, NULL, NULL, NULL, NULL, NULL, 0.00, 0, 0, 85.00, 0, N'Bajo', 0, 83.30, 81.20, 85.60, 85.50, 83.60, 85.90, 85.00, NULL, NULL, NULL, NULL, N'Tendencia descendente', N'Dar seguimiento cercano: su promedio ha bajado respecto a semestres anteriores.'),
    (N'IN', N'263005', N'Joaquín Serrano Mejía', 73.00, NULL, NULL, NULL, NULL, NULL, 0.00, 0, 0, 73.00, 0, N'Medio', 0, 70.10, 70.70, 72.20, 71.40, 71.50, 70.40, 73.00, NULL, N'Medio', N'Medio', N'Medio', N'Calificación baja', N'Ofrecer asesoría de reforzamiento y dar seguimiento al desempeño en la siguiente evaluación.'),
    (N'IN', N'263006', N'Fátima Arellano Cobos', 95.00, NULL, NULL, NULL, NULL, NULL, 0.00, 0, 0, 95.00, 0, N'Bajo', 0, 89.50, 92.00, 91.10, 92.20, 95.30, 92.30, 95.00, NULL, NULL, NULL, NULL, N'Tendencia descendente', N'Dar seguimiento cercano: su promedio ha bajado respecto a semestres anteriores.'),
    (N'IN', N'263007', N'Rodrigo Palacios Vidal', 73.00, NULL, NULL, NULL, NULL, NULL, 0.00, 0, 0, 73.00, 0, N'Medio', 0, 71.50, 73.20, 73.30, 74.00, 72.20, 69.70, 73.00, NULL, NULL, N'Medio', N'Medio', N'Calificación baja', N'Ofrecer asesoría de reforzamiento y dar seguimiento al desempeño en la siguiente evaluación.'),
    (N'IN', N'263008', N'Miranda Treviño Lugo', 72.00, NULL, NULL, NULL, NULL, NULL, 0.00, 0, 0, 72.00, 0, N'Medio', 0, 70.20, 72.40, 69.10, 72.30, 72.80, 71.60, 72.00, N'Medio', N'Medio', NULL, N'Medio', N'Calificación baja', N'Ofrecer asesoría de reforzamiento y dar seguimiento al desempeño en la siguiente evaluación.')
;

INSERT INTO dbo.Alumnos (Matricula, NombreCompleto, Carrera)
SELECT d.Mat, d.Nom, N'Ingeniería en Mecatrónica'
FROM @Datos d
WHERE NOT EXISTS (SELECT 1 FROM dbo.Alumnos a WHERE a.Matricula = d.Mat);

INSERT INTO dbo.InscripcionesMateria
    (IdAlumno, IdMateriaGrupo, TotalAsistencias, TotalAusencias, AsistenciaPorcentaje,
     PromedioParcial, UnidadesReprobadas, NivelRiesgo, TendenciaDescendente)
SELECT a.IdAlumno, g.IdMateriaGrupo, d.TAsist, d.TAus, d.Pct, d.Prom, d.Rep, d.Riesgo, d.Tend
FROM @Datos d
JOIN @Grupos g ON g.G = d.G
JOIN dbo.Alumnos a ON a.Matricula = d.Mat
WHERE NOT EXISTS (SELECT 1 FROM dbo.InscripcionesMateria im WHERE im.IdAlumno = a.IdAlumno AND im.IdMateriaGrupo = g.IdMateriaGrupo);

INSERT INTO dbo.CalificacionesUnidad (IdInscripcion, IdUnidad, Calificacion, Aprobada)
SELECT im.IdInscripcion, um.IdUnidad, v.Cal, CASE WHEN v.Cal >= um.CalificacionMinimaAprobatoria THEN 1 ELSE 0 END
FROM @Datos d
JOIN @Grupos g ON g.G = d.G
JOIN dbo.Alumnos a ON a.Matricula = d.Mat
JOIN dbo.InscripcionesMateria im ON im.IdAlumno = a.IdAlumno AND im.IdMateriaGrupo = g.IdMateriaGrupo
CROSS APPLY (VALUES (1, d.U1), (2, d.U2), (3, d.U3), (4, d.U4), (5, d.U5), (6, d.U6)) v(Num, Cal)
JOIN dbo.UnidadesMateria um ON um.IdMateriaGrupo = g.IdMateriaGrupo AND um.NumeroUnidad = v.Num
WHERE v.Cal IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM dbo.CalificacionesUnidad cu WHERE cu.IdInscripcion = im.IdInscripcion AND cu.IdUnidad = um.IdUnidad);

INSERT INTO dbo.TrayectoriaSemestralAlumno (IdAlumno, NumeroSemestre, PromedioSemestre)
SELECT a.IdAlumno, v.Sem, v.Prom
FROM @Datos d
JOIN dbo.Alumnos a ON a.Matricula = d.Mat
CROSS APPLY (VALUES (1, d.T1), (2, d.T2), (3, d.T3), (4, d.T4), (5, d.T5), (6, d.T6), (7, d.T7)) v(Sem, Prom)
WHERE v.Prom IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM dbo.TrayectoriaSemestralAlumno t WHERE t.IdAlumno = a.IdAlumno AND t.NumeroSemestre = v.Sem);

INSERT INTO dbo.AlertasRiesgo (IdInscripcion, IdUsuarioEmisor, SemanaEvaluacion, NivelRiesgo, FactorPrincipal, Recomendacion, AlertaEnviada)
SELECT im.IdInscripcion, @IdUsuario, v.Sem, v.Nivel, d.Factor, d.Reco, CASE WHEN v.Sem < 4 THEN 1 ELSE 0 END
FROM @Datos d
JOIN @Grupos g ON g.G = d.G
JOIN dbo.Alumnos a ON a.Matricula = d.Mat
JOIN dbo.InscripcionesMateria im ON im.IdAlumno = a.IdAlumno AND im.IdMateriaGrupo = g.IdMateriaGrupo
CROSS APPLY (VALUES (1, d.A1), (2, d.A2), (3, d.A3), (4, d.A4)) v(Sem, Nivel)
WHERE v.Nivel IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM dbo.AlertasRiesgo ar WHERE ar.IdInscripcion = im.IdInscripcion AND ar.SemanaEvaluacion = v.Sem);

DECLARE @GSE INT = (SELECT IdMateriaGrupo FROM @Grupos WHERE G = N'SE');
DECLARE @GCA INT = (SELECT IdMateriaGrupo FROM @Grupos WHERE G = N'CA');
DECLARE @GIN INT = (SELECT IdMateriaGrupo FROM @Grupos WHERE G = N'IN');

INSERT INTO dbo.AccionesPrioritarias (IdMateriaGrupo, Titulo, Descripcion, Severidad)
SELECT v.IdG, v.Titulo, v.Descripcion, v.Sev
FROM (VALUES
    (@GSE, N'Atender alumnos en riesgo alto',   N'7 alumnos con riesgo alto requieren seguimiento individual esta semana.', N'Alta'),
    (@GSE, N'Revisar alumnos en riesgo medio',  N'12 alumnos entre riesgo medio y alto: programar asesorías de reforzamiento.', N'Media'),
    (@GSE, N'Dar seguimiento a la asistencia',  N'Contactar a quienes tienen asistencia por debajo de 80 %.', N'Media'),
    (@GCA, N'Capturar unidades 5 y 6',          N'Faltan por capturar las calificaciones de las unidades 5 y 6.', N'Baja'),
    (@GIN, N'Capturar la asistencia del grupo', N'El acta importada no trae asistencia: sin ella no se evalúa ese factor de riesgo.', N'Media'),
    (@GIN, N'Capturar los cortes 2 y 3',        N'Solo está capturado el Corte 1.', N'Baja')
) v(IdG, Titulo, Descripcion, Sev)
WHERE NOT EXISTS (SELECT 1 FROM dbo.AccionesPrioritarias x WHERE x.IdMateriaGrupo = v.IdG AND x.Titulo = v.Titulo);
GO

/* 6. Comprobación rápida: debe mostrar 3 grupos con sus alumnos */
SELECT mg.IdMateriaGrupo, mg.NombreMateria, mg.GrupoSemestre, COUNT(im.IdInscripcion) AS Alumnos,
       SUM(CASE WHEN im.NivelRiesgo = N'Alto'  THEN 1 ELSE 0 END) AS RiesgoAlto,
       SUM(CASE WHEN im.NivelRiesgo = N'Medio' THEN 1 ELSE 0 END) AS RiesgoMedio
FROM dbo.MateriasGrupos mg
LEFT JOIN dbo.InscripcionesMateria im ON im.IdMateriaGrupo = mg.IdMateriaGrupo
GROUP BY mg.IdMateriaGrupo, mg.NombreMateria, mg.GrupoSemestre
ORDER BY mg.IdMateriaGrupo;
GO

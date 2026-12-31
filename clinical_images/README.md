# Biblioteca de imágenes clínicas y educativas

Biblioteca fuente organizada por tema. Los recursos que usa la app Android en ejecución se integran por separado en `app/src/main/res/drawable-nodpi/`; esta biblioteca no es la carpeta de recursos empaquetados en el APK.

- `00_identidad`: logotipos, iconos y mascota.
- `01_anomalias_dentarias`: alteraciones del desarrollo, forma, número, tamaño, erupción y raíces.
- `02_exploracion_extraoral`: exploración facial, ATM, músculos y postura.
- `03_patologia_oral`: labios, lengua, paladar, mucosas y lesiones de tejidos blandos.
- `04_caries_odontograma`: caries, ICDAS, CPOD/ceod y odontograma.
- `05_oclusion_ortodoncia`: relaciones oclusales, arcadas, cefalometría y ortodoncia.
- `06_periodoncia_higiene`: periodonto, sondaje, índices de placa, cálculo e higiene.
- `07_endodoncia`: diagnóstico pulpar/periapical y procedimientos endodónticos.
- `08_protesis`: prótesis fija, removible, total y componentes.
- `09_cirugia_anestesia`: cirugía oral, técnicas anestésicas y cuidados.
- `10_manifestaciones_sistemicas`: enfermedades sistémicas/infecciosas con manifestaciones relevantes.
- `11_otros`: recursos pendientes de clasificación manual.

Reglas: no subir imágenes sueltas a la raíz; conservar nombres originales para trazabilidad; revisar calidad, pertinencia clínica, licencia y procedencia antes de integrar; no incorporar fotografías identificables de pacientes sin autorización adecuada. Los recursos Android deben permanecer en `app/src/main/res/drawable-nodpi/` y sus referencias Kotlin/XML deben verificarse antes de renombrar o eliminar.

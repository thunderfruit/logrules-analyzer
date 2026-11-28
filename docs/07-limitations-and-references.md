# 07. Limitaciones y referencias

## Limitaciones

- No hay detección confirmada de SQLi: solo coincidencias textuales.
- La URI se compara tal como está registrada (sin decodificación URL ni parámetros).
- Un único formato de log, probado con muestras manuales; sin compatibilidad general con Apache o Nginx.
- Sin AND/OR, sin puntajes, sin velocidad ni precisión medidas: no se hacen afirmaciones de seguridad sin medición.

## Referencias (APA 7; el informe las toma de `references.tex`)

- Aho, A. V., Lam, M. S., Sethi, R., & Ullman, J. D. (2006). *Compilers: Principles, techniques, and tools* (2.ª ed.). Addison-Wesley.
- Alghawazi, M., Alghazzawi, D., & Alarifi, S. (2022). Detection of SQL injection attack using machine learning techniques: A systematic literature review. *Journal of Cybersecurity and Privacy, 2*(4), 764-777. https://doi.org/10.3390/jcp2040039
- Apache Software Foundation. (s. f.). *Log files*. Apache HTTP Server Version 2.4 Documentation. https://httpd.apache.org/docs/2.4/logs.html
- Coscia, A., Dentamaro, V., Galantucci, S., Maci, A., & Pirlo, G. (2024). PROGESI: A proxy grammar to enhance web application firewall for SQL injection prevention. *IEEE Access, 12*, 107689-107703. https://doi.org/10.1109/ACCESS.2024.3438092
- Hopcroft, J. E., Motwani, R., & Ullman, J. D. (2007). *Introduction to automata theory, languages, and computation* (3.ª ed.). Pearson.
- Hudson, S. E., Flannery, F., Ananian, C. S., Wang, D., & Appel, A. W. (s. f.). *CUP user's manual*. https://www2.cs.tum.edu/projects/cup/docs.php
- Klein, G., Rowe, S., & Décamps, R. (s. f.). *JFlex user's manual* (versión 1.9.1). https://www.jflex.de/manual.html

Reutilizadas del informe de la versión completa. La URL de Apache se verificó el 2026-11-03 (documenta el formato combinado). Aho: 2.ª ed., 2006, Addison-Wesley según catálogos; Hopcroft: 3.ª ed., 2007 según la mayoría de catálogos (uno indica 2006); falta cotejar con la portada del ejemplar.

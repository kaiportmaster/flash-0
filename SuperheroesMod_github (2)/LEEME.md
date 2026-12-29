# Superheroes Mod 0.1 (Forge 1.7.10) - parte 1: Iron Man

AVISO: codigo sin compilar ni probar en el juego.

## Compilar en GitHub
1. Crea un repositorio y sube este zip TAL CUAL (Add file > Upload files).
2. Add file > Create new file, nombre: .github/workflows/build.yml y pega el contenido de build.yml. Guarda (Commit).
3. Pestaña Actions > "Compilar mod". Al terminar en verde, baja el artefacto "mod-jar", descomprimelo y
   copia el .jar a la carpeta mods.
Si sale en rojo, abre la ejecucion y copia el resumen de errores.
Para una version nueva: sube el zip nuevo al mismo repositorio.

## Controles (se cambian en Opciones > Controles)
A: activar la armadura completa (tecla en config/superheroes.cfg, "activationKey"). F5 para ver la animacion.
Clic: punetazo | R repulsor basico | G patada | V vuelo on/off (doble salto para volar)
Z repulsores | X Unibeam | C misiles | B propulsores | N escaner | M canon | H Unibeam maximo

## Jugar
- Armadura completa = habilidades. Solo hay una armadura de jugador. Saqueo III automatico.
- Las armaduras autonomas y el Iron Sentinel aparecen como monstruos (de noche/oscuridad).
  Tambien hay huevos generadores.
- El Sentinel suelta el modulo: clic derecho con la armadura puesta para instalarlo.
- Para probar rapido: pestana creativa Superheroes.
- Ajustes: config/superheroes.cfg

## Velocista
El Zombi de la Fuerza de Velocidad suelta el brazalete y las piezas. Clic derecho con el brazalete y ponte las 4 piezas.
R golpes | G patada | V embestida | Z super velocidad | X paredes | C impacto | B tornado | N reflejos
M robo de velocidad | H ultimate (barra llena) | J correr sobre agua. Agacharse suelta el agua y la pared.
Ajustes en config/superheroes.cfg, seccion "velocidad".
Prueba rapida: /summon superheroes.SpeedZombie ~4 ~ ~

## Pendiente
Menu de habilidades y Moon Knight.

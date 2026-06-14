# Progression Mod

**Minecraft:** 26.1.2
**Fabric Loader:** >=0.19.3
**Java:** >=25
**Fabric API:** 0.151.0+26.1.2

El mod debe ser compatible con Fabric 26.1.2.
Debe compilarse e instalarse para esa misma versión.

## Progression Mod

Este mod maneja la progresión del juego, mejorando la forma en que se hacen las cosas en el juego a traves del tiempo.

Este mod cambia la forma en como se maneja la XP, la XP global se mantiene pero se agregan nuevas barras de XP internas que aumentan la cantidad requerida exponencialmente por un factor de *1.2, con cada nivel aumentando la caracteristica necesaria.

## Estadisticas

Al presionar una tecla configurable en las opciones, debe abrirse el **Panel de estadisticas**

El **Panel de estadisticas** es un panel que aparece en la esquina superior derecha, el cual muestra barras de experiencia para cada skill, mostrando el nivel actual, pero no el boost aplicado

## Minado

(Las siguientes reglas aplican para todo tipo de minado, a mano y con herramientas)

Al principio del juego, la velocidad de minado esta configurada asi:

**Velocidad de Minado Inicial:** x0.2
**Experiencia Base:** 10
**Experiencia necesaria por nivel:** Experiencia Base * (1.21^Nivel)
**Aumento de velocidad por nivel:** x0.1
**Experiencia obtenida por bloque:** 1

La experiencia es independiente para las siguientes habilidades:

- Romper a mano: Aplica a cualquier bloque
- Cavado con pala
- Talado con hacha
- Minado con pico

La experiencia solo se obtiene al minar un material compatible con el tipo de herramienta usada

## Combate

El combate se realiza por niveles, cada arma tiene su propio nivel y tiene efectos según el mismo

- Espada
  - **Inicial:**
    - Daño: x0.2
    - Velocidad de ataque: x0.5
  - **Aumento por nivel:**
    - Daño: +x0.1
    - Velocidad de ataque: +x0.2
- Hacha
  - **Inicial:** 
    - Daño: x0.2
    - Velocidad de ataque: x0.5
  - **Aumento por nivel:**
    - Daño: +x0.2
    - Velocidad de ataque: +x0.1
- Arco
  - **Inicial:** 
    - Daño: x0.2
    - Rango: x0.5
  - **Aumento por nivel:**
    - Daño: +x0.1
    - Rango: +x0.2
- Azada
  - **Inicial:** 
    - Daño: x0.2
    - Velocidad de ataque: x0.5
    - Velocidad de recarga: x2
  - **Aumento por nivel:**
    - Daño: +x0.15
    - Velocidad de ataque: +x0.15
    - Empuje: +x0.1
    - Velocidad de recarga: -x0.05 (0.1 min)
- Pico
  - **Inicial:** 
    - Daño: x0.2
    - Velocidad de ataque: x0.5
  - **Aumento por nivel:**
    - Daño: +x0.2
    - Velocidad de ataque: +x0.1
    - Cooldown por ataque: +0.05s
- Maza
  - **Inicial:** 
    - Daño: x0.2
    - Velocidad de ataque: x0.5
  - **Aumento por nivel:**
    - Daño: +x0.25
    - Velocidad de ataque: +x0.05
- Tridente
  - **Inicial:** 
    - Daño: x0.2
    - Rango: x0.5
  - **Aumento por nivel:**
    - Daño: +x0.2
    - Rango: +x0.1
- Ballesta
  - **Inicial:** 
    - Daño: x0.2
    - Rango: x0.5
    - Velocidad de recarga: x2
  - **Aumento por nivel:**
    - Daño: +x0.1
    - Rango: +x0.15
    - Velocidad de recarga: -x0.1 (0.1 min)

Cada vez que se mata a un mod sube el numero de niveles del mod, si mata a uno nivel 5 sube 5 y asi sucesivamente.

## Mobs

---

Los mobs también tienen nivel, y es calculado a partir del spawn point, entre mas lejos este del 0,0 mas nivel tienen siguiendo la siguiente formula:

L(d)=Lbase+⌊k(dD)p⌋L(d)=Lbase+⌊k(Dd)p⌋

Donde:

`d` = distancia desde el punto central, normalmente:

```
	d = sqrt(x² + z²)
```

Mejor usar solo `x` y `z`, no `y`, porque la altura en Minecraft cambia mucho por cuevas, montañas y Nether-like terrain.

Una configuración razonable:

```
Lbase = 1
D = 500
k = 3
p = 0.65
```

Entonces: nivel = 1 + floor(3 * (distancia / 500)^0.65)	

---

# Sistema de niveles para mobs de Minecraft

## Objetivo

Crear un sistema donde los mobs se vuelvan más peligrosos mientras más alto sea su nivel, sin que el escalado sea demasiado brusco.

El sistema debe hacer que cada mob conserve una identidad propia. No todos deben escalar igual. Algunos deben ser tanques, otros veloces, otros peligrosos por control, veneno, rango, explosión o invocaciones.

------

# Regla general de escalado

Para evitar que los mobs se rompan demasiado rápido, el escalado no debe ser lineal puro.

Usar esta fórmula base:

```text
factor_nivel = (nivel - 1)^0.85
```

Luego:

```text
stat_final = stat_base * (multiplicador_inicial + crecimiento * factor_nivel)
```

Ejemplo:

```text
vida_final = vida_base * (1.00 + 0.60 * (nivel - 1)^0.85)
```

Esto permite crecimiento infinito, pero más controlado que una suma lineal directa.

------

# Visualización

El nivel y la vida del mob solo deben mostrarse si el jugador está apuntando directamente al mob.

Formato sugerido:

```text
Zombie Nivel 12
❤ 136 / 136
```

Opcionalmente, mostrar perks especiales:

```text
Zombie Nivel 12
❤ 136 / 136
Perk: Regeneración leve
```

------

# Perks por nivel

Cada mob puede desbloquear perks según su nivel.

```text
Nivel 1+: stats base
Nivel 5+: primer perk
Nivel 10+: segundo perk
Nivel 20+: tercer perk
Nivel 35+: perk avanzado
Nivel 50+: perk élite
```

Los perks no deben ser solo daño. Deben cambiar comportamiento.

------

# Overworld

## Zombie

Rol: enemigo básico, presión constante.

```text
Inicial:
- Velocidad: x1.00
- Ataque: x1.00
- Vida: x1.00

Crecimiento:
- Velocidad: +0.030
- Ataque: +0.35
- Vida: +0.60
```

Perks:

```text
Nivel 5+: tiene pequeña probabilidad de empujar al jugador al golpear.
Nivel 10+: puede llamar a otros zombies cercanos.
Nivel 20+: gana regeneración leve si está en oscuridad.
Nivel 35+: rompe puertas más rápido.
Nivel 50+: al morir puede invocar 1 zombie débil adicional.
```

------

## Zombie bebé

Rol: amenaza rápida y molesta, pero frágil.

```text
Inicial:
- Velocidad: x1.25
- Ataque: x0.80
- Vida: x0.50

Crecimiento:
- Velocidad: +0.020
- Ataque: +0.25
- Vida: +0.35
```

Perks:

```text
Nivel 5+: mayor probabilidad de esquivar hacia los lados.
Nivel 10+: al golpear aplica mini retroceso.
Nivel 20+: puede hacer sprint corto cada cierto tiempo.
Nivel 35+: difícil de detectar: menor rango de aparición del nombre.
Nivel 50+: puede aparecer acompañado de otro zombie bebé.
```

------

## Zombie aldeano

Rol: zombie más resistente y más peligroso en aldeas.

```text
Inicial:
- Velocidad: x1.00
- Ataque: x1.00
- Vida: x1.10

Crecimiento:
- Velocidad: +0.025
- Ataque: +0.32
- Vida: +0.65
```

Perks:

```text
Nivel 5+: persigue aldeanos desde más lejos.
Nivel 10+: gana defensa leve cerca de aldeas.
Nivel 20+: puede infectar aldeanos más rápido.
Nivel 35+: recibe menos daño de golems.
Nivel 50+: al morir puede dejar una nube breve de debilidad.
```

------

## Ahogado

Rol: amenaza acuática resistente.

```text
Inicial:
- Velocidad: x1.00
- Ataque: x1.00
- Vida: x1.00

Crecimiento:
- Velocidad: +0.015
- Ataque: +0.30
- Vida: +0.70
```

Perks:

```text
Nivel 5+: nada más rápido hacia el jugador.
Nivel 10+: causa lentitud breve bajo el agua.
Nivel 20+: puede arrastrar ligeramente al jugador hacia abajo.
Nivel 35+: mayor probabilidad de aparecer con tridente.
Nivel 50+: si tiene tridente, puede hacer un disparo cargado ocasional.
```

Nota:

```text
Si el ahogado tiene tridente, reducir su crecimiento de ataque a +0.20.
```

------

## Husk

Rol: zombie del desierto, resistente y agotador.

```text
Inicial:
- Velocidad: x0.95
- Ataque: x1.10
- Vida: x1.20

Crecimiento:
- Velocidad: +0.025
- Ataque: +0.35
- Vida: +0.55
```

Perks:

```text
Nivel 5+: hambre dura más tiempo.
Nivel 10+: gana resistencia al fuego parcial.
Nivel 20+: causa lentitud leve además de hambre.
Nivel 35+: gana daño extra durante el día.
Nivel 50+: crea una pequeña nube de arena al golpear, reduciendo visión brevemente.
```

------

## Esqueleto

Rol: amenaza de rango básica.

```text
Inicial:
- Velocidad: x1.00
- Ataque: x1.00
- Vida: x1.00
- Velocidad de ataque: x1.00
- Rango: x1.00

Crecimiento:
- Velocidad: +0.015
- Ataque: +0.25
- Vida: +0.35
- Velocidad de ataque: +0.030
- Rango: +0.012
```

Perks:

```text
Nivel 5+: mejor precisión.
Nivel 10+: puede retroceder mientras dispara.
Nivel 20+: probabilidad baja de disparar flecha perforante.
Nivel 35+: puede cambiar de posición después de disparar.
Nivel 50+: puede disparar una ráfaga corta ocasional.
```

------

## Stray

Rol: esqueleto de hielo, control por lentitud.

```text
Inicial:
- Velocidad: x0.95
- Ataque: x1.00
- Vida: x1.00
- Rango: x1.00

Crecimiento:
- Velocidad: +0.012
- Ataque: +0.22
- Vida: +0.38
- Rango: +0.010
```

Perks:

```text
Nivel 5+: lentitud dura más.
Nivel 10+: flechas reducen salto.
Nivel 20+: puede crear hielo temporal bajo el jugador.
Nivel 35+: gana defensa en biomas fríos.
Nivel 50+: flecha especial congela brevemente si impacta varias veces seguidas.
```

------

## Bogged

Rol: esqueleto de pantano, veneno y desgaste.

```text
Inicial:
- Velocidad: x0.90
- Ataque: x0.90
- Vida: x0.90
- Rango: x1.00

Crecimiento:
- Velocidad: +0.010
- Ataque: +0.20
- Vida: +0.35
- Rango: +0.010
```

Perks:

```text
Nivel 5+: veneno dura más.
Nivel 10+: puede aplicar debilidad breve.
Nivel 20+: deja partículas venenosas al recibir daño.
Nivel 35+: se camufla mejor en pantanos.
Nivel 50+: dispara una flecha tóxica fuerte cada cierto tiempo.
```

------

## Creeper

Rol: amenaza explosiva.

```text
Inicial:
- Velocidad: x1.00
- Vida: x1.00
- Radio explosión: x1.00
- Tiempo de ignición: x1.00

Crecimiento:
- Velocidad: +0.020
- Vida: +0.45
- Radio explosión: +0.035
- Velocidad de ignición: +0.025
```

Perks:

```text
Nivel 5+: explota un poco más rápido.
Nivel 10+: menor sonido antes de explotar.
Nivel 20+: puede iniciar ignición desde más lejos.
Nivel 35+: tiene baja probabilidad de aparecer cargado.
Nivel 50+: explosión deja fuego o daño residual breve.
```

Nota:

```text
Si "tiempo de ignición" es duración, usar división:
tiempo_ignicion = tiempo_base / (1 + 0.025 * factor_nivel)
```

------

## Araña

Rol: movilidad y presión nocturna.

```text
Inicial:
- Velocidad: x1.10
- Ataque: x1.00
- Vida: x1.00
- Salto: x1.00

Crecimiento:
- Velocidad: +0.025
- Ataque: +0.25
- Vida: +0.45
- Salto: +0.020
```

Perks:

```text
Nivel 5+: trepa más rápido.
Nivel 10+: puede saltar hacia el jugador.
Nivel 20+: esquiva lateral ocasional.
Nivel 35+: gana daño extra si ataca desde arriba.
Nivel 50+: puede aplicar telaraña temporal en el suelo.
```

------

## Araña de cueva

Rol: veneno, movilidad y espacios cerrados.

```text
Inicial:
- Velocidad: x1.15
- Ataque: x0.80
- Vida: x0.70
- Veneno: x1.00

Crecimiento:
- Velocidad: +0.020
- Ataque: +0.22
- Vida: +0.35
- Veneno: +0.040
```

Perks:

```text
Nivel 5+: veneno dura más.
Nivel 10+: puede atravesar espacios pequeños más agresivamente.
Nivel 20+: aplica lentitud breve junto con veneno.
Nivel 35+: salta desde paredes.
Nivel 50+: puede crear una telaraña temporal al golpear.
```

------

## Slime

Rol: enemigo dividido, presión por cantidad.

```text
Inicial:
- Velocidad: x1.00
- Ataque: x1.00
- Vida: x1.00
- Salto: x1.00

Crecimiento:
- Velocidad: +0.015
- Ataque: +0.25
- Vida: +0.60
- Salto: +0.020
```

Perks:

```text
Nivel 5+: salta más lejos.
Nivel 10+: empuja más al jugador.
Nivel 20+: se divide en slimes más resistentes.
Nivel 35+: puede dejar baba que ralentiza.
Nivel 50+: al dividirse, los hijos conservan parte del nivel.
```

------

## Bruja

Rol: soporte, daño mágico y desgaste.

```text
Inicial:
- Velocidad: x1.00
- Vida: x1.00
- Potencia de pociones: x1.00
- Frecuencia de pociones: x1.00

Crecimiento:
- Velocidad: +0.010
- Vida: +0.45
- Potencia de pociones: +0.25
- Frecuencia de pociones: +0.025
```

Perks:

```text
Nivel 5+: usa pociones defensivas más rápido.
Nivel 10+: puede lanzar debilidad.
Nivel 20+: puede curar mobs cercanos.
Nivel 35+: resistencia parcial a proyectiles.
Nivel 50+: puede lanzar una poción en área ampliada.
```

------

## Phantom

Rol: presión aérea nocturna.

```text
Inicial:
- Velocidad: x1.00
- Ataque: x1.00
- Vida: x1.00
- Rango de detección: x1.00

Crecimiento:
- Velocidad: +0.020
- Ataque: +0.28
- Vida: +0.40
- Rango de detección: +0.015
```

Perks:

```text
Nivel 5+: ataca con más frecuencia.
Nivel 10+: se retira más rápido después de golpear.
Nivel 20+: puede aplicar insomnio/mareo visual breve.
Nivel 35+: aparece en grupos más coordinados.
Nivel 50+: ataque en picada causa más retroceso.
```

------

## Silverfish

Rol: swarm, sorpresa y castigo por minería.

```text
Inicial:
- Velocidad: x1.15
- Ataque: x0.70
- Vida: x0.40

Crecimiento:
- Velocidad: +0.020
- Ataque: +0.20
- Vida: +0.30
```

Perks:

```text
Nivel 5+: llama silverfish cercanos más rápido.
Nivel 10+: esquiva después de recibir daño.
Nivel 20+: puede esconderse otra vez si no está en combate.
Nivel 35+: aumenta daño en grupo.
Nivel 50+: puede invocar una pequeña oleada al morir.
```

------

## Endermite

Rol: mob pequeño, rápido y molesto.

```text
Inicial:
- Velocidad: x1.20
- Ataque: x0.70
- Vida: x0.40

Crecimiento:
- Velocidad: +0.020
- Ataque: +0.22
- Vida: +0.28
```

Perks:

```text
Nivel 5+: difícil de golpear, hitbox agresiva.
Nivel 10+: puede hacer micro-teleport corto.
Nivel 20+: atrae Endermen cercanos.
Nivel 35+: aplica desorientación visual breve.
Nivel 50+: se duplica con baja probabilidad al recibir daño.
```

------

## Guardian

Rol: defensa acuática de rango.

```text
Inicial:
- Velocidad: x1.00
- Ataque: x1.00
- Vida: x1.00
- Rango: x1.00
- Daño de espinas: x1.00

Crecimiento:
- Velocidad: +0.012
- Ataque: +0.30
- Vida: +0.55
- Rango: +0.012
- Daño de espinas: +0.20
```

Perks:

```text
Nivel 5+: carga el láser más rápido.
Nivel 10+: más daño de espinas.
Nivel 20+: puede aplicar fatiga minera breve.
Nivel 35+: gana defensa si está cerca de monumento.
Nivel 50+: láser puede saltar a otro objetivo cercano.
```

------

## Elder Guardian

Rol: mini-boss acuático.

```text
Inicial:
- Velocidad: x0.80
- Ataque: x1.30
- Vida: x2.50
- Rango: x1.20
- Daño de espinas: x1.30

Crecimiento:
- Velocidad: +0.008
- Ataque: +0.35
- Vida: +0.80
- Rango: +0.010
- Daño de espinas: +0.25
```

Perks:

```text
Nivel 5+: fatiga minera dura más.
Nivel 10+: resistencia alta a proyectiles.
Nivel 20+: mejora guardianes cercanos.
Nivel 35+: pulso de daño en área bajo el agua.
Nivel 50+: escudo temporal después de recibir mucho daño.
```

------

## Breeze

Rol: movilidad, viento y control de posición.

```text
Inicial:
- Velocidad: x1.15
- Ataque: x0.90
- Vida: x1.00
- Knockback: x1.00

Crecimiento:
- Velocidad: +0.020
- Ataque: +0.22
- Vida: +0.40
- Knockback: +0.035
```

Perks:

```text
Nivel 5+: salta más alto y más seguido.
Nivel 10+: wind charge empuja más.
Nivel 20+: puede desactivar antorchas/botones cercanos.
Nivel 35+: esquiva proyectiles con mayor frecuencia.
Nivel 50+: crea una ráfaga circular que empuja a varios jugadores.
```

------

## Creaking

Rol: enemigo de terror, presión psicológica y persecución.

```text
Inicial:
- Velocidad: x1.00
- Ataque: x1.00
- Vida efectiva: x1.00
- Rango de persecución: x1.00

Crecimiento:
- Velocidad: +0.018
- Ataque: +0.30
- Vida efectiva: +0.50
- Rango de persecución: +0.015
```

Perks:

```text
Nivel 5+: se mueve más rápido cuando no lo miran.
Nivel 10+: tarda menos en reactivar persecución.
Nivel 20+: puede apagar luces cercanas temporalmente.
Nivel 35+: su corazón es más difícil de ubicar.
Nivel 50+: puede invocar raíces/obstáculos breves en el suelo.
```

------

# Illagers y raids

## Pillager

Rol: atacante de rango medio.

```text
Inicial:
- Velocidad: x1.00
- Ataque: x1.00
- Vida: x1.00
- Recarga: x1.00
- Rango: x1.00

Crecimiento:
- Velocidad: +0.015
- Ataque: +0.25
- Vida: +0.40
- Velocidad de recarga: +0.025
- Rango: +0.012
```

Perks:

```text
Nivel 5+: mejor precisión.
Nivel 10+: retrocede al disparar.
Nivel 20+: puede disparar flecha con knockback.
Nivel 35+: llama refuerzos cercanos en raids.
Nivel 50+: ráfaga de dos disparos ocasional.
```

------

## Vindicator

Rol: melee de alto daño.

```text
Inicial:
- Velocidad: x1.05
- Ataque: x1.30
- Vida: x1.10

Crecimiento:
- Velocidad: +0.018
- Ataque: +0.40
- Vida: +0.50
```

Perks:

```text
Nivel 5+: sprint corto al iniciar combate.
Nivel 10+: golpe causa más knockback.
Nivel 20+: gana furia si baja de media vida.
Nivel 35+: puede bloquear parcialmente ataques frontales.
Nivel 50+: golpe pesado cada cierto tiempo.
```

------

## Evoker

Rol: mago/invocador.

```text
Inicial:
- Velocidad: x1.00
- Ataque mágico: x1.00
- Vida: x1.00
- Frecuencia de hechizos: x1.00

Crecimiento:
- Velocidad: +0.008
- Ataque mágico: +0.35
- Vida: +0.45
- Frecuencia de hechizos: +0.020
```

Perks:

```text
Nivel 5+: invoca Vex más rápido.
Nivel 10+: colmillos aparecen en patrón más amplio.
Nivel 20+: puede dar resistencia a illagers cercanos.
Nivel 35+: teletransporte corto si está rodeado.
Nivel 50+: invoca Vex élite ocasional.
```

------

## Vex

Rol: amenaza voladora de burst.

```text
Inicial:
- Velocidad: x1.20
- Ataque: x1.00
- Vida: x0.60

Crecimiento:
- Velocidad: +0.018
- Ataque: +0.30
- Vida: +0.30
```

Perks:

```text
Nivel 5+: atraviesa y reposiciona más rápido.
Nivel 10+: ataque causa mini knockback.
Nivel 20+: recibe menos daño de proyectiles.
Nivel 35+: golpea en grupo con otros Vex.
Nivel 50+: breve invisibilidad después de atacar.
```

------

## Ravager

Rol: tanque de raid, control por embestida.

```text
Inicial:
- Velocidad: x0.95
- Ataque: x1.50
- Vida: x2.50
- Knockback: x1.30

Crecimiento:
- Velocidad: +0.012
- Ataque: +0.40
- Vida: +0.85
- Knockback: +0.030
```

Perks:

```text
Nivel 5+: rompe hojas y obstáculos más agresivamente.
Nivel 10+: embestida más larga.
Nivel 20+: rugido empuja más.
Nivel 35+: reduce daño frontal.
Nivel 50+: puede aturdir brevemente con embestida directa.
```

------

# Nether

## Blaze

Rol: rango de fuego.

```text
Inicial:
- Velocidad: x1.00
- Ataque: x1.00
- Vida: x1.00
- Frecuencia de disparo: x1.00
- Rango: x1.00

Crecimiento:
- Velocidad: +0.012
- Ataque: +0.30
- Vida: +0.45
- Frecuencia de disparo: +0.025
- Rango: +0.012
```

Perks:

```text
Nivel 5+: prende fuego por más tiempo.
Nivel 10+: ráfagas más precisas.
Nivel 20+: gana aura de fuego cercana.
Nivel 35+: resistencia alta a proyectiles cuando carga.
Nivel 50+: disparo explosivo ocasional pequeño.
```

------

## Ghast

Rol: artillería aérea.

```text
Inicial:
- Velocidad: x1.00
- Ataque explosivo: x1.00
- Vida: x1.00
- Rango: x1.00

Crecimiento:
- Velocidad: +0.010
- Ataque explosivo: +0.30
- Vida: +0.50
- Rango: +0.015
```

Perks:

```text
Nivel 5+: dispara más seguido.
Nivel 10+: proyectiles más rápidos.
Nivel 20+: explosión prende fuego.
Nivel 35+: se aleja mejor del jugador.
Nivel 50+: dispara doble proyectil ocasional.
```

------

## Wither Skeleton

Rol: melee letal por efecto Wither.

```text
Inicial:
- Velocidad: x1.00
- Ataque: x1.20
- Vida: x1.40
- Duración Wither: x1.00

Crecimiento:
- Velocidad: +0.015
- Ataque: +0.35
- Vida: +0.60
- Duración Wither: +0.035
```

Perks:

```text
Nivel 5+: Wither dura más.
Nivel 10+: resistencia parcial al fuego y proyectiles.
Nivel 20+: golpe puede reducir curación.
Nivel 35+: aura Wither leve si está muy cerca.
Nivel 50+: al morir deja nube Wither breve.
```

------

## Magma Cube

Rol: slime del Nether, daño por contacto y división.

```text
Inicial:
- Velocidad: x1.00
- Ataque: x1.10
- Vida: x1.20
- Salto: x1.00

Crecimiento:
- Velocidad: +0.015
- Ataque: +0.30
- Vida: +0.65
- Salto: +0.020
```

Perks:

```text
Nivel 5+: salto más alto.
Nivel 10+: contacto puede prender fuego brevemente.
Nivel 20+: hijos conservan más vida.
Nivel 35+: deja fuego temporal al caer.
Nivel 50+: golpe de caída causa daño en área pequeño.
```

------

## Hoglin

Rol: bestia melee con knockback.

```text
Inicial:
- Velocidad: x1.00
- Ataque: x1.30
- Vida: x1.50
- Knockback: x1.20

Crecimiento:
- Velocidad: +0.015
- Ataque: +0.38
- Vida: +0.65
- Knockback: +0.030
```

Perks:

```text
Nivel 5+: embiste desde más lejos.
Nivel 10+: más knockback vertical.
Nivel 20+: resistencia frontal.
Nivel 35+: furia si baja de media vida.
Nivel 50+: puede lanzar al jugador hacia arriba con embestida.
```

------

## Zoglin

Rol: versión corrupta, agresiva y caótica.

```text
Inicial:
- Velocidad: x1.05
- Ataque: x1.40
- Vida: x1.60
- Knockback: x1.30

Crecimiento:
- Velocidad: +0.017
- Ataque: +0.42
- Vida: +0.70
- Knockback: +0.035
```

Perks:

```text
Nivel 5+: ataca cualquier objetivo cercano.
Nivel 10+: embestida más violenta.
Nivel 20+: inmunidad alta a efectos de miedo/repulsión.
Nivel 35+: gana velocidad tras matar.
Nivel 50+: entra en frenesí temporal al recibir mucho daño.
```

------

## Piglin Brute

Rol: élite melee del Nether.

```text
Inicial:
- Velocidad: x1.05
- Ataque: x1.50
- Vida: x1.60

Crecimiento:
- Velocidad: +0.015
- Ataque: +0.42
- Vida: +0.65
```

Perks:

```text
Nivel 5+: detecta jugadores desde más lejos.
Nivel 10+: ignora distracciones con oro.
Nivel 20+: golpe pesado con más knockback.
Nivel 35+: defensa parcial si está en Bastion.
Nivel 50+: puede entrar en furia y atacar más rápido.
```

------

## Piglin

Rol: neutral armado, peligroso en grupo.

```text
Inicial:
- Velocidad: x1.00
- Ataque: x1.00
- Vida: x1.00
- Precisión: x1.00

Crecimiento:
- Velocidad: +0.012
- Ataque: +0.28
- Vida: +0.45
- Precisión: +0.015
```

Perks:

```text
Nivel 5+: llama aliados más rápido.
Nivel 10+: mejor precisión con ballesta.
Nivel 20+: puede perseguir más tiempo.
Nivel 35+: gana bonus en grupo.
Nivel 50+: líder de grupo: mejora piglins cercanos.
```

------

## Zombified Piglin

Rol: neutral de castigo colectivo.

```text
Inicial:
- Velocidad: x1.00
- Ataque: x1.10
- Vida: x1.10

Crecimiento:
- Velocidad: +0.012
- Ataque: +0.32
- Vida: +0.55
```

Perks:

```text
Nivel 5+: llama aliados desde más lejos.
Nivel 10+: retiene agresión por más tiempo.
Nivel 20+: gana velocidad cuando está en grupo.
Nivel 35+: resistencia parcial al fuego y knockback.
Nivel 50+: horda: aumenta daño por cada aliado cercano.
```

------

# End

## Enderman

Rol: amenaza de teletransporte.

```text
Inicial:
- Velocidad: x1.10
- Ataque: x1.20
- Vida: x1.50
- Frecuencia de teleport: x1.00

Crecimiento:
- Velocidad: +0.015
- Ataque: +0.35
- Vida: +0.55
- Frecuencia de teleport: +0.020
```

Perks:

```text
Nivel 5+: teletransporte más frecuente.
Nivel 10+: puede aparecer detrás del jugador.
Nivel 20+: resistencia mayor a proyectiles.
Nivel 35+: puede apagar antorchas o mover bloques cercanos.
Nivel 50+: golpe aplica desorientación breve.
```

------

## Shulker

Rol: defensa, levitación y control vertical.

```text
Inicial:
- Ataque: x1.00
- Vida: x1.40
- Armadura: x1.00
- Frecuencia de disparo: x1.00

Crecimiento:
- Ataque: +0.28
- Vida: +0.60
- Armadura: +0.025
- Frecuencia de disparo: +0.020
```

Perks:

```text
Nivel 5+: proyectiles más rápidos.
Nivel 10+: levitación dura más.
Nivel 20+: se teletransporta mejor si está en peligro.
Nivel 35+: proyectiles pueden girar más agresivamente.
Nivel 50+: dispara dos proyectiles ocasionalmente.
```

------

# Bosses y amenazas especiales

## Warden

Rol: amenaza extrema, no debe ser spawn común.

```text
Inicial:
- Velocidad: x1.00
- Ataque: x2.50
- Vida: x5.00
- Rango sónico: x1.00

Crecimiento:
- Velocidad: +0.008
- Ataque: +0.35
- Vida: +0.90
- Rango sónico: +0.010
```

Perks:

```text
Nivel 5+: detecta vibraciones desde más lejos.
Nivel 10+: sonic boom hace más knockback.
Nivel 20+: oscuridad dura más.
Nivel 35+: recibe menos daño si el jugador está lejos.
Nivel 50+: rugido aturde brevemente.
```

Nota:

```text
El Warden debería usarse como evento, zona especial o castigo de exploración profunda.
```

------

## Wither

Rol: boss destructivo.

```text
Inicial:
- Velocidad: x1.00
- Ataque: x2.00
- Vida: x4.00
- Explosión: x1.00
- Frecuencia de disparo: x1.00

Crecimiento:
- Velocidad: +0.008
- Ataque: +0.35
- Vida: +0.85
- Explosión: +0.020
- Frecuencia de disparo: +0.015
```

Perks:

```text
Nivel 5+: Wither dura más.
Nivel 10+: mayor resistencia a proyectiles.
Nivel 20+: invoca esqueletos Wither ocasionalmente.
Nivel 35+: explosiones dejan nube Wither.
Nivel 50+: fase final más agresiva.
```

------

## Ender Dragon

Rol: boss final.

```text
Inicial:
- Velocidad: x1.00
- Ataque: x2.00
- Vida: x6.00
- Daño de aliento: x1.00

Crecimiento:
- Velocidad: +0.006
- Ataque: +0.30
- Vida: +0.90
- Daño de aliento: +0.030
```

Perks:

```text
Nivel 5+: embestidas más frecuentes.
Nivel 10+: aliento dura más.
Nivel 20+: invoca Endermen agresivos.
Nivel 35+: cristales regeneran más rápido.
Nivel 50+: fase final con ataques más seguidos.
```

------

# Resumen por tipo de mob

## Mobs tanque

```text
Zombie
Husk
Ahogado
Ravager
Hoglin
Zoglin
Piglin Brute
Elder Guardian
Warden
```

Escalan más en:

```text
vida
resistencia
knockback
```

------

## Mobs rápidos

```text
Zombie bebé
Araña
Araña de cueva
Endermite
Vex
Phantom
Breeze
```

Escalan más en:

```text
movilidad
evasión
ataques rápidos
```

Pero su vida debe crecer menos.

------

## Mobs de rango

```text
Esqueleto
Stray
Bogged
Pillager
Blaze
Ghast
Guardian
Shulker
```

Escalan con cuidado en:

```text
rango
frecuencia de ataque
precisión
```

No deben escalar demasiado rápido porque pueden volverse injustos.

------

## Mobs de control

```text
Witch
Stray
Bogged
Shulker
Breeze
Creaking
Warden
```

Escalan en:

```text
duración de efectos
control de movimiento
debuffs
presión psicológica
```

------

## Mobs de horda

```text
Zombie
Silverfish
Slime
Magma Cube
Zombified Piglin
Piglin
Vex
```

Escalan en:

```text
cantidad
llamado de aliados
sinergia de grupo
división
```

# Sistema de niveles para el jugador

## Objetivo

El jugador también debe escalar con el nivel para poder enfrentar mobs más fuertes a medida que explora zonas más lejanas.

El escalado del jugador debe ser más controlado que el de los mobs, porque el jugador ya tiene ventajas adicionales:

```text
- inteligencia
- armadura
- armas
- encantamientos
- pociones
- escudos
- comida
- bloques
- estrategia
```

Por eso, el jugador no debe crecer igual de rápido que los mobs. Debe mejorar lo suficiente para sobrevivir, pero seguir dependiendo de equipo, habilidad y preparación.

------

# Regla general de escalado

Usar una curva suave:

```text
factor_nivel = (nivel - 1)^0.75
```

Luego:

```text
stat_final = stat_base * (multiplicador_inicial + crecimiento * factor_nivel)
```

El jugador usa `0.75` en vez de `0.85`, porque debe escalar más lento que los mobs.

------

# Estadísticas principales

## Vida máxima

La vida debe subir lentamente. Si sube demasiado, el jugador deja de tener miedo.

```text
vida_maxima = vida_base * (1 + 0.18 * factor_nivel)
```

Ejemplo con vida base de 20 HP:

```text
Nivel 1  = 20 HP
Nivel 5  ≈ 30 HP
Nivel 10 ≈ 39 HP
Nivel 20 ≈ 53 HP
Nivel 50 ≈ 87 HP
```

------

## Daño cuerpo a cuerpo

El daño del jugador debe escalar de forma moderada, porque también depende del arma.

```text
daño_melee = daño_base * (1 + 0.16 * factor_nivel)
```

Esto aplica sobre el daño final del arma.

Ejemplo:

```text
Espada de hierro base: 6 daño

Nivel 1  = 6.0
Nivel 5  ≈ 8.7
Nivel 10 ≈ 11.0
Nivel 20 ≈ 14.8
Nivel 50 ≈ 23.8
```

------

## Daño a distancia

El daño a distancia debe escalar menos que el melee, porque permite atacar sin exponerse.

```text
daño_rango = daño_base * (1 + 0.12 * factor_nivel)
```

Esto aplica a:

```text
- arco
- ballesta
- tridente lanzado
```

------

## Defensa natural

La defensa natural debe ser baja. La armadura debe seguir siendo importante.

```text
defensa_natural = 0.02 * factor_nivel
```

Esta defensa reduce daño recibido de forma porcentual.

Ejemplo aproximado:

```text
Nivel 1  = 0%
Nivel 5  ≈ 6%
Nivel 10 ≈ 10%
Nivel 20 ≈ 18%
Nivel 50 ≈ 37%
```

Recomendación:

```text
La defensa natural debe aplicarse después de la armadura.
```

Así el jugador con buena armadura mejora, pero no se vuelve invulnerable demasiado rápido.

------

## Regeneración natural

La regeneración debe escalar poco. Si escala demasiado, se rompe el combate.

```text
regeneracion = regeneracion_base * (1 + 0.06 * factor_nivel)
```

Esto representa una mejora leve en recuperación, no una regeneración absurda.

------

## Velocidad

La velocidad debe escalar muy poco.

```text
velocidad = velocidad_base * (1 + 0.015 * factor_nivel)
```

Ejemplo:

```text
Nivel 1  = x1.00
Nivel 10 ≈ x1.08
Nivel 20 ≈ x1.14
Nivel 50 ≈ x1.28
```

La velocidad es una de las stats más peligrosas. Un jugador demasiado rápido puede ignorar muchos mobs.

------

## Resistencia al knockback

Debe subir de forma moderada para que mobs fuertes no vuelvan injugable el combate.

```text
resistencia_knockback = 0.015 * factor_nivel
```

Ejemplo:

```text
Nivel 10 ≈ 6%
Nivel 20 ≈ 10%
Nivel 50 ≈ 28%
```

------

## Suerte / loot bonus

Esta stat puede escalar suavemente para recompensar exploración.

```text
bonus_loot = 0.025 * factor_nivel
```

Ejemplo:

```text
Nivel 10 ≈ 13%
Nivel 20 ≈ 23%
Nivel 50 ≈ 46%
```

Debe afectar principalmente:

```text
- drops raros
- experiencia obtenida
- pequeñas mejoras de loot
```

No debería duplicar diamantes ni objetos importantes demasiado fácil.

------

# Perks del jugador

El jugador puede desbloquear perks por nivel. Estos perks deben mejorar calidad de vida, supervivencia y opciones tácticas, no solo daño bruto.

## Nivel 5+

```text
Perk: Instinto de combate

Efecto:
- El jugador puede ver el nivel y la vida de mobs al apuntarlos.
- Mobs de nivel muy superior muestran un indicador de peligro.
```

Ejemplo:

```text
Zombie Nivel 18
❤ 180 / 180
Amenaza alta
```

------

## Nivel 10+

```text
Perk: Aguante

Efecto:
- El hambre baja ligeramente más lento.
- El jugador recibe un poco menos de daño por caída.
```

Fórmula sugerida:

```text
reduccion_hambre = 5%
reduccion_daño_caida = 8%
```

------

## Nivel 15+

```text
Perk: Dominio de armas

Efecto:
- Cambiar de arma es ligeramente más rápido.
- El primer golpe después de cambiar de arma tiene un pequeño bonus.
```

Bonus sugerido:

```text
+8% daño en el primer golpe
Cooldown interno: 8 segundos
```

------

## Nivel 20+

```text
Perk: Superviviente

Efecto:
- Si el jugador baja de 25% de vida, recibe resistencia breve.
```

Efecto sugerido:

```text
Resistencia I durante 3 segundos
Cooldown: 90 segundos
```

Este perk evita muertes injustas, pero no permite abusarlo.

------

## Nivel 25+

```text
Perk: Paso firme

Efecto:
- Menor retroceso recibido.
- Menor duración de lentitud.
```

Valores sugeridos:

```text
-10% knockback recibido
-10% duración de lentitud
```

------

## Nivel 30+

```text
Perk: Cazador

Efecto:
- El jugador hace más daño a mobs de nivel inferior.
- No aplica contra bosses.
```

Fórmula:

```text
bonus = min(0.20, diferencia_nivel * 0.01)
```

Ejemplo:

```text
Jugador nivel 30 vs mob nivel 20 = +10% daño
Jugador nivel 30 vs mob nivel 5 = +20% daño máximo
```

------

## Nivel 40+

```text
Perk: Resistencia mental

Efecto:
- Reduce duración de efectos negativos.
```

Valores sugeridos:

```text
Veneno: -10%
Wither: -10%
Lentitud: -15%
Debilidad: -10%
Oscuridad: -10%
```

------

## Nivel 50+

```text
Perk: Última oportunidad

Efecto:
- Si un golpe iba a matar al jugador, queda en 1 HP.
- Luego recibe regeneración breve.
```

Limitaciones:

```text
Cooldown: 10 minutos
No funciona contra caída al vacío
No funciona contra /kill
No funciona si el daño supera demasiado la vida máxima
```

------

# Experiencia y subida de nivel

El jugador debe subir de nivel principalmente por exploración y combate.

## Fuentes de experiencia de nivel

```text
- matar mobs de nivel similar o superior
- explorar nuevas zonas
- derrotar mini-bosses
- completar estructuras
- sobrevivir eventos
```

No conviene que el jugador suba demasiado matando mobs débiles.

------

## Fórmula de experiencia requerida

```text
xp_requerida = 100 * nivel^1.45
```

Ejemplos:

```text
Nivel 1 → 2: 100 XP
Nivel 5 → 6: 1.031 XP
Nivel 10 → 11: 2.818 XP
Nivel 20 → 21: 7.688 XP
Nivel 50 → 51: 28.922 XP
```

------

## XP por matar mobs

```text
xp_ganada = xp_base_mob * multiplicador_diferencia
```

Multiplicador por diferencia de nivel:

```text
mob 10+ niveles menor: x0.10
mob 5 niveles menor: x0.40
mob nivel similar: x1.00
mob 5 niveles mayor: x1.50
mob 10+ niveles mayor: x2.00
```

Esto evita farmear zonas fáciles.

------

# Escalado recomendado del jugador

Resumen:

```text
Vida: crecimiento medio
Daño melee: crecimiento medio
Daño rango: crecimiento bajo
Defensa natural: crecimiento bajo/medio
Regeneración: crecimiento bajo
Velocidad: crecimiento muy bajo
Knockback resistance: crecimiento bajo
Loot bonus: crecimiento medio
```

Tabla:

| Stat                 | Crecimiento | Motivo                               |
| -------------------- | ----------- | ------------------------------------ |
| Vida                 | 0.18        | Sobrevivir más sin romper el combate |
| Daño melee           | 0.16        | Premia combate directo               |
| Daño rango           | 0.12        | Rango es más seguro                  |
| Defensa natural      | 0.02        | La armadura sigue importando         |
| Regeneración         | 0.06        | Mejora leve, no inmortalidad         |
| Velocidad            | 0.015       | Evita que el jugador kitee todo      |
| Knockback resistance | 0.015       | Reduce frustración                   |
| Loot bonus           | 0.025       | Recompensa progresión                |

------

# Fórmulas finales recomendadas

```text
factor_nivel = (nivel - 1)^0.75

vida_maxima = vida_base * (1 + 0.18 * factor_nivel)

daño_melee = daño_base * (1 + 0.16 * factor_nivel)

daño_rango = daño_base * (1 + 0.12 * factor_nivel)

defensa_natural = 0.02 * factor_nivel

regeneracion = regeneracion_base * (1 + 0.06 * factor_nivel)

velocidad = velocidad_base * (1 + 0.015 * factor_nivel)

resistencia_knockback = 0.015 * factor_nivel

bonus_loot = 0.025 * factor_nivel
```

------

# Balance contra mobs

Los mobs usan:

```text
factor_mob = (nivel - 1)^0.85
```

El jugador usa:

```text
factor_jugador = (nivel - 1)^0.75
```

Esto significa que los mobs escalan un poco más rápido que el jugador.

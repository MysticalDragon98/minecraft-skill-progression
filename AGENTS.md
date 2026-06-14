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

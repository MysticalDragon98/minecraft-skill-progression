# Progression Mod

**Fabric Loader:**  >=0.19.2
**Minecraft:** 26.1.2
**Fabric Loader:** >=0.19.2
**Java:** >=25
**Fabric API:** 0.151.0+26.1.2

El mod debe ser compatible con Fabric 26.1.2.
Debe compilarse e instalarse para esa misma versión.

## Progression Mod

Este mod maneja la progresión del juego, mejorando la forma en que se hacen las cosas en el juego a traves del tiempo.

Este mod cambia la forma en como se maneja la XP, la XP global se mantiene pero se agregan nuevas barras de XP internas que aumentan la cantidad requerida exponencialmente por un factor de *1.2, con cada nivel aumentando la caracteristica necesaria.

## Minado

(Las siguientes reglas aplican para todo tipo de minado, a mano y con herramientas)

Al principio del juego, la velocidad de minado esta configurada asi:

**Velocidad de Minado Inicial:** x0.2
**Experiencia Base:** 10
**Experiencia necesaria por nivel:** Experiencia Base * (1.21^Nivel)
**Aumento de velocidad por nivel:** x0.1
**Experiencia obtenida por bloque:** 1

La experiencia es independiente para las siguientes habilidades:

- Picado a mano
- Cavado con pala
- Talado con hacha
- Minado con pico

La experiencia solo se obtiene al minar un material compatible con el tipo de herramienta usada

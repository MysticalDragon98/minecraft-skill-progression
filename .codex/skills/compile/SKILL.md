---
name: compile
description: Compile the Minecraft Fabric progression mod after applying requested code changes. Use when the user asks Codex to build, compile, verify compilation, or prepare the mod artifact for this repository.
---

# Compile

Lee `AGENTS.md` antes de modificar o compilar el proyecto.

Aplica los cambios no commiteados se ven en el AGENTS.md sobre el codigo respetando las instrucciones del repositorio.

Ejecuta:

```bash
mc-mods build
```

Reporta si la compilacion termina correctamente. Si falla, resume el error relevante y corrige el problema cuando sea posible.

Luego commitea los cambios.

Ejecuta la skill $validate para asegurarte que todo esta perfecto e itera hasta que este todo ok
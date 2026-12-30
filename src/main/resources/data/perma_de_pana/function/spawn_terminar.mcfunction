# Recoge lo que botó el terreno reemplazado y libera los chunks.
execute at @e[type=minecraft:marker,tag=perma_spawn,limit=1] run kill @e[type=minecraft:item,distance=..75]
execute at @e[type=minecraft:marker,tag=perma_spawn,limit=1] run forceload remove ~-48 ~-48 ~47 ~47
kill @e[type=minecraft:marker,tag=perma_spawn]
tellraw @a "Yggdrasil está en pie."

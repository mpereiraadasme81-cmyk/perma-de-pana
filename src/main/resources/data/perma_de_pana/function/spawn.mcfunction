# Construye el spawn de Yggdrasil con el suelo a la altura de quien lo ejecuta.
execute align xyz run summon minecraft:marker ~ ~-1 ~ {Tags:["perma_spawn"]}
forceload add ~-48 ~-48 ~47 ~47
tellraw @a "Levantando Yggdrasil..."
schedule function perma_de_pana:spawn_construir 5s

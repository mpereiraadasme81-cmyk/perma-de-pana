# Lo llama perma_de_pana:spawn cuando el terreno ya está cargado.
execute at @e[type=minecraft:marker,tag=perma_spawn,limit=1] run place template perma_de_pana:yggdrasil_0_0_0 ~-48 ~-48 ~-48
execute at @e[type=minecraft:marker,tag=perma_spawn,limit=1] run place template perma_de_pana:yggdrasil_0_0_1 ~-48 ~-48 ~
execute at @e[type=minecraft:marker,tag=perma_spawn,limit=1] run place template perma_de_pana:yggdrasil_0_1_0 ~-48 ~ ~-48
execute at @e[type=minecraft:marker,tag=perma_spawn,limit=1] run place template perma_de_pana:yggdrasil_0_1_1 ~-48 ~ ~
execute at @e[type=minecraft:marker,tag=perma_spawn,limit=1] run place template perma_de_pana:yggdrasil_0_2_0 ~-48 ~48 ~-48
execute at @e[type=minecraft:marker,tag=perma_spawn,limit=1] run place template perma_de_pana:yggdrasil_0_2_1 ~-48 ~48 ~
execute at @e[type=minecraft:marker,tag=perma_spawn,limit=1] run place template perma_de_pana:yggdrasil_1_0_0 ~ ~-48 ~-48
execute at @e[type=minecraft:marker,tag=perma_spawn,limit=1] run place template perma_de_pana:yggdrasil_1_0_1 ~ ~-48 ~
execute at @e[type=minecraft:marker,tag=perma_spawn,limit=1] run place template perma_de_pana:yggdrasil_1_1_0 ~ ~ ~-48
execute at @e[type=minecraft:marker,tag=perma_spawn,limit=1] run place template perma_de_pana:yggdrasil_1_1_1 ~ ~ ~
execute at @e[type=minecraft:marker,tag=perma_spawn,limit=1] run place template perma_de_pana:yggdrasil_1_2_0 ~ ~48 ~-48
execute at @e[type=minecraft:marker,tag=perma_spawn,limit=1] run place template perma_de_pana:yggdrasil_1_2_1 ~ ~48 ~
execute at @e[type=minecraft:marker,tag=perma_spawn,limit=1] run setworldspawn ~ ~1 ~43 180 -15
gamerule respawn_radius 1
schedule function perma_de_pana:spawn_terminar 2s

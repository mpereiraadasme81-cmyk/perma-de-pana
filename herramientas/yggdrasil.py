"""Genera el spawn de Yggdrasil como plantillas .nbt (y=0 es el suelo de la plaza)."""
import gzip, math, os, random, struct, sys
from math import cos, sin, pi, radians, hypot, atan2
OUT, BLOCKS = sys.argv[1], sys.argv[2]
random.seed(9)
W = {}      # (x,y,z) -> (estado, nbt)
def put(x, y, z, b, nbt=None, si=None):
    k = (int(round(x)), int(round(y)), int(round(z)))
    if si is not None and not si(W.get(k, (None,))[0]): return
    W[k] = (b, nbt)
def get(x, y, z): return W.get((int(round(x)), int(round(y)), int(round(z))), (None,))[0]
def pol(r, a): return r*cos(radians(a)), r*sin(radians(a))
P = [random.uniform(0, 2*pi) for _ in range(12)]
def noise(x, z, s=1.0):
    return (sin(x*.21*s+P[0])*cos(z*.17*s+P[1]) + sin((x+z)*.13*s+P[2]) + .6*sin(x*.43*s+P[3])*sin(z*.39*s+P[4]))/2.6
def pick(*w):
    t = random.uniform(0, sum(w[1::2]))
    for b, p in zip(w[::2], w[1::2]):
        t -= p
        if t <= 0: return b
    return w[0]
def adiff(a, b): return abs((a-b+180) % 360-180)

RAICES = [270, 30, 150]          # Urd, Mimir, Hvergelmir
SALIDAS = [90, 210, 330]         # caminos
AIRE = 'air'

# ---------- Suelo ----------
def piedra_camino(): return pick('stone_bricks',4,'cracked_stone_bricks',1.5,'mossy_stone_bricks',2.5,'cobblestone',2,'mossy_cobblestone',2,'gravel',1,'andesite',2)
for x in range(-47, 48):
    for z in range(-47, 48):
        r = hypot(x, z); a = math.degrees(atan2(z, x))
        borde = 43+3*noise(x, z)
        if r > borde: continue
        prof = int(3+11*max(0, 1-(r/borde)**2)**.5 + 2*noise(z, x, 2))
        for y in range(-prof, 0):
            put(x, y, z, 'dirt' if y > -4 else pick('stone',6,'andesite',2,'tuff',1))
        for y in range(1, 22): put(x, y, z, AIRE)
        n = noise(x, z, 2)
        put(x, 0, z, 'moss_block' if n > .35 else 'podzol' if n < -.5 else 'coarse_dirt' if random.random() < .04 else 'grass_block')
        camino = abs(r-27.5) <= 1.6+.3*n or (r <= 14.5+n)
        for s in SALIDAS:
            d = r*sin(radians(adiff(a, s))) if adiff(a, s) < 90 else 99
            if d <= 2.2+.4*n and r > 10: camino = True
        if camino: put(x, 0, z, piedra_camino())
        elif random.random() < .30:
            b = pick('short_grass',9,'fern',5,'azalea',.4,'white_tulip',.4,'blue_orchid',.2,'lily_of_the_valley',.7,'oxeye_daisy',.6,'moss_carpet',1.2,'firefly_bush',.35)
            put(x, 1, z, b)

# ---------- Tronco ----------
def corteza(v):
    return pick('spruce_wood',6,'dark_oak_wood',1) if v < -.4 else pick('oak_wood',6,'spruce_wood',1) if v < .5 else pick('oak_wood',3,'stripped_oak_wood',1.2)
ALTO = 50
def radio(y): return 5.0 + 4.2*math.exp(-y/6.5) + 1.0*max(0, (30-y)/30) - 1.6*max(0, (y-30)/20)
def eje(y): return 1.6*sin(y*.07), 1.3*sin(y*.055+1.2)-1.3*sin(1.2)
for y in range(-5, ALTO):
    cx, cz = eje(max(y, 0)); R = radio(max(y, 0))
    for x in range(-14, 15):
        for z in range(-14, 15):
            t = atan2(z-cz, x-cx); d = hypot(x-cx, z-cz)
            v = .65*sin(6*t+.11*y)+.35*sin(11*t-.07*y+2)
            if d <= R*(1+.13*v):
                put(x, y, z, corteza(v+random.uniform(-.25, .25)))
def en_tronco(x, y, z):
    cx, cz = eje(max(y, 0)); return hypot(x-cx, z-cz) < radio(max(y, 0))*.95

# ---------- Trazos gruesos (raíces y ramas) ----------
def trazo(pts, r0, r1, pasos=90, solo_madera=True):
    n = len(pts)-1
    def b(t):
        q = [list(p) for p in pts]
        while len(q) > 1: q = [[u*(1-t)+w*t for u, w in zip(a, c)] for a, c in zip(q, q[1:])]
        return q[0]
    for i in range(pasos+1):
        t = i/pasos; x, y, z = b(t); r = r0+(r1-r0)*t; k = int(r+1.5)
        for dx in range(-k, k+1):
            for dy in range(-k, k+1):
                for dz in range(-k, k+1):
                    X, Y, Z = round(x)+dx, round(y)+dy, round(z)+dz
                    d = math.dist((X, Y, Z), (x, y, z))
                    if d <= r and get(X, Y, Z) not in MADERA:
                        v = .8*sin(3*atan2(Y-y, hypot(X-x, Z-z)+.01)+.5*t*pasos*.2)+.3
                        put(X, Y, Z, corteza(v+random.uniform(-.3, .3)))
    return b
MADERA = {'dark_oak_wood', 'spruce_wood', 'oak_wood', 'stripped_oak_wood'}
for a in RAICES:                                    # tres grandes raíces, cada una a su pozo
    lado = 7
    trazo([(*pol(4, a)[:1], 9, pol(4, a)[1]), (pol(13, a+lado)[0], 13, pol(13, a+lado)[1]), (pol(16, a-lado)[0], 0, pol(16, a-lado)[1]), (pol(19.5, a)[0], -1.5, pol(19.5, a)[1])], 3.0, 1.3)
for s in SALIDAS:                                   # raíces menores, a los lados de cada entrada
    for off, L in ((-33, 15), (33, 16), (-21, 12), (22, 11.5)):
        a = s+off
        trazo([(pol(6, a)[0], 6, pol(6, a)[1]), (pol(L*.7, a)[0], 3.5, pol(L*.7, a)[1]), (pol(L, a+off*.25)[0], -2.5, pol(L, a+off*.25)[1])], 1.9, .9)

# ---------- Interior hueco con tres arcos ----------
for x in range(-14, 15):
    for z in range(-14, 15):
        r = hypot(x, z); a = math.degrees(atan2(z, x))
        for y in range(1, 10):
            hueco = r <= 5.2 and y <= 8-(r/5.2)**2*2.5
            for s in SALIDAS:
                dd = adiff(a, s)
                if dd < 90 and r*cos(radians(dd)) > 0:
                    u = r*sin(radians(dd))
                    if r < 14.5 and u <= 2.1 and y <= 6-(1.5 if u > 1.2 else 0): hueco = True
            if hueco: put(x, y, z, AIRE)
        if r <= 5.6: put(x, 0, z, 'polished_deepslate' if r > 4.3 else 'deepslate_tiles' if r > 1.6 else 'chiseled_deepslate')
for a in range(0, 360, 40):                         # nueve luces, una por reino
    x, z = pol(4.1, a+30); put(x, 0, z, 'sea_lantern')
put(0, 9, 0, 'spruce_wood'); 
for y in (8, 7): put(0, y, 0, 'iron_chain[axis=y]')
put(0, 6, 0, 'soul_lantern[hanging=true]')

for i in range(3):
    for y in range(12, 34):
        cx, cz = eje(y); t = radians(SALIDAS[i])+.05*(y-12)
        if y % 6 < 4:
            d = 12
            while d > 0 and get(cx+d*cos(t), y, cz+d*sin(t)) not in MADERA: d -= .25
            put(cx+d*cos(t), y, cz+d*sin(t), 'ochre_froglight' if y % 6 in (1, 2) else 'stripped_oak_wood')

# ---------- Copa ----------
def hoja(): return pick('oak_leaves[persistent=true]',78,'azalea_leaves[persistent=true]',17,'flowering_azalea_leaves[persistent=true]',4)
def libre(b): return b in (None, AIRE)
def masa(cx, cy, cz, rx, ry):
    f = [random.uniform(0, 6.28) for _ in range(3)]
    for x in range(int(cx-rx-2), int(cx+rx+3)):
        for y in range(int(cy-ry-1), int(cy+ry+2)):
            for z in range(int(cz-rx-2), int(cz+rx+3)):
                dx, dy, dz = (x-cx)/rx, (y-cy)/ry, (z-cz)/rx
                if dy < 0: dy *= 1.7                # base más plana
                d = dx*dx+dy*dy+dz*dz
                lim = 1+.16*sin(x*.8+f[0])+.16*sin(z*.75+f[1])+.12*sin(y*1.1+f[2])
                if d < lim and (d > .35 or random.random() < .5) and abs(x) < 47 and abs(z) < 47:
                    if random.random() < (.9 if d > lim-.25 else .97):
                        put(x, y, z, hoja(), si=libre)
puntas = []
for i in range(9):                                  # nueve ramas mayores
    a = i*40+random.uniform(-7, 7); y0 = 27+(i*5) % 17; L = random.uniform(25, 31); y1 = y0+random.uniform(9, 14)
    x0, z0 = eje(y0); mx, mz = pol(L*.55, a+random.uniform(-14, 14)); ex, ez = pol(L, a)
    f = trazo([(x0, y0, z0), (mx, y0+2, mz), (ex, y1, ez)], 2.5, .9)
    puntas.append((ex, y1+1, ez, random.uniform(8, 10.5), random.uniform(4.5, 5.6)))
    p = f(.66); b = a+random.choice((-1, 1))*random.uniform(28, 40)
    q = pol(L*.78, b); yq = p[1]+random.uniform(6, 9)
    trazo([p, ((p[0]+q[0])/2, p[1]+1, (p[2]+q[1])/2), (q[0], yq, q[1])], 1.4, .7, 50)
    puntas.append((q[0], yq+1, q[1], random.uniform(7, 9), random.uniform(4, 5)))
tx, tz = eje(ALTO)
for i in range(5):                                  # corona
    a = i*72+15; q = pol(random.uniform(12, 15), a); yq = random.uniform(57, 62)
    trazo([(tx, ALTO-6, tz), (q[0]*.5, ALTO+2, q[1]*.5), (q[0], yq, q[1])], 2.2, .8, 60)
    puntas.append((q[0], yq+1, q[1], random.uniform(9, 11), random.uniform(5, 6)))
trazo([(tx, ALTO-4, tz), (tx, 58, tz), (tx+1, 66, tz)], 3.0, .8, 60)
puntas.append((tx+1, 67, tz, 11, 7.5))
for p in puntas: masa(*p)
# luces dentro de la copa, faroles y enredaderas colgantes
hojas = [k for k, v in W.items() if 'leaves' in v[0]]; hojas.sort()
for k in random.sample(hojas, 130):
    W[k] = ('shroomlight', None)
bajos = [k for k in hojas if get(k[0], k[1]-1, k[2]) is None or get(k[0], k[1]-1, k[2]) == AIRE]
for k in random.sample(bajos, 330):
    x, y, z = k; t = random.random(); 
    L = random.randint(3, 9) if t < .75 else random.randint(2, 6)
    if any(get(x, y-j, z) not in (None, AIRE) for j in range(1, L+2)): continue
    if t < .75:
        W[k] = ('oak_wood', None)              # las enredaderas necesitan un bloque firme
        for j in range(1, L+1):
            put(x, y-j, z, ('cave_vines_plant' if j < L else 'cave_vines[age=25') + ('[berries=%s]' % ('true' if random.random() < .35 else 'false') if j < L else ',berries=true]'))
    else:
        for j in range(1, L): put(x, y-j, z, 'iron_chain[axis=y]')
        put(x, y-L, z, 'lantern[hanging=true]')
# musgo sobre raíces
for k in [k for k, v in W.items() if v[0] in MADERA and 0 < k[1] < 12]:
    if get(k[0], k[1]+1, k[2]) == AIRE and hypot(k[0], k[2]) > 6 and random.random() < .33: put(k[0], k[1]+1, k[2], 'moss_carpet')

# ---------- Carteles ----------
def rot(a):          # mirar hacia el centro
    x, z = -cos(radians(a)), -sin(radians(a)); return int(round((math.degrees(atan2(-x, z)) % 360)/22.5)) % 16
def cartel(x, y, z, a, lineas, madera='spruce'):
    l = (lineas+['']*4)[:4]
    put(x, y, z, f'{madera}_sign[rotation={rot(a)}]', {'id': 'minecraft:sign', 'is_waxed': 1, 'front_text': {'messages': l, 'color': 'white', 'has_glowing_text': 1}})

# ---------- Tres pozos ----------
def pozo(a, borde, fondo, extra):
    cx, cz = pol(22.2, a)
    for x in range(int(cx)-7, int(cx)+8):
        for z in range(int(cz)-7, int(cz)+8):
            d = hypot(x-cx, z-cz)
            if d <= 4.6:
                for y in range(1, 5):
                    if get(x, y, z) not in MADERA: put(x, y, z, AIRE)
            if d <= 3.5:
                for y in range(-3, 1):
                    if get(x, y, z) not in MADERA: put(x, y, z, 'water')
                put(x, -4, z, fondo())
            elif d <= 4.6:
                for y in range(-4, 1): put(x, y, z, borde(), si=lambda b: b not in MADERA)
                if random.random() < .55: put(x, 1, z, borde(), si=lambda b: b not in MADERA)
    extra(cx, cz)
def urd(cx, cz):
    for d in (-1, 0, 1):                            # los asientos de las tres nornas
        x, z = pol(26.2-abs(d)*.6, 270+d*9)
        put(x, 1, z, 'quartz_stairs[facing=north,half=bottom]'); put(x, 1, z-1, 'quartz_block'); put(x, 2, z-1, 'quartz_block'); put(x, 3, z-1, 'chiseled_quartz_block')
def mimir(cx, cz):
    put(cx, -3, cz, 'sea_lantern')
    x, z = pol(26.3, 30); put(x, 1, z, 'chiseled_deepslate'); put(x, 2, z, 'end_portal_frame[eye=true,facing=west]')
    for s in (-14, 14):
        x, z = pol(25.6, 30+s); put(x, 0, z, 'amethyst_block'); put(x, 1, z, 'amethyst_block'); put(x, 2, z, 'amethyst_cluster[facing=up]')
def hverg(cx, cz):
    for _ in range(26):
        x, z = cx+random.uniform(-3.4, 3.4), cz+random.uniform(-3.4, 3.4)
        put(x, 0, z, pick('packed_ice',2,'blue_ice',1), si=lambda b: b == 'water')
    x, z = pol(17.6, 150)                           # Nidhogg royendo la raíz
    y = max(k for k in range(0, 14) if get(x, k, z) in MADERA)+1
    put(x, y, z, f'dragon_head[rotation={rot(150)}]')
    for s, h in ((-15, 4), (13, 3), (-9, 2), (17, 2)):
        x, z = pol(25.8, 150+s)
        for y in range(1, h+1): put(x, y, z, 'packed_ice' if y < h else 'blue_ice')
pozo(270, lambda: pick('calcite',3,'polished_diorite',2,'quartz_bricks',2), lambda: pick('white_concrete_powder',1,'calcite',2,'sea_lantern',.5), urd)
pozo(30, lambda: pick('deepslate_bricks',3,'polished_deepslate',2,'cobbled_deepslate',2), lambda: pick('deepslate',3,'amethyst_block',2), mimir)
pozo(150, lambda: pick('packed_ice',2,'snow_block',2,'blue_ice',1,'cobblestone',1), lambda: pick('blue_ice',2,'packed_ice',2,'sea_lantern',.4), hverg)
for a, l in ((270, ['Pozo de Urd', 'Las nornas tejen', 'el destino']), (30, ['Pozo de Mímir', 'Odín dejó aquí', 'un ojo']), (150, ['Hvergelmir', 'Nidhogg roe', 'la raíz'])):
    x, z = pol(23.5, a+17.5); put(x, 0, z, 'stone_bricks'); cartel(x, 1, z, a+17.5, l)

# ---------- Nueve reinos ----------
RAD = 33.5
def losa(a, dentro, bloque, y1=10, y0=-2):
    cx, cz = pol(RAD, a); ux, uz = -sin(radians(a)), cos(radians(a)); vx, vz = -cos(radians(a)), -sin(radians(a))
    for x in range(int(cx)-8, int(cx)+9):
        for z in range(int(cz)-8, int(cz)+9):
            u = (x-cx)*ux+(z-cz)*uz; v = (x-cx)*vx+(z-cz)*vz
            for y in range(y0, y1+1):
                if abs(v) <= 1.05 and dentro(u, y): put(x, y, z, bloque(u, v, y))
            if abs(v) <= 2.6 and abs(u) <= 4.6 and hypot(x-cx, z-cz) < 4.7: put(x, 0, z, piedra_camino())
            if abs(v) <= 2.6 and abs(u) <= 4.6 and abs(v) > 1.05 and get(x, 1, z) not in MADERA: put(x, 1, z, AIRE)
def estela(a, cuerpo, luz, runa, detalle=None):
    """runa: filas de 5 caracteres de arriba abajo, desde y=7."""
    cara = {(j-2, 7-i) for i, f in enumerate(runa) for j, c in enumerate(f) if c == '#'}
    def bl(u, v, y): return luz if v > .02 and (round(u), y) in cara else cuerpo()
    losa(a, lambda u, y: abs(u) <= (2.55 if y < 7 else 2.55-(y-6)*.75+.35*sin(a)), bl, 9)
    if detalle: detalle(a)
def arco(a, cuerpo, luz, remate):
    def dentro(u, y): return abs(u) <= 4.5-(max(0, y-7)*1.2) and not (abs(u) < 2.0 and 0 < y <= 6)
    losa(a, dentro, lambda u, v, y: luz if (abs(u) < .7 and y == 8) or (2.4 < abs(u) < 3.6 and y in (2, 5)) else remate() if y >= 7 else cuerpo(), 10)
def corro(a, fn, n=9, r0=3.2, r1=5.2):
    cx, cz = pol(RAD, a)
    for _ in range(n):
        t = random.uniform(0, 360); d = random.uniform(r0, r1); x, z = cx+d*cos(radians(t)), cz+d*sin(radians(t))
        if hypot(x, z) > 30 and get(x, 1, z) not in MADERA and get(x, 0, z) is not None: fn(round(x), round(z))
def suelo(b, arriba=None, p=.5):
    def f(x, z):
        put(x, 0, z, b() if callable(b) else b); put(x, 1, z, arriba if arriba and random.random() < p else AIRE)
    return f
Y_ALGIZ = ['#.#.#', '.###.', '..#..', '..#..', '..#..']
arco(270, lambda: pick('quartz_bricks',3,'smooth_quartz',2,'calcite',1), 'ochre_froglight', lambda: pick('yellow_terracotta',1,'cut_sandstone',2,'smooth_sandstone',1))
arco(190, lambda: pick('deepslate_bricks',4,'cracked_deepslate_bricks',2,'polished_blackstone_bricks',2), 'waxed_copper_bulb[lit=true]', lambda: pick('waxed_cut_copper',2,'waxed_exposed_cut_copper',2))
estela(310, lambda: pick('mossy_stone_bricks',3,'mossy_cobblestone',3,'moss_block',2), 'verdant_froglight', ['..#..', '.#.#.', '#...#', '.#.#.', '..#..', '.#.#.', '#...#'])
estela(230, lambda: pick('diorite',2,'calcite',2,'polished_diorite',2), 'pearlescent_froglight', ['#...#', '##.##', '#.#.#', '#...#', '#...#'])
estela(350, lambda: pick('stone',3,'andesite',2,'cobblestone',2,'stone_bricks',2), 'glowstone', ['#...#', '##.##', '#.#.#', '##.##', '#...#', '#...#'])
estela(30, lambda: pick('tuff',3,'cobblestone',2,'tuff_bricks',2), 'sea_lantern', ['..#..', '..##.', '..#.#', '..##.', '..#..', '..#..'])
estela(150, lambda: pick('packed_ice',4,'blue_ice',2,'snow_block',1), 'sea_lantern', ['..#..', '..#..', '#.#.#', '.###.', '..#..', '..#..', '..#..'])
estela(70, lambda: pick('blackstone',3,'polished_blackstone_bricks',2,'basalt',2,'cracked_polished_blackstone_bricks',1), 'magma_block', ['...#.', '..#..', '.#...', '..#..', '...#.'])
estela(110, lambda: pick('soul_soil',3,'bone_block',2,'deepslate',2), 'crying_obsidian', ['.##..', '.#.#.', '.#.#.', '.#..#', '.#..#'])
corro(310, suelo('moss_block', 'flowering_azalea', .5), 10); corro(230, suelo('moss_block', 'lily_of_the_valley', .8), 12)
corro(350, suelo('grass_block', 'oxeye_daisy', .7), 10); corro(30, suelo(lambda: pick('tuff',1,'cobblestone',1), 'cobblestone', .5), 12)
corro(150, suelo('snow_block', 'snow[layers=2]', .7), 16); corro(70, suelo(lambda: pick('blackstone',3,'magma_block',1), None), 14)
corro(110, suelo('soul_soil', 'wither_rose', 0), 14); corro(190, suelo(lambda: pick('deepslate',2,'cobbled_deepslate',2)), 14)
corro(270, suelo(lambda: pick('calcite',1,'smooth_quartz',1)), 12)
x, z = pol(29.8, 119); put(x, 0, z, 'soul_soil'); put(x, 1, z, 'soul_fire')
for a, n, d in ((270, 'Asgard', 'Reino de los Æsir'), (310, 'Vanaheim', 'Reino de los Vanir'), (230, 'Álfheim', 'Elfos de la luz'), (350, 'Midgard', 'Los humanos'),
                (30, 'Jötunheim', 'Los gigantes'), (190, 'Nidavellir', 'Los enanos'), (150, 'Niflheim', 'Hielo y niebla'), (70, 'Muspelheim', 'Fuego de Surt'), (110, 'Helheim', 'Los muertos')):
    x, z = pol(30.4, a+(6.5 if a in (270, 190) else 0)); put(x, 0, z, 'stone_bricks'); cartel(x, 1, z, a, ['', n, d])

# ---------- Portales de madera y faroles en los caminos ----------
def en(a, r, u, y, b, **k):
    x, z = pol(r, a); put(x-u*sin(radians(a)), y, z+u*cos(radians(a)), b, **k)
for s in SALIDAS:
    for u in (-3.5, 3.5):
        for y in range(-2, 9): en(s, 40, u, y, 'spruce_log[axis=y]')
        en(s, 40, u, 1, 'stone_bricks'); en(s, 39, u, 1, 'mossy_stone_brick_slab[type=bottom]')
    i = -5.0
    while i <= 5:
        en(s, 40, i, 7, 'stripped_spruce_wood'); i += .5
    i = 0.0
    while i <= 7.5:                                 # hastial: dos vigas que se cruzan y siguen hacia arriba
        for m in (-1, 1): en(s, 40, (5.5-i)*m, 7+i, 'dark_oak_wood')
        i += .25
    for u in (-2, 2): en(s, 40, u, 6, 'lantern[hanging=true]')
    for r in (18, 23, 33):
        for u in (-3.6, 3.6):
            en(s, r, u, 0, 'cobblestone'); en(s, r, u, 1, 'cobblestone_wall'); en(s, r, u, 2, 'spruce_fence'); en(s, r, u, 3, 'spruce_fence'); en(s, r, u, 4, 'lantern')
x, z = pol(35.5, 96); put(x, 0, z, 'stone_bricks'); cartel(x, 1, z, 270, ['Yggdrasil', 'El árbol que', 'sostiene los', 'nueve reinos'])

# terraza de llegada: el punto de aparición necesita cielo abierto
for x in range(-5, 6):
    for z in range(39, 48):
        if hypot(x, z-43) <= 4.6:
            put(x, 0, z, piedra_camino())
            for y in range(-5, 0): put(x, y, z, 'dirt')
            if z != 40:
                for y in range(1, 22): put(x, y, z, AIRE)
for k in list(W):
    if abs(k[0]) <= 5 and k[2] >= 41 and k[1] >= 22: del W[k]

# plantas sin suelo válido
PLANTAS = {'short_grass','fern','azalea','white_tulip','blue_orchid','lily_of_the_valley','oxeye_daisy','firefly_bush','flowering_azalea'}
TIERRA = {'grass_block','moss_block','dirt','coarse_dirt','podzol'}
for k in list(W):
    if W[k][0] in PLANTAS and get(k[0], k[1]-1, k[2]) not in TIERRA: W[k] = (AIRE, None)

# ---------- NBT ----------
validos = set(open(BLOCKS).read().split())
malos = {v[0].split('[')[0] for v in W.values()}-validos-{'air', 'water'}
assert not malos, malos
def s_(t): b = t.encode(); return struct.pack('>H', len(b))+b
class B(int): pass
def tag(v):
    if isinstance(v, dict): return 10, b''.join(bytes([tag(x)[0]])+s_(k)+tag(x)[1] for k, x in v.items())+b'\0'
    if isinstance(v, str): return 8, s_(v)
    if isinstance(v, list):
        if not v: return 9, b'\0'+struct.pack('>i', 0)
        return 9, bytes([tag(v[0])[0]])+struct.pack('>i', len(v))+b''.join(tag(x)[1] for x in v)
    if isinstance(v, B): return 1, struct.pack('>b', v)
    return 3, struct.pack('>i', v)
def estado(b):
    n, _, p = b.partition('['); d = {'id': 'minecraft:'+n}
    if p: d['properties'] = dict(q.split('=') for q in p[:-1].split(','))
    return d
def limpia(n):
    n = dict(n); n['is_waxed'] = B(1); f = dict(n['front_text']); f['has_glowing_text'] = B(1); n['front_text'] = f; return n
os.makedirs(OUT, exist_ok=True)
for f in os.listdir(OUT): os.remove(os.path.join(OUT, f))
T = 48; piezas = {}
for (x, y, z), v in W.items(): piezas.setdefault(((x+T)//T, (y+T)//T, (z+T)//T), []).append((x, y, z, v))
cmds = []
for (i, j, k), l in sorted(piezas.items()):
    o = (i*T-T, j*T-T, k*T-T); pal = {}; bl = []
    for x, y, z, (b, n) in sorted(l, key=lambda t: t[:3]):
        e = {'pos': [x-o[0], y-o[1], z-o[2]], 'state': pal.setdefault(b, len(pal))}
        if n: e['nbt'] = limpia(n)
        bl.append(e)
    raiz = {'DataVersion': 5141, 'size': [T, T, T], 'palette': [estado(b) for b in pal], 'blocks': bl, 'entities': []}
    nombre = f'yggdrasil_{i}_{j}_{k}'
    with gzip.GzipFile(os.path.join(OUT, nombre+'.nbt'), 'wb', mtime=0) as g: g.write(b'\x0a\0\0'+tag(raiz)[1])
    cmds.append((nombre, o))
for n, o in cmds: print(f'place template perma_de_pana:{n} ' + ' '.join('~%d' % c if c else '~' for c in o))
ys = [k[1] for k in W]; print(len(W), min(ys), max(ys), min(k[0] for k in W), max(k[0] for k in W), file=sys.stderr)

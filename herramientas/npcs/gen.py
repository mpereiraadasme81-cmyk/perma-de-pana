"""Dibuja las texturas de los NPCs de Nidavellir y genera sus modelos en Java. Uso: python3 herramientas/npcs/gen.py (requiere Pillow)."""
import json,math,os,random
from PIL import Image
S=128
def ramp(*h): return [tuple(int(x[i:i+2],16) for i in(0,2,4)) for x in h]
SKIN=ramp('c98d68','bf835f','d29a76'); BEARD_R=ramp('9c3f16','b34d1c','843311','c25c26'); BEARD_G=ramp('8d8a86','a19e99','77746f','b5b2ac')
LEATH=ramp('6b4226','5e3920','774c2d'); APRON=ramp('4a2d1a','412715','54351f'); IRON=ramp('8b9098','7c8189','9ba1a9','6d727a'); GOLD=ramp('d9a52b','c48f1f','efc04a')
CLOTH_G=ramp('3d5347','354a3f','465e51'); CLOTH_B=ramp('38495f','304055','415470'); BOOT=ramp('2f2119','281b14','37281f'); WOOD=ramp('6f4e2c','614325','7d5a34')
ESKIN=ramp('4b4a66','444360','55546f'); WHITE=ramp('d3d3e0','c2c2d2','e4e4ee','b0b0c4'); BLK=ramp('1f1d29','1a1823','262433'); PURP=ramp('4a2c6b','412560','553579'); SILV=ramp('a9adc4','9a9eb6','babed2'); GLOW=ramp('c77dff','b45cff','e0b0ff'); CLOAK=ramp('2b2140','251c38','32284a'); LAMP=ramp('ffd873','ffc247','fff0b0'); HOT=ramp('ff8a2b','ffb347','f26a12')
RAIZ=os.path.join(os.path.dirname(os.path.abspath(__file__)),'..','..')
ASSETS=RAIZ+'/src/main/resources/assets/perma_de_pana'
TEX=ASSETS+'/textures/entity/nidavellir'
PREV=RAIZ+'/build/npcs'
TODOS={}
class M:
  def __init__(s,name):
    s.n=name;s.t=Image.new('RGBA',(S,S));s.e=Image.new('RGBA',(S,S),(0,0,0,0));s.b=[];s.x=s.y=s.h=0;s.r=random.Random(name)
  def box(s,name,pos,size,col,paint=None,pivot=None,rot=(0,0,0),glow=False,strands=False):
    w,h,d=size;W=2*(w+d);H=h+d
    if s.x+W>S: s.x=0;s.y+=s.h;s.h=0
    assert s.y+H<=S,name
    u,v=s.x,s.y;s.x+=W;s.h=max(s.h,H)
    F={'top':(u+d,v,w,d),'bottom':(u+d+w,v,w,d),'right':(u,v+d,d,h),'front':(u+d,v+d,w,h),'left':(u+d+w,v+d,d,h),'back':(u+2*d+w,v+d,w,h)}
    for f,(a,b,fw,fh) in F.items():
      cs=[s.r.choice(col) for _ in range(fw)]
      for i in range(fw):
        for j in range(fh):
          c=cs[i] if strands and s.r.random()<.75 else s.r.choice(col)
          k=1
          if f in('front','back','left','right'): k=1.05-.18*j/max(1,fh-1) if fh>3 else 1
          if f=='bottom':k=.7
          g=glow
          if paint:
            q=paint(f,i,j,fw,fh)
            if q:
              g=g or q[1]; c=s.r.choice(q[0])
          if g:k=1
          c=tuple(min(255,int(z*k)) for z in c)
          s.t.putpixel((a+i,b+j),c+(255,))
          if g:s.e.putpixel((a+i,b+j),c+(255,))
    s.b.append(dict(name=name,pos=pos,size=size,uv=F,pivot=pivot or [0,0,0],rot=rot))
  def save(s):
    TODOS[s.n]=s
    os.makedirs(TEX,exist_ok=True)
    s.t.save(f'{TEX}/{s.n}.png');s.e.save(f'{TEX}/{s.n}_brillo.png')
    # Para la vista previa (render.html)
    os.makedirs(PREV,exist_ok=True)
    s.t.save(f'{PREV}/{s.n}.png');s.e.save(f'{PREV}/{s.n}_glow.png');json.dump(s.b,open(f'{PREV}/{s.n}.json','w'))
def P(*rules):
  def f(*a):
    for cond,col,*g in rules:
      if cond(*a): return (col,bool(g))
  return f
side=lambda f:f in('front','back','left','right')
def dwarf(name,beard,shirt,smith):
  m=M(name)
  for sx,n in((-5,'pierna_der'),(1,'pierna_izq')):
    m.box(n,[sx,0,-2.5],[4,6,5],LEATH,P((lambda f,i,j,w,h:side(f) and j>=3 or f=='bottom',BOOT),(lambda f,i,j,w,h:side(f) and j==2,IRON if not smith else GOLD)))
    m.box(n+'_bota',[sx-.25,0,-2.5],[5 if 0 else 4,2,7],BOOT)
  belt=(lambda f,i,j,w,h:side(f) and j==7,BOOT)
  buckle=(lambda f,i,j,w,h:f=='front' and j in(6,7,8) and 4<=i<=7 and not(j==7 and i in(5,6)),GOLD)
  m.box('torso',[-6,6,-3.5],[12,10,7],shirt,P(buckle,belt,(lambda f,i,j,w,h:side(f) and j==0,GOLD if smith else LEATH)))
  if smith:
    m.box('delantal',[-4,4,3.6],[8,9,1],APRON,P((lambda f,i,j,w,h:f=='front' and (i in(0,7) or j==8),LEATH),(lambda f,i,j,w,h:f=='front' and j==4 and 1<i<6,GOLD)))
  else:
    m.box('bolsa',[-7,5,1],[3,4,3],LEATH,P((lambda f,i,j,w,h:f=='front' and j==1 and i==1,GOLD)))
  hp=[0,16,0]
  eyes=P((lambda f,i,j,w,h:f=='front' and j==3 and i in(1,8),ramp('f0ece4')),(lambda f,i,j,w,h:f=='front' and j==3 and i in(2,7),ramp('3a5a78' if smith else '4a3018')),
    (lambda f,i,j,w,h:(f in('left','right') and (j<5) and ((i<4) if f=='right' else (i>=5))) or f=='back' or (f=='top' and not smith),beard))
  m.box('cabeza',[-5,16,-4.5],[10,8,9],SKIN,eyes,strands=False)
  for sx in(-6,5): m.box('oreja',[sx,18.5,-1],[1,3,2],SKIN)
  m.box('nariz',[-1.5,18,4.5],[3,3,2],ramp('d0906a','c98660'))
  for sx in(-4.5,1.5): m.box('ceja',[sx,21,4.3],[3,1,1],beard)
  m.box('barba',[-5.5,12,3.7],[11,6,2],beard,P((lambda f,i,j,w,h:f=='front' and j==0 and 4<=i<=6,ramp('5e2a20'))),strands=True)
  m.box('barba_baja',[-4,8,4.2],[8,4,2],beard,strands=True)
  if smith:
    for sx in(-3.5,1.5):
      m.box('trenza',[sx,4,4.7],[2,5,2],beard,P((lambda f,i,j,w,h:side(f) and j==3,GOLD)),strands=True)
  else: m.box('barba_punta',[-2,5,4.4],[4,3,2],beard,P((lambda f,i,j,w,h:side(f) and j==1,GOLD)),strands=True)
  for sx,z in((-5,12),(1,-12)): m.box('bigote',[sx,16.6,5],[4,2,1.0] if 0 else [4,2,1],beard,pivot=[0,17.5,5],rot=(0,0,z),strands=True)
  if smith:
    m.box('pelo',[-5.5,14,-5.2],[11,9,2],beard,strands=True)
    m.box('cinta',[-5.5,22,-5],[11,2,10],LEATH,P((lambda f,i,j,w,h:f=='front' and 4<=i<=6,GOLD)));m.box('pelo_arriba',[-5,23.4,-4.6],[10,1,9],beard,strands=True)
  else:
    m.box('casco',[-5.5,22,-5],[11,4,10],IRON,P((lambda f,i,j,w,h:side(f) and j==3,GOLD),(lambda f,i,j,w,h:f=='front' and i==5,GOLD)))
    m.box('casco_ala',[-6,22,-5.5],[12,1,11],GOLD)
    m.box('casco_cresta',[-1,26,-4],[2,1,8],GOLD)
    m.box('lampara',[-1.5,23.2,5],[3,3,1],LAMP,P((lambda f,i,j,w,h:f=='front' and i in(0,2) and j in(0,2),GOLD)),glow=False)
    m.b[-1]['g']=1
    for i in range(m.b[-1]['uv']['front'][0],m.b[-1]['uv']['front'][0]+3):
      for j in range(m.b[-1]['uv']['front'][1],m.b[-1]['uv']['front'][1]+3): m.e.putpixel((i,j),m.t.getpixel((i,j)))
  # brazos
  sleeve=P((lambda f,i,j,w,h:side(f) and j==5,GOLD if smith else LEATH),(lambda f,i,j,w,h:side(f) and j>5 or f=='bottom',SKIN))
  R=(-38,0,-6);pv=[-8,15,0]
  m.box('brazo_der',[-10,6,-2.5],[4,10,5],shirt,sleeve,pv,R)
  m.box('brazo_izq',[6,6,-2.5],[4,10,5],shirt,sleeve,[8,15,0],(6,0,8))
  for sx,p,r in((-10.5,pv,R),(5.5,[8,15,0],(6,0,8))): m.box('hombrera',[sx,13.5,-3],[5,3,6],IRON if not smith else LEATH,P((lambda f,i,j,w,h:side(f) and j==2,GOLD)),p,r)
  if smith:
    m.box('mango',[-8.5,6.5,-4],[1,1,15],WOOD,None,pv,R)
    m.box('martillo',[-10.5,3.5,10],[5,7,5],IRON,P((lambda f,i,j,w,h:side(f) and j in(0,6),GOLD),(lambda f,i,j,w,h:f in('left','right') and (i,j) in((2,2),(1,3),(2,3),(3,3),(2,4)),HOT,1)),pv,R)
  else:
    m.box('mango',[-8.5,6.5,-4],[1,1,17],WOOD,None,pv,R)
    m.box('pico',[-9,5,12],[2,4,2],IRON,None,pv,R)
    m.box('pico_a',[-8.5,8.5,11.5],[1,5,2],IRON,None,pv,R)
    m.box('pico_b',[-8.5,.5,11.5],[1,5,2],IRON,None,pv,R)
  m.save()
def elf(name,mage):
  m=M(name)
  if mage:
    m.box('tunica',[-4.5,1,-3],[9,14,6],CLOAK,P((lambda f,i,j,w,h:side(f) and j>=12,PURP),(lambda f,i,j,w,h:side(f) and j==11,SILV),(lambda f,i,j,w,h:f=='front' and i==4,PURP)))
    for sx in(-3.5,.5): m.box('pie',[sx,0,-2],[3,1,6],BLK)
  else:
    for sx,n in((-4,'pierna_der'),(1,'pierna_izq')):
      m.box(n,[sx,0,-1.5],[3,15,3],BLK,P((lambda f,i,j,w,h:side(f) and j==7,SILV),(lambda f,i,j,w,h:side(f) and j>7,LEATH if 0 else CLOAK)))
      m.box('bota',[sx-0,0,-1.5],[3,1,5],BLK)
  chest=P((lambda f,i,j,w,h:f=='front' and j in(1,2,3,4) and abs(i-3.5)==4.5-j,SILV),(lambda f,i,j,w,h:side(f) and j==10,PURP),(lambda f,i,j,w,h:f=='front' and j==5 and i in(3,4),GLOW,1),(lambda f,i,j,w,h:f=='front' and j==0 and 2<=i<=5,ESKIN))
  m.box('torso',[-4,15,-2],[8,12,4],CLOAK if mage else BLK,chest)
  for sx,a in((-7.5,14),(3.5,-14)): m.box('hombrera',[sx,25,-2.5],[4,3,5],PURP if mage else BLK,P((lambda f,i,j,w,h:side(f) and j==2,SILV)),[sx+2,26,0],(0,0,a))
  face=P((lambda f,i,j,w,h:f=='front' and j==4 and i in(1,2,5,6) ,GLOW,1),(lambda f,i,j,w,h:f=='front' and j==3 and i in(1,2,5,6),ramp('33324a')),(lambda f,i,j,w,h:f=='front' and j==6 and i in(3,4),ramp('35334c')),
    (lambda f,i,j,w,h:f=='front' and mage and j in(1,2) and i in(3,4),GLOW,1),
    (lambda f,i,j,w,h:f=='front' and not mage and i==6 and j>=5,SILV),
    (lambda f,i,j,w,h:f in('top','back') or f=='front' and j==0,WHITE))
  m.box('cabeza',[-4,27,-3.5],[8,8,7],ESKIN,face)
  m.box('nariz',[-.5,29.5,3.5],[1,2,1],ESKIN)
  for sx,y in((-5,-32),(4,32)): m.box('oreja',[sx,30,-5],[1,2,6],ESKIN,P((lambda f,i,j,w,h:f in('left','right') and j==1 and i in(2,3) ,SILV)),[sx+.5,31,1],(20,-y,0))
  m.box('pelo_arriba',[-4.5,34,-4],[9,2,8],WHITE,strands=True)
  m.box('pelo_atras',[-4.5,20 if not mage else 17,-5],[9,15 if not mage else 18,2],WHITE,P((lambda f,i,j,w,h:side(f) and j==12,PURP)),strands=True)
  for sx in(-5,4): m.box('mechon',[sx,24,1.7],[1,11,2],WHITE,P((lambda f,i,j,w,h:side(f) and j==9,SILV)),strands=True)
  if mage:
    m.box('corona',[-5,33,-4.5],[10,1,9],SILV)
    for sx,h in((-3.5,2),(-.5,4),(2.5,2)): m.box('corona_punta',[sx,34,4],[1,h,1],GLOW if h==4 else SILV,glow=h==4)
  else:
    m.box('capa',[-5,5,-3.8],[10,21,1],PURP,P((lambda f,i,j,w,h:f=='back' and j>=19 and i%3==0,BLK),(lambda f,i,j,w,h:side(f) and j==18,SILV)),[0,26,-3],(5,0,0))
    m.box('capucha',[-5.5,25,-4.5],[11,3,7],PURP)
  arm=P((lambda f,i,j,w,h:side(f) and j in(6,9),SILV),(lambda f,i,j,w,h:side(f) and j>9 or f=='bottom',ESKIN),(lambda f,i,j,w,h:side(f) and j>6,PURP))
  pv=[-5.5,26,0];R=(-50 if mage else -35,0,-6);L=(5,0,6)
  m.box('brazo_der',[-7,14,-1.5],[3,13,3],CLOAK if mage else BLK,arm,pv,R)
  m.box('brazo_izq',[4,14,-1.5],[3,13,3],CLOAK if mage else BLK,arm,[5.5,26,0],L)
  if mage:
    # bastón vertical en la mano
    B=(0,0,0);x,z=-7.5,9.5
    m.box('baston',[x,0,z],[1,33,1],WOOD if 0 else BLK)
    m.box('baston_aro',[x-1,32,z-1],[3,1,3],SILV)
    m.box('cristal',[x-.5,33.5,z-.5],[2,5,2],GLOW,None,[x+.5,36,z+.5],(0,45,0),True)
    for dx in(-2,2): m.box('garra',[x+dx,33,z],[1,4,1],SILV)
  else:
    # daga curva
    m.box('daga_mango',[-6,14.5,1],[1,1,4],LEATH,None,pv,R)
    m.box('daga_guarda',[-6.5,13.5,4.5],[2,3,1],SILV,None,pv,R)
    m.box('daga_hoja',[-6,14,5.5],[1,2,9],SILV,P((lambda f,i,j,w,h:f in('left','right') and j==0,GLOW,1)),pv,R)
    m.box('daga2',[4.5,12,-4],[1,2,7],SILV,None,[5,14,0],(35,0,0))
  m.save()
dwarf('enano_herrero',BEARD_R,CLOTH_G,True);dwarf('enano_minero',BEARD_G,CLOTH_B,False);elf('elfo_guerrero',False);elf('elfo_hechicero',True)

# ---------- Paso a modelo de Minecraft (Y hacia abajo, frente en -Z) ----------
def mul(A,B): return [[sum(A[i][k]*B[k][j] for k in range(3)) for j in range(3)] for i in range(3)]
def tr(A): return [list(c) for c in zip(*A)]
def app(A,v): return [sum(A[i][k]*v[k] for k in range(3)) for i in range(3)]
def rot(e):
  x,y,z=(math.radians(q) for q in e);c,s=math.cos,math.sin
  X=[[1,0,0],[0,c(x),-s(x)],[0,s(x),c(x)]];Y=[[c(y),0,s(y)],[0,1,0],[-s(y),0,c(y)]];Z=[[c(z),-s(z),0],[s(z),c(z),0],[0,0,1]]
  C=[[1,0,0],[0,-1,0],[0,0,-1]]
  return mul(C,mul(mul(X,mul(Y,Z)),C))
def euler(M): return [math.atan2(M[2][1],M[2][2]),math.asin(max(-1,min(1,-M[2][0]))),math.atan2(M[1][0],M[0][0])]
def mc(p): return [p[0],24-p[1],-p[2]]
CABEZA={'cabeza','nariz','ceja','oreja','barba','bigote','pelo','pelo_arriba','cinta','casco','casco_ala','casco_cresta','lampara','mechon','corona','corona_punta'}
def partes(n):
  e=n.startswith('enano');hip=6 if e else 15;lx=3 if e else 2.5
  arm=[8,15,0] if e else [5.5,26,0]
  ang={'enano_herrero':((-38,0,-6),(6,0,8)),'enano_minero':((-38,0,-6),(6,0,8)),'elfo_guerrero':((-35,0,-6),(5,0,6)),'elfo_hechicero':((-50,0,-6),(5,0,6))}[n]
  return {'body':(None,[0,hip,0],(0,0,0)),'head':(None,[0,16 if e else 27,0],(0,0,0)),
    'barba_larga':('head',[0,13,4.5],(0,0,0)),'pelo_largo':('head',[0,34,-4],(0,0,0)),
    'capa':('body',[0,26,-3],(5,0,0)),
    'right_arm':(None,[-arm[0],arm[1],0],ang[0]),'left_arm':(None,arm,ang[1]),
    'right_leg':(None,[-lx,hip,0],(0,0,0)),'left_leg':(None,[lx,hip,0],(0,0,0))}
def parte(n,b,P):
  k=b['name'];x=b['pos'][0]
  if k in('barba_baja','trenza','barba_punta'):return 'barba_larga'
  if k=='pelo_atras':return 'pelo_largo'
  if k in CABEZA:return 'head'
  if k=='capa':return 'capa'
  if k.startswith('pierna') or k in('bota','pie'):return 'right_leg' if x<0 else 'left_leg'
  for a in('right_arm','left_arm'):
    if list(b['pivot'])==P[a][1] and tuple(b['rot'])==P[a][2]:return a
  if k in('baston','baston_aro','cristal','garra'):return 'right_arm'
  return 'body'
def f(v): return f'{round(v,4)+0.0:g}F'
J=['package cl.permadepana.client.nidavellir;','','import net.minecraft.client.model.geom.PartPose;','import net.minecraft.client.model.geom.builders.CubeDeformation;','import net.minecraft.client.model.geom.builders.CubeListBuilder;','import net.minecraft.client.model.geom.builders.LayerDefinition;','import net.minecraft.client.model.geom.builders.MeshDefinition;','import net.minecraft.client.model.geom.builders.PartDefinition;','','/** Generado por herramientas/npcs/gen.py. No editar a mano. */','final class ModelosNidavellir {','\tprivate ModelosNidavellir() {','\t}','',
'\tprivate static PartDefinition parte(PartDefinition padre, String nombre, float x, float y, float z, float xr, float yr, float zr) {','\t\treturn padre.addOrReplaceChild(nombre, CubeListBuilder.create(), PartPose.offsetAndRotation(x, y, z, xr, yr, zr));','\t}','',
'\tprivate static void caja(PartDefinition padre, String nombre, int u, int v, float x0, float y0, float z0, float w, float h, float d, float extra,','\t\tfloat x, float y, float z, float xr, float yr, float zr) {','\t\tpadre.addOrReplaceChild(nombre, CubeListBuilder.create().texOffs(u, v).addBox(x0, y0, z0, w, h, d, new CubeDeformation(extra)),','\t\t\tPartPose.offsetAndRotation(x, y, z, xr, yr, zr));','\t}']
for n,m in TODOS.items():
  P=partes(n);nom=''.join(q.capitalize() for q in n.split('_'));nom=nom[0].lower()+nom[1:]
  J+=['',f'\tstatic LayerDefinition {nom}() {{','\t\tMeshDefinition malla = new MeshDefinition();','\t\tPartDefinition root = malla.getRoot();']
  abs_={}
  for k,(padre,pv,r) in P.items():
    p,R=mc(pv),rot(r);abs_[k]=(p,R);q=p
    if padre: q=[p[i]-abs_[padre][0][i] for i in range(3)]
    J.append(f'\t\tPartDefinition {k} = parte({padre or "root"}, "{k}", '+', '.join(map(f,q+euler(R)))+');')
  for i,b in enumerate(m.b):
    k=parte(n,b,P);p,R=abs_[k];w,h,d=b['size'];pv=b['pivot'];pos=b['pos']
    lp=app(tr(R),[mc(pv)[t]-p[t] for t in range(3)]);le=euler(mul(tr(R),rot(b['rot'])))
    o=[pos[0]-pv[0],-(pos[1]+h-pv[1]),-(pos[2]+d-pv[2])]
    u,v=b['uv']['right'][0],b['uv']['top'][1]
    J.append(f'\t\tcaja({k}, "{b["name"]}_{i}", {u}, {v}, '+', '.join(map(f,o+[w,h,d,(i%7)*.006]+lp+le))+');')
  J+=['\t\treturn LayerDefinition.create(malla, 128, 128);','\t}']
J.append('}')
open(RAIZ+'/src/client/java/cl/permadepana/client/nidavellir/ModelosNidavellir.java','w').write('\n'.join(J)+'\n')

# ---------- Orbe del hechicero e íconos de los huevos ----------
o=Image.new('RGBA',(16,8));rr=random.Random(5)
for x in range(16):
  for y in range(8): o.putpixel((x,y),rr.choice(GLOW)+(255,))
o.save(TEX+'/orbe_oscuro.png')
IT=ASSETS+'/textures/item';os.makedirs(IT,exist_ok=True)
for d_ in('items','models/item'): os.makedirs(f'{ASSETS}/{d_}',exist_ok=True)
HUEVO=[(6,9),(5,10),(4,11),(3,12),(3,12),(2,13),(2,13),(2,13),(2,13),(2,13),(3,12),(3,12),(4,11),(5,10)]
def huevo(n,arriba,piel,abajo,ojo,extra):
  im=Image.new('RGBA',(16,16));r=random.Random(n)
  for j,(a,b) in enumerate(HUEVO):
    for i in range(a,b+1):
      col=arriba if j<4 else piel if j<8 else abajo
      c=r.choice(col)
      if i in(a,b) or j in(0,13): c=tuple(int(q*.6) for q in c)
      im.putpixel((i,j+1),c+(255,))
  for i in(5,10): im.putpixel((i,7),ojo+(255,))
  for (i,j),c in extra.items(): im.putpixel((i,j),c+(255,))
  im.save(f'{IT}/{n}_spawn_egg.png')
  json.dump({'model':{'type':'minecraft:model','model':f'perma_de_pana:item/{n}_spawn_egg'}},open(f'{ASSETS}/items/{n}_spawn_egg.json','w'),indent=2)
  json.dump({'parent':'minecraft:item/generated','textures':{'layer0':f'perma_de_pana:item/{n}_spawn_egg'}},open(f'{ASSETS}/models/item/{n}_spawn_egg.json','w'),indent=2)
huevo('enano_herrero',LEATH,SKIN,BEARD_R,(58,90,120),{(7,4):GOLD[2],(8,4):GOLD[2],(7,8):SKIN[1],(8,8):SKIN[1]})
huevo('enano_minero',IRON,SKIN,BEARD_G,(74,48,24),{(7,3):LAMP[0],(8,3):LAMP[2],(7,8):SKIN[1],(8,8):SKIN[1],**{(i,4):GOLD[0] for i in range(4,12)}})
huevo('elfo_guerrero',WHITE,ESKIN,PURP,GLOW[0],{(10,8):SILV[0]})
huevo('elfo_hechicero',WHITE,ESKIN,CLOAK,GLOW[2],{(7,4):GLOW[1],(8,4):GLOW[1],(7,11):GLOW[0],(8,11):GLOW[0]})

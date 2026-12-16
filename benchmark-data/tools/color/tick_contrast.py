"""How far a tick color stands out from the colors under it (epic 23, 3.5: the supply drop's tick).

Prints CIEDE2000 between each tick and each background, plain and under full deuteranopia (d) and
protanopia (p), Machado 2009. Below about 20 two colors read as alike at 2 px.

  python3 -I tick_contrast.py                    # the defaults below
  python3 -I tick_contrast.py 160,40,10 255,200,0 # a tick, then the bar's colors to test it against
"""
import math, sys
def srgb2lin(c):
    c=c/255.0
    return c/12.92 if c<=0.04045 else ((c+0.055)/1.055)**2.4
def lin2srgb(c):
    c=max(0.0,min(1.0,c))
    v=12.92*c if c<=0.0031308 else 1.055*c**(1/2.4)-0.055
    return v*255
def lab(rgb):
    r,g,b=[srgb2lin(x) for x in rgb]
    X=(0.4124*r+0.3576*g+0.1805*b)/0.95047
    Y=(0.2126*r+0.7152*g+0.0722*b)
    Z=(0.0193*r+0.1192*g+0.9505*b)/1.08883
    f=lambda t: t**(1/3) if t>0.008856 else 7.787*t+16/116
    fx,fy,fz=f(X),f(Y),f(Z)
    return (116*fy-16,500*(fx-fy),200*(fy-fz))
def de2000(c1,c2):
    L1,a1,b1=lab(c1);L2,a2,b2=lab(c2)
    C1=math.hypot(a1,b1);C2=math.hypot(a2,b2);Cb=(C1+C2)/2
    G=0.5*(1-math.sqrt(Cb**7/(Cb**7+25**7)))
    a1p=(1+G)*a1;a2p=(1+G)*a2
    C1p=math.hypot(a1p,b1);C2p=math.hypot(a2p,b2)
    h1p=math.degrees(math.atan2(b1,a1p))%360;h2p=math.degrees(math.atan2(b2,a2p))%360
    dLp=L2-L1;dCp=C2p-C1p
    dh=h2p-h1p
    if C1p*C2p==0: dh=0
    elif dh>180: dh-=360
    elif dh<-180: dh+=360
    dHp=2*math.sqrt(C1p*C2p)*math.sin(math.radians(dh/2))
    Lbp=(L1+L2)/2;Cbp=(C1p+C2p)/2
    if C1p*C2p==0: hbp=h1p+h2p
    elif abs(h1p-h2p)<=180: hbp=(h1p+h2p)/2
    elif h1p+h2p<360: hbp=(h1p+h2p+360)/2
    else: hbp=(h1p+h2p-360)/2
    T=1-0.17*math.cos(math.radians(hbp-30))+0.24*math.cos(math.radians(2*hbp))+0.32*math.cos(math.radians(3*hbp+6))-0.20*math.cos(math.radians(4*hbp-63))
    dth=30*math.exp(-((hbp-275)/25)**2)
    Rc=2*math.sqrt(Cbp**7/(Cbp**7+25**7))
    Sl=1+0.015*(Lbp-50)**2/math.sqrt(20+(Lbp-50)**2);Sc=1+0.045*Cbp;Sh=1+0.015*Cbp*T
    Rt=-math.sin(math.radians(2*dth))*Rc
    return math.sqrt((dLp/Sl)**2+(dCp/Sc)**2+(dHp/Sh)**2+Rt*(dCp/Sc)*(dHp/Sh))
# Machado 2009, severity 1.0
M={'deutan':[[0.367322,0.860646,-0.227968],[0.280085,0.672501,0.047413],[-0.011820,0.042940,0.968881]],
   'protan':[[0.152286,1.052583,-0.204868],[0.114503,0.786281,0.099216],[-0.003882,-0.048116,1.051998]]}
def cvd(rgb,kind):
    l=[srgb2lin(x) for x in rgb];m=M[kind]
    return tuple(lin2srgb(sum(m[i][j]*l[j] for j in range(3))) for i in range(3))
def rgb(text):
    return tuple(int(v) for v in text.split(','))
bg={'page white':(255,255,255),'track':(214,219,226),'track inner':(194,201,210),
    'yellow zone':(232,194,26),'red zone':(220,70,70)}
cand={'supply drop tick':(160,40,10)}
if len(sys.argv)>1:
    cand={sys.argv[1]:rgb(sys.argv[1])}
    if len(sys.argv)>2:
        bg={a:rgb(a) for a in sys.argv[2:]}
print('%-20s'%'tick'+''.join('%22s'%k for k in bg))
for n,c in cand.items():
    row='%-20s'%n
    for k,b in bg.items():
        d=de2000(c,b);dd=de2000(cvd(c,'deutan'),cvd(b,'deutan'));dp=de2000(cvd(c,'protan'),cvd(b,'protan'))
        row+='%22s'%('%4.0f d%3.0f p%3.0f'%(d,dd,dp))
    print(row)

"""Build the Sculta-Pipe source for the three snowfield rigs. Units are local model units, Z up."""
from pathlib import Path
root=Path(__file__).resolve().parents[1]/'art'
palette=dict(abyss='131b37', shade='233357', armor='324f77',steel='577ca4', silver='a2cae3',
             rime='d3f6ff',ice='6fdcf6', jewel='20aacd',light='8affff',star='fffcec',
             bronze='975933',gold='f4b85e',amber='ffe29c',leather='552b32',cloak='5c2751',
             red='aa3649',fur='c2e4ef',hair='668fbc',skin='f9dcca',blush='deaa95',
             hide='4287a1',muscle='5dacbe',deep='316783',bone='f9e9bd',eye='ff9943',
             dress='3763ae',silk='80a6ed',violet='a092e8',shadow='343762')
def start(name):
    global lines,model
    lines=[];model=name
def part(g,m,x,y,z,w,d,h,ry=0,rx=0,rz=0):
    if model=='goddess':
        x,y,z,w,d,h,ry,rx,rz=(round(a,4) for a in (x,y,z,w,d,h,ry,rx,rz))
    v=bytes.fromhex(palette[m])
    color=','.join('%.5f'%(c/255) for c in v)
    lines.append(f'sf{model}_{g}_{len(lines)} = box({w},{d},{h}, at=({x},{y},{z}), rot=({rx},{ry},{rz})) | mat("{m}", color=({color})) | group("{model}/{g}")')
def finish():
    dest=root/(model+'.pipe')
    script='\n'.join(lines)+'\n'
    if not dest.exists() or dest.read_text()!=script: dest.write_text(script)
    print(model,len(lines))
b=part
start('troll')
# Arched back, split pectorals, overlapping deltoids, short heavy legs
b('body','deep',0,1,16,12,7.5,10)
b('body','hide',0,0,14,10,7,8)
b('body','hide',0,0,19.2,15,8,6.5)
b('body','deep',0,2,21,11,6,5)
b('body','leather',0,0,10.8,10.8,7.6,3.8)
b('body','bronze',0,0,12.4,11.4,8.1,1.5)
b('body','gold',0,-4.2,12.3,2.5,.7,2.5,45)
b('body','jewel',0,-4.6,12.3,1.7,.5,1.7,45)
b('body','light',0,-4.95,12.3,.75,.4,.75,45)
b('body','cloak',0,-4.1,9.6,3.5,.6,3.8)
b('body','gold',0,-4.5,8.5,2,.3,.4)
b('head','hide',0,-2.35,24.4,8.2,6.5,6.5)
b('head','deep',0,-5.25,22.9,7,3.6,3.8)
b('head','abyss',0,-7.1,23,5.9,.4,.85)
b('head','muscle',0,-6.5,24.45,2.2,2,1.45)
b('head','fur',0,-1.3,27.2,8.7,5.9,1.7)
b('head','silver',0,-5.7,21.5,3.8,2.7,1.7)
for s in (-1,1):
    arm='armR' if s<0 else 'armL'
    leg='legR' if s<0 else 'legL'
    b('body','muscle',s*3.68,-3.55,18.9,7,3.1,4.05,-s*6)
    for i in range(2): b('body','muscle',s*1.7,-3.2,14.3+i*1.86,3.1,1.8,1.63)
    b('body','silver',s*5,.8,22.45,4,7,2.6,s*16)
    for i in range(3):
        b('body','ice',s*(3.1+i*2.35),3,23.45-i*.65,1.55,1.7,4.8-i*.35,s*(20+i*11),-20)
        b('body','rime',s*(3.85+i*2.5),3.85,25.4-i*.87,.88,1,1.55,s*(20+i*11),-20)
    shin=leg.replace('leg','shin')
    x=s*3.95
    b(leg,'deep',s*3.6,0,7.82,4.79,5.75,5.15,-s*7)
    b(leg,'hide',s*3.69,-1.3,7.48,4.23,4,4.3,-s*6)
    b(shin,'deep',x,0,4.02,4.53,5.12,4.55)
    b(shin,'hide',x,-1.1,1.57,5.45,7.45,3.09)
    b(shin,'leather',x,0,4.16,5.1,5.87,2.35)
    for z in (3.18,5.1): b(shin,'bronze',x,0,z,5.38,6.24,.5)
    b(shin,'armor',x,-2.83,5.72,3.34,2,3.34,45)
    b(shin,'steel',x,-3.73,5.72,2.56,.46,2.56,45)
    b(shin,'abyss',x,-4.01,5.7,1.67,.29,1.67,45)
    b(shin,'eye',x,-4.18,5.7,.91,.23,.91,45)
    for i in (-1,0,1):
        b(shin,'muscle',x+1.69*i,-3.9,1.18,1.58,2.58,2.31)
        b(shin,'bone',x+1.69*i,-5.46,.68,1.11,1.5,1.23,0,14)
    # Engraved gauntlets, talons and hanging tusk trophies
    for i in range(3):
        b(arm,'gold',s*(7.53+2.15*i),-4,13.39,.38,.44,.46,45)
        b(arm,'bone',s*9.6+(i-1)*1.67,-4.5,6.13,.99,.61,1.42,0,9)
        b(arm,'silver',s*(7.2+1.46*i),-3.3,21.06,.86,1.14,2.52,s*38)
        b(arm,'ice',s*(11.52+.74*i),.66,20.66-i*1.84,1.9,2.9,3.9-i*.56,s*(31+i*15))
        b(arm,'light',s*(12.53+.86*i),.66,22.17-i*2.32,.84,1.42,1.27,s*(31+i*15))
        b('body','leather',s*(2.15+i*1.62),-3.89,10.47,.91,.69,2.7-i*.36,-s*11)
        b('body','bone',s*(2.36+i*1.62),-3.96,9.12+i*.41,.61,.54,1.51,-s*11)
        b('body','bronze',s*(1.88+1.48*i),-5.21,17.49+.64*i,1.25,.62,.71,-s*22)
    b(arm,'light',s*9.7,-4.45,11.4,1.16,.37,1.16,45)
    if s==1:b('body','gold',0,-5.23,17.07,1.41,.64,1.41,45)
    b('head','abyss',s*.61,-7.47,24.19,.54,.21,.42)
    b('head','star',s*1.77,-6.29,25.22,.36,.21,.27)
    b('head','ice',s*3.32,-5.91,24.47,1.3,.45,.41,s*22)
    b('head','gold',s*5.94,-1.61,28.05,1.85,2.6,.51,s*28)
    b('head','hide',s*4.72,-2.48,24.02,2.49,1.75,1.54,-s*22)
    b('head','gold',s*5.16,-3.33,23.18,.56,.59,1.25)
    b('head','jewel',s*5.16,-3.34,22.36,.79,.64,.79,45)
    for i in range(3):
        b('head','rime',s*(.72+i*1.25),-4.27,27.79,.97,1.45,1.28+i*.26,s*24,-21)
    b('head','fur',s*2.61,-5.6,21.69,1.11,1.1,2.85,-s*18)
    b('head','silver',s*1.13,-6.32,19.18,1.13,1.42,1.84,s*7)
    b('head','bone',s*2.85,-7.11,24.82,.54,.79,1.21,s*15)
    b(arm,'hide',s*8.7,0,16,5.5,6.5,9,-s*9)
    b(arm,'muscle',s*8.25,-.4,19.2,6.4,7.9,6.15,s*17)
    b(arm,'muscle',s*9.1,-1.65,15.65,5.55,4.9,4.5,-s*8)
    b(arm,'deep',s*9.7,-.4,11.2,5.65,6.25,6.7)
    b(arm,'armor',s*9.7,-.4,11.4,6.35,6.9,4.5)
    for z in (9.35,13.44): b(arm,'bronze',s*9.7,-.4,z,6.6,7.15,.75)
    b(arm,'ice',s*9.7,-4,11.4,2,.6,2,45)
    b(arm,'hide',s*9.6,-1.2,7.5,5.3,5.8,4.2)
    for i in (-1,0,1): b(arm,'muscle',s*9.6+i*1.67,-3.2,6.5,1.52,2.55,2.6)
    b(arm,'hide',s*7.1,-3.7,7.7,1.8,2.1,2.2)
    b('head','abyss',s*2.25,-5.7,25.15,2.6,.6,1.4,-s*12)
    b('head','eye',s*2,-6.09,25.1,1.45,.32,.74,-s*12)
    b('head','deep',s*2.13,-5.85,26,3.9,1,1,-s*14)
    b('head','bone',s*2.58,-7.1,23.3,.86,1.15,2.7,s*9)
    b('head','bone',s*.8,-7.4,23.2,.65,.5,.68)
    b('head','silver',s*3.5,-3,22.8,1.45,4.3,4.7,s*10)
    b('head','fur',s*1.32,-6.45,20.94,1.55,2,2.54,-s*12)
    b('head','gold',s*1.22,-6.42,20.1,1.6,2.04,.5)
    b('head','bronze',s*4.25,-1.6,26,2.3,3.3,3,s*20)
    b('head','bone',s*5.53,-1.6,27.3,1.9,2.5,3.4,s*34)
    b('head','rime',s*6.25,-1.65,29,1.18,1.65,2,-s*8)
finish()

def human(female):
    # Layered helm or locks, brows, crown set with faceted crystals
    H='head'
    b(H,'skin' if female else 'shade',0,-.1,26.25,7.7,7.2,7.6)
    b(H,'rime' if female else 'armor',0,.25,29.25,8.4,8,2)
    b(H,'hair' if female else 'abyss',0,3.2,26,8.15,1.7,7.3)
    b(H,'silver' if female else 'gold',0,-.12,29.46,8.85,8.3,.82)
    b(H,'gold',0,-4.44,30.1,2.15,.65,2.15,45)
    b(H,'light',0,-4.9,30.1,1.22,.38,1.22,45)
    b(H,'ice',0,-4.04,31.5,.8,.65,2.5)
    b(H,'rime',0,-4.04,32.72,.72,.69,.72,45)
    if female:
        b(H,'blush',0,-3.8,23.85,1.28,.25,.35)
        b('cape','hair',0,4,17.65,7.6,2,13,-3,-6)
        b('cape','silver',-.9,5.1,18.2,3,1.25,12,5,-6)
    else:
        b(H,'abyss',0,-3.7,26.18,7.8,.65,2.9)
        b(H,'steel',0,-4.22,24.2,5,.8,3.3)
        b(H,'gold',0,-4.77,26.8,.62,.58,4.9)
        for x in (-1.32,0,1.32): b(H,'abyss',x,-4.76,23.91,.55,.3,1.9)
    for s in (-1,1):
        b(H,'shadow' if female else 'ice',s*1.84,-4.07,26.1,1.95,.31,1.14,-s*6)
        b(H,'jewel' if female else 'light',s*1.55,-4.3,26.07,.9,.29,.93)
        b(H,'star',s*1.35,-4.5,26.32,.37,.14,.38)
        b(H,'hair' if female else 'steel',s*2.12,-4.13,27.14,2.95,.52,.46,-s*12)
        b(H,'rime' if female else 'armor',s*3.7,-.3,25.35,1.4,7.7,6.6)
        b(H,'gold',s*4.24,-1.45,29.9,.86,1.6,4.2,s*17)
        b(H,'ice',s*4.92,-1.5,32.03,.72,1,1.54,s*22)
        b(H,'gold',s*2.56,-4,30.36,.64,.68,2.1,s*16)
        b(H,'silver' if female else 'gold',s*3.6,-4.1,25.13,.57,.56,3.46,-s*12)
        if female:
            b(H,'silver',s*2.4,-3.8,28.34,2.87,1.06,1.48,s*15)
            b(H,'silver',s*3.65,-3.35,21.66,1.34,1.73,5.9,-s*7)
            b(H,'ice',s*4.5,-3.64,23.3,.74,.72,1.95)
            b(H,'gold',s*3.48,-3.47,20.32,1.57,1.88,.68)
        else:
            b(H,'gold',s*3.62,-4.19,27.82,.7,.66,2)
            b(H,'steel',s*2,-3.95,28.27,3.74,.63,1.2,-s*8)
        A='armR' if s<0 else 'armL'
        L='legR' if s<0 else 'legL'
        b(A,'dress' if female else 'abyss',s*5.78,0,16.32,3.1,3.8,10.67)
        b(A,'skin' if female else 'leather',s*5.78,0,10.88,2.95,3.51,2.78)
        b(A,'silk' if female else 'steel',s*5.78,0,13.54,3.66,4.17,3.85)
        b(A,'gold',s*5.78,0,11.74,3.79,4.45,.72)
        b(A,'rime' if female else 'gold',s*5.78,0,15.13,3.79,4.45,.45)
        b(A,'ice',s*5.78,-2.14,13.47,1.34,.57,1.34,45)
        b(A,'silver' if female else 'armor',s*5.86,0,20.73,4.52,5.86,3.68,s*9)
        b(A,'star' if female else 'gold',s*6.09,0,19.29,4.71,6,.61,s*9)
        b(A,'rime' if female else 'silver',s*6.34,0,22.08,4,5.39,1.51,s*14)
        b(A,'ice',s*7.4,.12,22.65,1.1,2.4,3.44,s*41)
        K=L.replace('leg','shin')
        x=s*2.55
        b(L,'shadow' if female else 'abyss',s*2.39,0,8.82,3.19,3.52,5.56,-s*4)
        b(L,'violet' if female else 'steel',x,0,7.48,3.39,3.67,1.45)
        b(L,'gold',x,0,8.06,3.54,3.78,.32)
        b(K,'dress' if female else 'armor',x,0,3.96,3.13,3.72,5.02)
        b(K,'shadow' if female else 'abyss',x,-.46,.98,3.51,4.91,1.9)
        b(K,'silver' if female else 'steel',x,-1.47,1.39,3.58,3.32,1.24,0,6)
        b(K,'gold',x,-.46,.51,3.6,5,.32)
        for i in range(3):
            b(K,'silk' if female else 'steel',x,-1.86,2.39+i*.97,2.94,.62,.81,0,12)
            b(K,'ice' if female else 'gold',x,-2.17,2.37+i*.97,.44,.21,.82)
        b(K,'gold',x,-1.99,5.89,2.33,.83,2.33,45)
        b(K,'rime' if female else 'shade',x,-2.45,5.89,1.83,.35,1.83,45)
        b(K,'jewel',x,-2.68,5.89,1,.36,1,45)
        b(K,'light',x,-2.89,5.89,.48,.22,.48,45)
        for i in range(3):
            b(A,'rime' if female else 'armor',s*(7.02+.44*i),-2.65,19.84+i*.73,2.44,.67,.59,s*24)
            b(A,'gold',s*(7.93+.44*i),-2.69,20.26+i*.73,.89,.71,.59,s*24)
            b(A,'silk' if female else 'armor',s*5.78,0,16.03+i*.77,3.21+i*.27,4.05+i*.22,.53)
            b(A,'blush' if female else 'steel',s*5.78+(i-1)*.86,-1.76,10.46,.73,.49,1.36)
            b('body','violet' if female else 'gold',s*(1.07+i*.92),-2.47,14.11+i*.65,.38,.36,.39,45)
        b(A,'light',s*5.78,-2.51,13.47,.72,.27,.72,45)
        b(A,'gold',s*5.9,-3.04,20.88,1.47,.39,1.47,45)
        b(A,'violet' if female else 'red',s*5.9,-3.31,20.88,.97,.29,.97,45)
        b(H,'gold',s*4.55,-2.09,25.85,1.18,2.84,2.84,0,45)
        b(H,'jewel',s*4.99,-2.09,25.85,.58,1.85,1.85,0,45)
        b(H,'light',s*5.36,-2.09,25.85,.29,.99,.99,0,45)
        b(H,'gold',s*1.28,-4.15,31.09,.51,.8,2.44,s*23)
        b(H,'light',s*1.82,-4.18,32.29,.59,.66,.59,45)
        if female:
            b(H,'shadow',s*2.03,-4.35,26.72,2.32,.23,.28,-s*5)
            b(H,'shadow',s*2.93,-4.38,26.92,.76,.28,.24,-s*24)
            b(H,'ice',s*1.56,-4.46,25.76,.79,.18,.24)
            b(H,'blush',s*2.56,-3.8,25.04,.91,.26,.26)
            b(H,'rime',s*.73,-4.09,28.17,1.4,1.28,2.12,s*26)
            b(H,'rime',s*2.94,-4.31,28.2,1.06,.74,2.17,s*37)
            b(H,'gold',s*4.74,-3.78,23.92,.3,.29,1.93)
            b(H,'violet',s*4.74,-3.78,22.78,.68,.47,.68,45)
            for i in range(3):
                b('cape','rime' if i==0 else 'silver',s*(3.74+.67*i),3.49+i,16.56+i,1.44,1.45,16.39-2*i,-s*(6+4*i),-11)
                b('cape','light',s*(4.42+.87*i),5.12+i,9.21+i*2,.61,.82,1.79,-s*18)
        else:
            for i in range(3):
                b(H,'gold',s*3.46,-4.34,23.61+i*.72,1.23,.46,.32,-s*27)
                b(H,'amber',s*(5.26+.33*i),-1.02,27.39+i*.97,.64,1.34,2.89,s*(58-i*9))
                b('body','fur',s*(2.11+i*1.28),-2.89,21.49+.52*i,1.59,1.39,1.79,s*26)
                b('body','gold',s*(1.25+i),-3.14,16.78+.51*i,.86,.28,.37,-s*22)
            b(H,'gold',s*1.22,-4.71,24.92,2.26,.41,.37,-s*18)
            b(H,'gold',s*1.22,-4.71,22.89,2.26,.41,.37,s*18)
            b(H,'red',s*2.46,2.68,30.69,1.33,4.73,1.48,s*18,-23)
    b('body','dress' if female else 'shade',0,0,16.46,8,4.37,11.6)
    b('body','silk' if female else 'armor',0,0,19.14,8.39,4.76,5.29)
    b('body','bronze',0,0,12.7,8.57,4.98,1.7)
    for z in (12,13.4): b('body','gold',0,0,z,8.72,5.1,.37)
    b('body','gold',0,-2.65,12.72,1.62,.59,1.62,45)
    b('body','light',0,-3,12.72,.96,.4,.96,45)
    for s in (-1,1):
        b('body','rime' if female else 'steel',s*2.41,-2.38,19.09,4.18,.71,2.3,-s*24)
        b('body','gold',s*2.31,-2.61,18.01,4.49,.5,.49,-s*27)
        b('body','ice' if female else 'fur',s*3,-.14,21.65,4.94,5.57,1.88,-s*14)
    b('body','gold',0,-2.87,20.06,2.54,.7,2.54,45)
    b('body','jewel',0,-3.36,20.06,1.95,.6,1.95,45)
    b('body','light',0,-3.7,20.06,1,.41,1,45)
    b('body','rime' if female else 'gold',0,-2.37,15.74,.56,.52,3.84)
start('emperor')
human(False)
for s in (-1,1):
    b('cape','cloak',s*3.15,4.9,12.8,4.58,1.36,18.34,-s*8,-10)
    b('cape','amber',s*1.41,5.62,12.8,.46,1,18.31,-s*8,-10)
    for i in range(4):
        b('body','gold',s*3.74,-2.81,8.21+i*.91,2.42,.32,.32,-s*11)
    b('cape','red',s*4.66,4.72,12.3,2,1.71,19.57,-s*6,-10)
    b('cape','gold',s*5.32,4.57,12.3,.43,1.82,19.69,-s*6,-10)
    b('body','armor',s*3.6,0,9.59,2.76,5.21,4.87,-s*13)
    b('body','gold',s*4.11,-.13,7.44,2.93,5.39,.5,-s*13)
b('body','red',0,-2.5,10.34,2.7,.67,2.78)
b('body','gold',0,-2.92,10.24,1.39,.31,1.39,45)
# In-hand weapons have independent bones in game
x=-5.78
b('sword','leather',x,-.78,10.8,.93,8,.93)
b('sword','gold',x,3.12,10.8,1.35,1.4,1.35)
b('sword','gold',x,-3.23,10.8,1.44,.88,6.66)
b('sword','jewel',x,-11.74,10.8,1.15,16.24,2.74)
b('sword','ice',x,-12.61,10.8,1.34,15.92,1.89)
b('sword','light',x,-13.54,10.8,1.43,16.29,.73)
for s in (-1,1):
    for i in range(4):
        b('sword','gold',x,-5.64-1.38*i,10.8+s*.73,1.48,.29,1.24,0,43*s)
    b('sword','light',x+s*.87,-3.28,10.8,.36,1.18,1.18,0,45)
    b('sword','gold',x,-4,10.8+s*2.86,1.42,2.81,1.3,0,-s*21)
    b('sword','rime',x,-11.93,10.8+s*1.32,1.25,15,.32)
b('bow','bronze',x,0,10.8,1.29,1.45,7)
for s in (-1,1):
    b('bow','ice',x,.94,10.8+s*5.19,1.91,2,6.42,0,-s*23)
    b('bow','gold',x,2.14,10.8+s*7.6,2.24,2.23,1.12,0,-s*23)
    b('bow','jewel',x,3.85,10.8+s*9.26,1.59,1.9,5,0,-s*47)
    b('bow','rime',x,5.67,10.8+s*11.22,1.21,1.41,2.4,0,-s*22)
    b('bow','star',x,8.42,10.8+s*5.56,.17,.24,12.19,0,s*24)
finish()
start('goddess')
import math

# An independent, fully jointed dancer. The base scalp is at 31.3, the crown and
# wings are ornaments. Only one combat weapon is ever held at a time.
H='head'
def crystal(group,x,y,z,size,outer='gold',inner='jewel',core='light'):
    for i,(mat,f) in enumerate(((outer,1),(inner,.72),(core,.37))):
        b(group,mat,x,y-i*.21,z,size*f,.32,size*f,45)
def feather(group,m,x,y,z,angle,w,d,h,at=0):
    # Consecutive segments follow a single quill even under left/right mirroring.
    a=math.radians(angle)
    b(group,m,x+at*math.sin(a),y,z+at*math.cos(a),w,d,h,angle)
def fan(group,x,y,z,angle,length,width,colors):
    # Four stepped facets produce a point, while leaving negative space between quills.
    for i,(widthRatio,lengthRatio,offset) in enumerate(((1,.64,.31),(.74,.31,.73),(.4,.15,.90),(.18,.089,.99))):
        feather(group,colors[i],x,y-i*.14,z,angle,widthRatio*width,.5-i*.04,length*lengthRatio,length*offset)
    feather(group,'star',x,y-.44,z,angle,.16,.19,length*.86,length*.44)

# Hairline falls diagonally over the face. Ice-white edge highlights remain visible in the dark.
b(H,'skin',0,-.16,27.77,6.43,5.91,5.81)
b(H,'rime',0,.04,30.36,6.98,6.45,1.66)
b(H,'silver',0,.19,31.02,5.32,5.68,.69)
b(H,'hair',0,2.43,27.89,6.78,1.74,5.31)
b(H,'blush',0,-3.14,25.95,1.14,.16,.21)
b(H,'rime',-.31,-3.16,29.45,1.84,.61,1.32,24)
b(H,'silver',-.92,-3.43,29.46,.48,.41,2.05,36)
b(H,'gold',0,-3.37,30.82,6.67,.47,.43)
crystal(H,0,-3.74,30.54,1.52)
fan(H,0,-3.64,31.05,0,2.88,.88,['gold','amber','ice','star'])
b('body','skin',0,0,24.5,2.03,2.12,1.62)
b('body','shadow',0,0,23.96,2.52,2.42,.83)
b('body','gold',0,0,24.24,2.59,2.52,.17)
# Fitted velvet coat, high collar, staggered icy lapels and an articulated hem.
for m,hz,xw,yd,zh in [
    ('silk',22.71,5.94,3.1,2.13),('dress',21.35,5.52,3.26,2.39),
    ('dress',19.86,4.80,2.99,1.76),('shadow',18.42,4.17,2.77,1.78),
    ('dress',17.15,4.52,3.01,1.08),('dress',16.08,5.26,3.24,1.25),
    ('shadow',15.08,5.92,3.54,1.14)]:
    b('body',m,0,0,hz,xw,yd,zh)
b('body','gold',0,0,17.81,4.63,3.08,.29)
b('body','gold',0,0,18.96,4.36,2.94,.23)
b('body','rime',0,-1.68,20.57,.41,.22,2.51)
crystal('body',0,-1.98,22.44,1.69)
crystal('body',0,-1.63,18.39,1.32,'gold','violet','star')
b('body','gold',0,-1.97,16.21,.13,.18,2.48)
crystal('body',0,-2.03,14.84,.83,'amber','ice','light')
for s in (-1,1):
    k='R' if s<0 else 'L'
    # Fine lash, azure iris, point lights and faceted earrings.
    b(H,'star',1.53*s,-3.16,27.68,1.82,.21,.96)
    b(H,'shadow',1.47*s,-3.28,27.73,1.2,.19,1.16)
    b(H,'jewel',1.42*s,-3.39,27.61,.93,.19,.84)
    b(H,'ice',1.42*s,-3.52,27.36,.85,.14,.32)
    b(H,'star',1.23*s,-3.55,27.95,.34,.15,.34)
    b(H,'shadow',1.64*s,-3.49,28.24,1.97,.24,.28,-s*5)
    b(H,'shadow',2.52*s,-3.44,28.48,.56,.16,.24,-s*23)
    b(H,'hair',1.55*s,-3.18,28.89,1.67,.18,.18,s*3)
    b(H,'blush',2.12*s,-3.167,26.78,.84,.14,.17)
    b(H,'rime',s*3.28,-.08,27.9,.96,5.93,5.43,s*2)
    b(H,'silver',s*3.24,-2.98,26.48,.98,1.12,5.47,-s*3)
    b(H,'rime',s*3.14,-3.53,27.62,.67,.54,3.96,-s*9)
    b(H,'rime',s*2.1,-3.29,29.94,2.42,.68,1.14,s*16)
    b(H,'ice',s*2.8,-3.57,29.44,.51,.33,1.41,-s*21)
    b(H,'gold',s*3.35,-2.99,24.13,.94,1.27,.41)
    b(H,'hair',s*3.44,-2.93,23.54,.7,.79,1.16,-s*6)
    crystal(H,s*3.72,-2.17,28.13,1.21)
    b(H,'gold',s*4.09,-2.47,26.61,.17,.21,2.15)
    crystal(H,s*4.12,-2.56,25.45,.81,'gold','ice','star')
    for i in range(3):
        fan(H,s*(1.24+1.26*i),-3.45+i*.78,30.77-.95*i,s*(21+18*i),2.44+i*.16,.57+.19*i,['gold','ice','rime','star'])
    b(H,'gold',s*2.59,3.49,28.24,.38,1.22,3.78,s*16)
    crystal(H,s*1.29,3.57,29.77,1.27,'gold','violet','star')
    # Pairs of long locks swing behind the shoulders, separately from the arms.
    tail='tail'+k
    for i in range(3):
        x=s*(1.18+i*1.25)
        b(tail,('silver','rime','silver')[i],x,3.26+i*.31,21.37+i*.72,1.43,1.23,11.52-i*1.47,-s*(3+i*4),12+i*2)
        b(tail,'ice',x+s*(.47+.3*i),4.47+i*.44,15.45+1.49*i,.82,.83,2.46,-s*(9+i*8),19)
    for m,z,x,w,d,h,rot in [('rime',22.9,1.91,3.18,.54,1.18,-22),('gold',22.31,1.91,3.3,.29,.19,-22),
                             ('ice',21.15,1.57,.28,.19,2.79,29),('silk',20.1,1.37,.44,.2,2,16)]:
        b('body',m,s*x,-1.79,z,w,d,h,s*rot)
    for i in range(3):
        b('body','amber',s*(.77+i*.58),-1.75,19.35+i*.55,.28,.17,.28,45)
    # Clear shoulders and tapered sleeves, wristlets and separate elbow bones.
    a='arm'+k; fore='fore'+k; hand='hand'+k
    x=s*3.97
    b(a,'dress',x,0,20.92,1.92,2.23,4.95)
    b(a,'rime',x,0,22.97,2.39,2.83,1.68,s*8)
    b(a,'gold',x,0,22.28,2.51,2.91,.24,s*8)
    crystal(a,x,-1.48,22.96,1.13,'gold','silk','star')
    for i in range(2):
        b(a,'silk',x,0,21.48-.72*i,2.11,2.4,.45)
        fan(a,s*(4.33+.69*i),.5,22.93,s*(29+24*i),2.24-.62*i,.71,['ice','rime','silver','star'])
    b(fore,'silk',x,0,16.64,1.81,2.11,4.57)
    b(fore,'silver',x,0,17.8,2.13,2.24,1.42)
    b(fore,'gold',x,0,18.34,2.21,2.35,.21)
    b(fore,'shadow',x,0,14.99,1.94,2.21,1.3)
    b(fore,'gold',x,0,14.47,2.07,2.33,.33)
    crystal(fore,x,-1.14,15.64,1.14,'gold','jewel','star')
    b(hand,'skin',x,-.06,13.6,1.56,1.61,1.83)
    b(hand,'blush',x-s*.78,-.26,13.67,.4,.81,.96,-s*12)
    b(hand,'rime',x,-.02,14.23,1.66,1.8,.53)
    # Lengthened split legs and tapered skates allow ballet-like foot positions.
    upper='leg'+k; lower='shin'+k; foot='foot'+k
    x=s*1.77
    b(upper,'shadow',s*1.69,0,11.64,2.21,2.46,7.34,-s*1.4)
    b(upper,'violet',x,0,13.42,2.32,2.56,1)
    b(upper,'gold',x,0,12.94,2.42,2.69,.22)
    b(lower,'dress',x,0,5.06,1.92,2.18,6.69)
    b(lower,'silk',x,0,6.09,2.19,2.34,2.99)
    b(lower,'gold',x,0,7.48,2.28,2.47,.27)
    b(lower,'rime',x,-1.15,5.21,.46,.34,4.93)
    crystal(lower,x,-1.24,7.86,1.64)
    b(lower,'gold',x,0,2.27,2.17,2.34,.37)
    b(foot,'silver',x,-.25,1.21,2.17,2.96,1.58)
    b(foot,'rime',x,-1.57,.89,2.19,1.83,.99,0,8)
    b(foot,'gold',x,-.65,.4,2.31,3.84,.3)
    b(foot,'light',x,-.75,.14,.59,3.61,.21)
    # The hem flares out from the waist, leaving a clean opening at the feet.
    skirt='skirt'+k
    for i in range(3):
        x=s*(3.96+.55*i)
        length=7.61+2.67*i
        z=16.35-length*.46
        b(skirt,('dress','silk','dress')[i],x,-.76+1.52*i,z,2.75,1.71,length,-s*(17+i*2),5+4*i)
        b(skirt,('ice','rime','gold')[i],x+s*(1.11+.52*i),-.4+i*2.1,z-length*.46,2.78,1.86,.32,-s*(17+i*2),5+4*i)
    b(skirt,'silk',s*2.61,-1.26,15.77,2.77,1.16,2.76,-s*29)
    b(skirt,'gold',s*2.43,-1.92,15.22,2.89,.42,.38,-s*29)
    for i in range(4):
        b(skirt,'star',s*(2.81+.51*i),-2.11+.13*i,14.07-i*1.51,.51,.34,.51,45)
    b(skirt,'gold',s*3.74,-1.69,11.97,.21,.28,6.25,-s*17,5)
    b(skirt,'ice',s*5.62,-1.61,12.12,.31,.32,7.22,-s*17,5)
    b(skirt,'star',s*5.48,-.72,8.13,.63,.64,.63,45)
    # Two articulated streamers follow each turn.
    scarf='scarf'+k; tip='tip'+k
    b(scarf,'ice',s*4.26,2.67,14.56,1.45,.48,8.19,-s*39,14)
    b(scarf,'rime',s*4.72,2.46,14.89,.41,.26,8.09,-s*39,14)
    b(tip,'silk',s*7.22,4.11,8.02,1.39,.47,7.39,-s*8,12)
    b(tip,'rime',s*7.8,3.9,8.07,.38,.27,7.37,-s*8,12)
    crystal(tip,s*7.81,4.96,4.15,1.41,'gold','jewel','star')
    # A single tapered membrane each side. Leading edge, three veins and crystal rivets.
    # Its luminous border stays visible at twilight. In-game the membrane is translucent.
    w='wing'+k
    for i in range(14):
        f=i/13
        x=s*(3.36+i*.91)
        top=20.41+9.77*f+1.93*math.sin(math.pi*f)
        bottom=17.41+12.44*f*f*f-2.45*math.sin(math.pi*f)
        b(w,'ice' if i%3 else 'silk',x,6.5+.17*i,(top+bottom)/2,.945,.46,top-bottom+.19)
        b(w,'rime',x,6.29+.17*i,top,.98,.42,.55)
        b(w,'silver',x,6.29+.17*i,bottom,.98,.41,.47)
    for i in range(3):
        feather(w,'light',s*3.48,5.91,18.72,s*(46+19*i),.19,.28,14.84-i*3.13,7.39-1.55*i)
    for x,z in [(7.65,22.97),(11.07,26.07),(14.91,29.84)]:
        crystal(w,s*x,5.81,z,.83,'amber','jewel','star')
    # The eclipse swaps the palette of these same membranes. No extra wings.
    b('veil','shadow',s*1.73,-3.65,28.43,3.05,.35,.56,-s*11)
    b('veil','cloak',s*1.53,-3.65,27.8,2.16,.32,1.37,-s*4)
    b('veil','red',s*1.49,-3.9,27.78,1.56,.21,.53,-s*7)
    b('veil','star',s*1.28,-4.06,27.79,.32,.23,.49)
    for i in range(2):
        fan('veil',s*(3.16+i*.34),-2.68+i*.91,29.05-i*.94,s*(29+i*18),4.49-i*.42,1.03,['abyss','shadow','violet','star'])
crystal('veil',0,-3.81,29.61,1.55,'cloak','violet','star')
# Broken rotating sun wheel, sweeping about the head.
for i in range(20):
    a=math.pi*i/10
    x,z=7.13*math.sin(a),24.9+7.13*math.cos(a)
    b('halo','amber',x,8.1,z,1.86,.29,.2,i*18)
    if i%2==0: crystal('halo',x,8.03,z,1.08,'gold','jewel','light')
# Grip pivot for both weapons is 13.61. They occupy separate display sockets in
# the asset sheet. In-game a single right hand wields them at different times.
g='staff'
x=-21.75
b(g,'jewel',x,0,13.35,.73,.76,24.3)
b(g,'light',x,-.42,14.09,.19,.22,22.94)
b(g,'shadow',x,0,13.61,.92,.89,4.61)
for z in (2.5,3.13,11.34,15.9,23.2,24.4):
    b(g,'gold',x,0,z,1.16,1.13,.36)
crystal(g,x,0,1.3,1.48,'silver','ice','light')
for i in range(16):
    a=math.pi*i/8
    b(g,'rime' if i%2 else 'ice',x+3.09*math.sin(a),0,27.27+3.09*math.cos(a),1.28,.72,.45,22.5*i)
    if i%4==0:crystal(g,x+3.13*math.sin(a),-.21,27.27+3.13*math.cos(a),1.05)
for i in range(6):
    a=i*math.pi/3
    feather(g,'light',x,-.29,27.27,i*60,.19,.29,2.53,1.61)
    feather(g,'amber',x,0,27.27,i*60,.49,.63,1.29,3.41)
    b(g,'star',x+4.12*math.sin(a),0,27.27+4.12*math.cos(a),.52,.53,.52,i*60+45)
crystal(g,x,-.39,27.27,1.87,'silk','violet','star')
for s in (-1,1):
    feather(g,'gold',x,0,23.16,s*32,.31,.44,3.19,1.64)
    feather(g,'rime',x,0,17.46,s*14,.35,.4,5.22,2.72)
    b(g,'ice',x+s*1.54,.17,20.72,.44,.39,3.73,s*22)
    b(g,'light',x+s*2.24,.17,22.45,.72,.54,.72,45)
# Long, double-edged sword with a glass fuller, hooked guard and a split icicle tip.
g='shard'
x=21.75
b(g,'shadow',x,0,13.61,.72,.71,4.74)
for z in (11.39,12.12,15.23,15.97):b(g,'gold',x,0,z,.91,.9,.25)
crystal(g,x,0,10.73,1.26,'gold','violet','star')
for i,(z,w,h) in enumerate([(17.55,2.43,3.4),(23.27,1.83,8.18),(28.84,1.17,3.16),(31.32,.61,1.97)]):
    b(g,'silk' if i==0 else 'ice',x,0,z,w,.71,h)
    b(g,'light',x,-.38,z,.29,.17,h)
    for s in (-1,1):b(g,'rime',x+s*w*.5,0,z,.28,.74,h)
for s in (-1,1):
    b(g,'gold',x+s*1.62,0,16.56,3.52,.74,.61,-s*17)
    b(g,'violet',x+s*1.62,-.37,16.87,3.3,.33,.32,-s*17)
    fan(g,x+s*2.83,0,17.1,s*29,2.04,.85,['jewel','ice','rime','star'])
    b(g,'gold',x+s*.66,-.43,18.1,.22,.18,2.25,-s*28)
crystal(g,x,-.53,16.62,1.75,'gold','violet','light')
finish()

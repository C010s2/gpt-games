"""Ice-crystal bow on the native bow model. Four original 16px poses."""
from pathlib import Path
import json
from PIL import Image
from inlays import detail

ASSETS = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/ice_world'
COLORS = {
    '0':'092138','1':'134063','2':'11718F','3':'4ED7EC','4':'4ED7EC','5':'EBFFFF',
    'k':'322132','r':'693a38','l':'aa6542','g':'e3a54f','h':'ffe494',
    'i':'464680','v':'8686cb','s':'c0daf7','f':'f3ffff',
}

# The limbs share the same grip and string seats mirror around the shaft.
UPPER = [
    (5,1, ['.....554', '..5443223','g4321...g4','gh1']),
    (5,1, ['....54', '..5454332','g43211223','gh1.....g4']),
    (5,1, ['...54', '..544332', 'g43211232','gh1...213', '.......g4']),
    (5,1, ['...5','..54532','g4321332','gh1..123','......12','.......g4']),
]
NOTCHES = [(14,3,9),(14,4,10),(13,5,12),(13,6,14)]


def generate():
    for stage, (x0,y0,rows) in enumerate(UPPER):
        points={}
        for j,row in enumerate(rows):
            for i,c in enumerate(row):
                if c=='.':continue
                x,y=i+x0,j+y0
                points[x,y]=c
                points[y,x]={'5':'4','4':'3','3':'2'}.get(c,c)
        for i in range(3,7):
            points[i,9-i]='l' if i in (4,6) else 'r'
            points[i,10-i]='k'
        for x,y in [(3,6),(6,3)]:
            points[x,y]='h'
            points[x+1,y]='g'
            points[x,y+1]='r'
        # Paired ice tines and the gold nock seats stay with the limbs when drawn.
        for xx,yy,m in [(5,1,'5'),(5,2,'4'),(6,2,'2'),(7,3,'5'),(9,3,'h')]:
            points[xx,yy]=points[yy,xx]=m
        img=Image.new('RGBA',(16,16))
        def dot(x,y,m):
            img.putpixel((x,y),(*bytes.fromhex(COLORS[m]),255))
        for x,y in points:
            for xx,yy in ((x,y+1),(x,y-1),(x-1,y),(x+1,y)):
                dot(xx,yy,'0')
        for xy,c in points.items():dot(*xy,c)
        tip,top,nock=NOTCHES[stage]
        for y in range(top+1,nock+1):
            x=round(tip+(nock-tip)*(y-top)/(nock-top))
            for a,b in [(x,y),(y,x)]:dot(a,b,'4' if stage==3 else 's')
        if stage:
            head=stage-1
            for t in range(head+1,nock+1):
                dot(t+1,t,'1')
                dot(t,t,'s' if stage<3 else '5')
            for j,row in enumerate(['154','542','42.']):
                for i,c in enumerate(row):
                    if c!='.':dot(i+head,j+head,c)
            for j in (0,1):
                dot(nock-1+j,nock-2+j,'v')
                dot(nock-2+j,nock-1+j,'i')
            dot(nock,nock,'f')
        name='crystal_bow'+('' if not stage else '_'+str(stage-1))
        img.save(ASSETS/'textures/item'/(name+'.png'))
        # The built-in model handles handed poses, GUI projection and drops.
        obj={**detail(name),'loader':'ice_world:pixel_item','parent':'minecraft:item/bow','textures':{'layer0':'ice_world:item/'+name}}
        if not stage:
            obj['overrides']=[{'predicate':{'pulling':1,'pull':v},
                               'model':'ice_world:item/crystal_bow_'+str(i)}
                              for i,v in enumerate((0,.65,.9))]
        (ASSETS/'models/item'/(name+'.json')).write_text(json.dumps(obj,indent=2)+'\n',encoding='utf8')


if __name__=='__main__':
    generate()

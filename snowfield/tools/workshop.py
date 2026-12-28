"""Data, recipe book and original 16px sprites for the forge tool families."""
from pathlib import Path
import json
from vanilla_weapons import Icon

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / 'src/main/resources/assets/ice_world'
DATA = ROOT / 'src/main/resources/data'
MATERIALS = {
    'crag':     ('crag_ingot',     'crag',  '玄霜', 'Crag'),
    'sunsteel': ('sunsteel_ingot', 'sun',   '曜金', 'Sunsteel'),
    'boreal':   ('boreal_gem',     'aura',  '极光', 'Boreal'),
    'ember':    ('ember_ingot',    'ember', '赤烬', 'Ember'),
    'lunar':    ('lunar_prism',    'moon',  '月影', 'Lunar'),
}
TOOLS = {
    'sword': ('剑', ['M', 'M', 'S']),
    'axe': ('斧', ['MM','MS',' S']),
    'pickaxe': ('镐', ['MMM',' S ',' S ']),
    'shovel': ('锹', ['M','S','S']),
    'hoe': ('锄', ['MM',' S',' S']),
}


def write(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, ensure_ascii=False, indent=2) + '\n', encoding='utf8')


def finish(art, metal, tool):
    """A different forged profile for each family. Keep the grip on x+y=15."""
    if tool == 'rod':
        return
    if metal == 'crag':
        # Chisel points, bronze rivets and a steel socket.
        if tool == 'sword':
            art.patch(2,7,'54 42.52 .22h2 ..g22 ...2g2 .....22 .....22')
            art.patch(12,1,'554 .22')
        elif tool == 'pickaxe':
            art.patch(2,1,'...5 5544 422 .2')
            art.patch(9,3,'.y 4g .22')
        elif tool == 'axe':
            art.patch(3,4,'54 54 42 22')
            art.patch(8,3,'44h 22g .2')
        elif tool == 'shovel':
            art.patch(9,1,'..5544 .542 .4 4')
            art.patch(8,5,'4y .g')
        else:
            art.patch(3,2,'..4 544 22')
            art.patch(9,2,'4y .g')
        art.patch(1,13,'.b yd')
    elif metal == 'sun':
        # Back-swept spurs on the outside of each blade. Garnet in the socket.
        details={
            'sword':[(2,7,'.5 54 24 .3v ..j4.54 ....42'),(10,2,'....4 ..544 .442 442')],
            'axe':[(4,3,'..44 .44 54 42 42 2'),(9,3,'.v .j2 ..24')],
            'pickaxe':[(2,2,'..54 .52 4'),(10,3,'4v .j2 ..4 ...44')],
            'shovel':[(8,3,'.54 54 4v 2j .24')],
            'hoe':[(3,2,'..54 .52 4'),(10,2,'4v .j2 ..4')],
        }
        for x,y,mask in details[tool]:art.patch(x,y,mask)
        art.patch(1,13,'.g 4g')
    elif metal == 'aura':
        # Two narrow ice vanes grow from the ferrule.
        x,y={'sword':(5,10),'pickaxe':(9,6),'axe':(9,6),'hoe':(10,5),'shovel':(9,6)}[tool]
        if tool=='hoe':
            art.patch(9,2,'55 .42 ..2')
        else:
            art.patch(x-1,y-3,'5 4 45 .42 ..24 ...5')
        if tool=='sword':
            art.patch(2,6,'5 4 4 24 ..5 ....442 .....2')
        elif tool=='axe':art.patch(6,1,'..5 ..4 ..54 ...2 ....2 .....4')
        elif tool=='pickaxe':art.patch(12,6,'4 42 .2 ..4')
        elif tool=='hoe':art.patch(6,1,'54 2.2')
        elif tool=='shovel':art.patch(11,1,'..5 .55 ..42 ...2')
        art.patch(1,13,'.2 5p')
    elif metal == 'ember':
        # Blackened handles, a recessed hot cutting edge and a hooked tip.
        for at in range(1,5 if tool=='sword' else 8):
            art.put(at,15-at, '1' if at%3 else 'g')
            art.put(at+1,15-at,'k')
        details={
            'sword':[(2,7,'5 42 12 .26 ..22 ....42 .....5'),(8,3,'.....5 ....52 ...22 ..2 .4 2')],
            'axe':[(3,3,'.5 .52 .42 42 41 2'),(8,2,'..5 .52 21 ..44 ...2')],
            'pickaxe':[(3,1,'..55 .442 2 .2'),(10,3,'4y .24 ..2 ..22 ..2 ..5')],
            'hoe':[(4,1,'..54 .442 42 .2'),(10,3,'5 .24 ..2')],
            'shovel':[(9,1,'....4 ..52 .542 422 .2')],
        }
        for x,y,mask in details[tool]:art.patch(x,y,mask)
        art.patch(1,13,'.1 4k')
    elif metal == 'moon':
        # Crescent cuts and pale metal bindings.
        details={
            'sword':[(2,7,'..5 .54 54 .2c .12 ..22..5 ....24')],
            'axe':[(3,1,'...554 ..54 .54 .4 44 42 2'),(9,3,'.a .2 ...3')],
            'pickaxe':[(2,2,'..54 .54 42 4'),(9,3,'..a .a2 ..24')],
            'hoe':[(3,2,'..54 .54 42 4'),(10,2,'.a .2')],
            'shovel':[(8,2,'...54 .54 44 42 .22 ..a')],
        }
        for x,y,mask in details[tool]:art.patch(x,y,mask)
        art.patch(1,13,'.i ai')


def icon(key, metal, tool):
    art = Icon(metal)
    art.grip(end=6 if tool=='sword' else 9)
    if tool=='sword':
        # Constant-width spine, stepped point and perpendicular crossguard.
        art.patch(5,1,"""
            ........54
            .......642
            ......542
            .....442
            ....442
            ...542
            ..542
            .442
            442
            .2
        """)
        art.patch(2,7,"""
            4
            42
            .42
            ..32
            ...32
            ....32
            .....2
        """)
        art.patch(1,14,'2')
    elif tool=='pickaxe':
        art.grip(end=12)
        art.patch(3,1,"""
            ..5554
            .442244
            22....44
            .......42
            ........42
            .........42
            .........42
            .........42
            ..........2
        """)
    elif tool=='axe':
        art.grip(end=12)
        art.patch(4,1,"""
            ...544
            ..64442
            .544442
            .4444224
            .444.222
            .442
            .22
        """)
    elif tool=='shovel':
        art.grip(end=10)
        art.patch(8,1,"""
            ...554
            ..6442
            .54442
            54442
            4442
            222
        """)
    elif tool=='hoe':
        art.grip(end=12)
        art.patch(4,1,"""
            ..5544
            .442224
            22....42
            .......42
            ........2
        """)
    elif tool=='rod':
        art=Icon('ice')
        for i in range(1,15):
            art.put(i,15-i, '5' if i%5==0 else '4')
            if i<14:art.put(i+1,15-i,'2')
        art.patch(3,10,'..y .g')
        art.patch(10,3,'..y .g')
    finish(art,metal,tool)
    art.save(key)
    write(ASSETS/'models/item'/(key+'.json'),
          {'loader':'ice_world:pixel_item','parent':'minecraft:item/handheld',
           'textures':{'layer0':'ice_world:item/'+key}})


def recipe(name, pattern, key, count=1):
    write(DATA/'ice_world/recipes'/(name+'.json'), {
        'type':'minecraft:crafting_shaped', 'category':'equipment', 'pattern':pattern, 'key':key,
        'result':{'item':'ice_world:'+name,'count':count}
    })


def unlock(material, recipes):
    write(DATA/'ice_world/advancements/recipes'/('workshop_'+material+'.json'), {
        'criteria':{'material':{'trigger':'minecraft:inventory_changed',
                               'conditions':{'items':[{'items':['ice_world:'+material]}]}}},
        'rewards':{'recipes':['ice_world:'+item for item in recipes]}
    })


def generate():
    names = {'royal_crystal_rod': ('王庭冰晶柄', 'Royal Crystal Rod')}
    for kind,(material,metal,zh,en) in MATERIALS.items():
        tools = []
        for tool,(term,pattern) in TOOLS.items():
            name = kind+'_'+tool
            tools.append(name)
            names[name] = (zh+term, en+' '+tool.title())
            icon(name, metal, tool)
            recipe(name, pattern, {'M':{'item':'ice_world:'+material},'S':{'tag':'forge:rods/wooden'}})
        unlock(material, tools)
    extras = {'sword':['dawn_saber','millennial_ice_sword','ember_rapier','eclipse_dagger'],
              'axe':['rime_cleaver'], 'pickaxe':['seismic_maul']}
    for tool in TOOLS:
        values = [kind+'_'+tool for kind in MATERIALS] + extras.get(tool, [])
        tag = {'replace':False, 'values':['ice_world:'+v for v in values]}
        write(DATA/'minecraft/tags/items'/(tool+'s.json'), tag)
    write(DATA/'forge/tags/items/tools/bows.json', {'replace':False,'values':['ice_world:crystal_bow']})
    icon('royal_crystal_rod', 'ice', 'rod')
    recipe('royal_crystal_rod',['I','D','I'],
           {'I':{'item':'ice_world:star_ice'},'D':{'item':'ice_world:imperial_signet'}},4)
    rod = {'item':'ice_world:royal_crystal_rod'}
    recipe('millennial_ice_sword',['G','G','R'],{'G':{'item':'ice_world:boreal_gem'},'R':rod})
    recipe('crystal_bow',[' RS','R S',' RS'],{'R':rod,'S':{'tag':'forge:string'}})
    unlock('imperial_signet',['royal_crystal_rod'])
    unlock('royal_crystal_rod',['millennial_ice_sword','crystal_bow'])
    for tag in ('stone_tool_materials','stone_crafting_materials'):
        write(DATA/'minecraft/tags/items'/(tag+'.json'),{'replace':False,'values':['ice_world:froststone']})
    for i,lang in enumerate(('zh_cn','en_us')):
        write(ROOT/'tools'/('workshop_'+lang+'.json'), {'item.ice_world.'+k:v[i] for k,v in names.items()})


if __name__ == '__main__':
    generate()

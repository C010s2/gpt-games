"""Generate recipes and translations for the five equipment sets."""
from pathlib import Path
import json
from item_art import generate as generate_items
base=Path(__file__).resolve().parents[1]
d=base/'src/main/resources/data/ice_world'
def save(path,data):
    path.parent.mkdir(parents=True,exist_ok=True)
    path.write_text(json.dumps(data,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
def ice(name):return 'ice_world:'+name
defs={
 'ember':('ember_ingot','赤烬锭','Ember Ingot','赤烬','Ember'),
 'lunar':('lunar_prism','月影棱晶','Lunar Prism','月影','Lunar'),
 'crag':('crag_ingot','玄霜锭','Crag Ingot','岩卫','Crag'),
 'sunsteel':('sunsteel_ingot','曜金锭','Sunsteel Ingot','曜金','Sunsteel'),
 'boreal':('boreal_gem','极光宝石','Boreal Gem','天穹','Boreal')}
mat_recipes={
 'ember':([ice('sunsteel_ingot'),'minecraft:diamond','minecraft:blaze_powder'],2),
 'lunar':([ice('boreal_gem'),'minecraft:gold_ingot','minecraft:amethyst_shard'],1),
 'crag':(['minecraft:iron_ingot',ice('star_ice'),ice('froststone')],1),
 'sunsteel':(['minecraft:gold_ingot',ice('star_ice'),'minecraft:blaze_powder'],1),
 'boreal':(['minecraft:diamond',ice('star_ice'),'minecraft:amethyst_shard',ice('aurora_bloom')],2)}
types={
 'helmet':('盔','Helm',['XXX','X X']),
 'chestplate':('胸甲','Chestplate',['X X','XXX','XXX']),
 'leggings':('护腿','Leggings',['XXX','X X','X X']),
 'boots':('靴','Boots',['X X','X X'])}
sets={
 'ember':('赤烬四件套 · 抗火与急迫 I','Ember set · Fire Resistance and Haste I'),
 'lunar':('月影四件套 · 水下呼吸，低于半血时每 3 秒回复 1 点生命','Lunar set · Water Breathing, heal 1 HP every 3s below half health'),
 'crag':('岩卫四件套 · 抗性提升 I','Crag set · Resistance I'),
 'sunsteel':('曜金四件套 · 力量 I','Sunsteel set · Strength I'),
 'boreal':('天穹四件套 · 速度 I 与缓降','Boreal set · Speed I and Slow Falling')}
weapons={
 'ember_rapier':('ember','烬火刺剑','Ember Rapier','右键直刺 8 格，贯穿并点燃 5 秒。冷却 4 秒','Pierce a line of foes up to 8 blocks away, igniting them for 5s. 4s cooldown',['  X',' X ','P  ']),
 'magma_axe':('ember','熔脉斧','Magma Axe','右键喷发熔柱，震飞 5 格内的敌人。冷却 9 秒','Erupt beneath enemies within 5 blocks, launching them upward. 9s cooldown',['XX','XP',' P']),
 'solar_disc':('ember','炽阳轮','Solar Disc','右键放出 7 格日轮，施加发光和虚弱 II 共 5 秒。冷却 8 秒','Illuminate and weaken nearby enemies for 5s within 7 blocks. 8s cooldown',[' X ','XLX',' X ']),
 'phoenix_rod':('ember','凤羽杖','Phoenix Rod','右键灭火并恢复 7 点生命，获得 6 秒抗火。冷却 22 秒','Extinguish yourself, heal 7 HP and resist fire for 6s. 22s cooldown',['FXF',' P ',' P ']),
 'flare_lance':('ember','熔星矛','Flare Lance','右键引爆瞄准点周围 3.5 格，点燃 3 秒。射程 24 格，冷却 7 秒','Blast a 3.5-block area up to 24 blocks away, igniting foes for 3s. 7s cooldown',['  X',' PL','P  ']),
 'moon_scythe':('lunar','暗月镰','Moon Scythe','右键收割前方 5 格，每命中一个敌人回复 2 点生命，上限 6 点。冷却 10 秒','Reap a 5-block semicircle. Recover 2 HP per enemy hit, up to 6 HP. 10s cooldown',['XXX','  P','  P']),
 'graviton_mace':('lunar','潮汐锤','Tidal Mace','右键将 8 格内的敌人拉向自己。冷却 10 秒','Pull enemies within 8 blocks toward you. 10s cooldown',['XXX','XPX',' P ']),
 'eclipse_dagger':('lunar','蚀影匕','Eclipse Dagger','右键获得 5 秒隐身与速度 III。冷却 16 秒','Gain Invisibility and Speed III for 5s. 16s cooldown',[' X','P ']),
 'winter_chime':('lunar','仲冬铃','Midwinter Chime','右键束缚 6 格内的敌人 2.5 秒。冷却 12 秒','Root enemies within 6 blocks for 2.5s. 12s cooldown',[' X ','XLX',' F ']),
 'arc_wand':('lunar','星链杖','Arc Wand','右键发射连锁星电，最多命中 5 个目标。射程 24 格，冷却 6 秒','Chain lightning through up to 5 targets. 24-block range, 6s cooldown',['X X',' L ',' P ']),
 'seismic_maul':('crag','裂岳战锤','Seismic Maul','右键震退半径 5 格内的敌怪，冷却 8 秒。也可采矿','Use for a 5-block shockwave. Mines as a pickaxe. 8s cooldown',['XXX','XPX',' P ']),
 'rime_cleaver':('crag','霜牙战斧','Rime Cleaver','命中施加 3 秒缓慢 II。右键劈出 5 格冰锋，冷却 6 秒。可伐木去皮','Hits slow foes for 3s. Use for a 5-block ice fan. 6s cooldown. Strips logs',['XX','XP',' P']),
 'dawn_saber':('sunsteel','拂晓军刀','Dawn Saber','右键向前突进，冷却 5 秒','Use to dash forward. 5s cooldown',['  X',' X ','P  ']),
 'corona_staff':('sunsteel','日冕权杖','Corona Staff','右键发射 22 格光束，命中敌怪使其发光。冷却 2 秒','Use to mark a hostile target with a 22-block solar ray. 2s cooldown',[' X ','XLX',' P ']),
 'aurora_glaive':('boreal','流光长戟','Aurora Glaive','右键向前扫出 8 格寒流，施加缓慢与虚弱。冷却 7 秒','Use for an 8-block slowing, weakening frost sweep. 7s cooldown',[' XX',' PX','P  ']),
 'cloud_staff':('boreal','踏云法杖','Cloud Staff','右键跃向高空并获得 7 秒缓降，冷却 14 秒','Use to launch upward with 7s of Slow Falling. 14s cooldown',['XFX',' P ',' P '])}
lang={'skill.ice_world.glacier':('右键斩出 7 格冰棱扇面，施加 4 秒冻伤。冷却 5 秒','Sweep a 7-block arc of crystals, inflicting Frostbite for 4s. 5s cooldown')}
def named(key,cn,en):lang['item.ice_world.'+key]=(cn,en)
def unlock(item,results):
    save(d/('advancements/recipes/'+results[0]+'.json'),{'criteria':{'material':{'trigger':'minecraft:inventory_changed','conditions':{'items':[{'items':[ice(item)]}]}}},'rewards':{'recipes':list(map(ice,results))}})
def shaped(key,rows,letter):
    chars=set(''.join(rows)) - {' '}
    ref={'X':ice(letter),'P':ice('rime_planks'),'L':ice('dawn_lantern'),'F':'minecraft:feather'}
    save(d/('recipes/'+key+'.json'),{'type':'minecraft:crafting_shaped','category':'equipment','pattern':rows,
             'key':{k:{'item':ref[k]} for k in sorted(chars)},'result':{'item':ice(key)}})
for name,(item,cn,en,zh,eng) in defs.items():
    lang['armor.ice_world.'+name]=sets[name]
    named(item,cn,en)
    ingredients,quantity=mat_recipes[name]
    save(d/('recipes/'+item+'.json'),{'type':'minecraft:crafting_shapeless','category':'misc',
        'ingredients':[{'item':i} for i in ingredients],'result':{'item':ice(item),'count':quantity}})
    unlock(item,[name+'_'+kind for kind in types]+[key for key,arg in weapons.items() if arg[0]==name])
    for kind,(suffix,term,pattern) in types.items():
        key=name+'_'+kind
        named(key,zh+suffix,eng+' '+term)
        shaped(key,pattern,item)
    for key,(owner,cn2,en2,h1,h2,pattern) in weapons.items():
        if owner!=name:continue
        named(key,cn2,en2);named(key+'.info',h1,h2);shaped(key,pattern,item)
unlock('star_ice',[v[0] for v in defs.values()])
for idx,key in enumerate(['zh_cn','en_us']):
    save(base/('tools/gear_'+key+'.json'),{k:v[idx] for k,v in lang.items()})
generate_items()
print('Armory resources generated:',len(lang),'language keys')

"""Assemble a standalone Chinese field guide from the built-in recipes, art and game screenshots."""
import base64,json,sys,struct
from pathlib import Path
from collections import Counter
root=Path(__file__).resolve().parents[1]
shots=Path(sys.argv[1]) if len(sys.argv)>1 else root/"docs/guide"
output=Path(sys.argv[2]) if len(sys.argv)>2 else root/"build/snowfield-guide.html"
output.parent.mkdir(parents=True,exist_ok=True)
assets=root/'src/main/resources/assets/ice_world'
data=root/'src/main/resources/data/ice_world'
read=lambda f: json.loads(f.read_text(encoding='utf8'))
lang=read(assets/'lang/zh_cn.json')
def uri(path,mime="image/png"):
    # Optional pre-encoded web copies keep the offline guide portable. Original
    # full-resolution PNGs remain in the screenshot folder.
    if path.parent==shots:
        web=(Path(sys.argv[3]) if len(sys.argv)>3 else shots)/(path.stem+'.webp')
        if web.is_file():path,mime=web,'image/webp'
    return 'data:'+mime+';base64,'+base64.b64encode(path.read_bytes()).decode()
def picture(src,alt):
    return f'<img class="photo" loading="lazy" src="{uri(src)}" alt="{alt}" tabindex="0" role="button">'
def capture(key,alt):
    src=shots/('shot-'+key+'.png')
    return picture(src,alt)
def recordings():
    # Keep each MP3 in the offline page once. The player initially owns PolarLight.
    score=root/'art/score15'
    tracks=[('roam','松间初雪 · 探索'),('duel','逐锋 · 冰雪巨魔'),('scepter','王庭雪祷 · 冰雪帝王'),
            ('wyrm','熔心狂潮 · 烬脊地龙'),('knell','沉钟挽歌 · 丧钟守望者'),('rose','荆棘圆舞 · 荆棘女爵'),
            ('silk','折光蛛网 · 镜晶织母'),('hall','沉钟回廊 · 雪神降临'),('crown','霜天剑舞 · 雪神觉醒')]
    def track(key):
        return (score if key in ('roam','duel','hall','crown') else root/'art/score16')/(key+'.mp3')
    return ''.join(f'<option value="{key}" data-src="{uri(track(key),"audio/mpeg")}">{label}</option>'
                   for key,label in tracks)
vanilla=dict(cobweb='蜘蛛网',magma_block='岩浆块',chiseled_deepslate='錾制深板岩',amethyst_shard='紫水晶碎片',blaze_powder='烈焰粉',bone='骨头',compass='指南针',diamond='钻石',feather='羽毛',glass='玻璃',glowstone='荧石',gold_ingot='金锭',iron_ingot='铁锭',paper='纸',snowball='雪球')
vanilla.update({
    'cooked_meat':'任一熟肉',
    'stick':'木棍','string':'线','rods/wooden':'木棍','rime_logs':'雾凇松原木类','planks':'木板',
    'logs':'原木','rods':'杆','ingots/iron':'铁锭','cobblestone':'圆石','stone':'石头','furnace':'熔炉',
    'campfire':'营火','charcoal':'木炭','coal':'煤炭','lava_bucket':'熔岩桶','iron_bars':'铁栏杆',
    'copper_ingot':'铜锭','coal_block':'煤炭块','flint':'燧石','torch':'火把','chains':'锁链',
    'rabbit':'生兔肉','cooked_rabbit':'熟兔肉','mutton':'生羊肉','cooked_mutton':'熟羊肉',
    'wheat':'小麦','bowl':'碗','dried_kelp':'干海带','baked_potato':'烤马铃薯','sugar':'糖',
    'rabbit_stew':'兔肉煲','bread':'面包','bone_meal':'骨粉','crafting_table':'工作台',
    'leather':'皮革','emerald':'绿宝石','paper':'纸','barrel':'木桶','bricks':'红砖块',
    'brick':'红砖','netherrack':'下界岩','cobbled_deepslate':'深板岩圆石','blackstone':'黑石',
    'smooth_stone':'平滑石头','coal_ores':'煤矿石','sand':'沙子','snow_block':'雪块',
})
def title(key):
    return vanilla.get(key) or lang.get('item.ice_world.'+key) or lang['block.ice_world.'+key]

def icon_path(key):
    for kind in ('item','block'):
        path=assets/('textures/'+kind+'/'+key+'.png')
        if path.exists():return path
    # Steps, gates, machine fronts and slabs share their placed block's material.
    path=assets/'models/item'/(key+'.json')
    visited=set()
    while path.is_file() and path not in visited:
        visited.add(path)
        model=read(path)
        tex=model.get('textures',{})
        for name in ('layer0','front','all','side','texture','top','end','particle','cross','bottom'):
            value=tex.get(name,'')
            if value.startswith('ice_world:'):
                icon=assets/'textures'/(key_of(value)+'.png')
                if icon.exists():return icon
        path=assets/'models'/(key_of(model.get('parent',''))+'.json')
    raise KeyError('Missing icon for '+key)

def icon(key):
    if key=='':return '<span class="slot"></span>'
    label=title(key)
    if key in vanilla:
        return f'<span class="slot base" title="{label}">{label}</span>'
    return f'<span class="slot" title="{label}"><img src="{uri(icon_path(key))}" alt="{label}"></span>'

def key_of(ingredient):
    if isinstance(ingredient,list):ingredient=ingredient[0]
    if isinstance(ingredient,dict):ingredient=ingredient.get('item') or ingredient['tag']
    return ingredient.split(':')[-1]
domains=[
 ('cinder_bastion','cinder_scale','cinder_wyrm','cinder_fang','slag_shaman','錾制磨制黑石','副手拿打火石，主手持龙鳞右键焰台。打火石可在堡内宝箱中找到。'),
 ('bell_abbey','bell_clapper','bell_warden','toll_bell','vermilion_archer','錾制深板岩','面向北方，持钟槌依次右键左、右、中三座钟台。按台边灯数从少到多敲，敲对后侧台变成金块。敲错顺序需从头再来。'),
 ('thorn_manor','thorn_bud','thorn_matron','rose_diadem','shard_hound','錾制砂岩','从苑内的宝箱取一朵虞美人放到副手，主手持花苞右键花台。成功时献出一朵花。'),
 ('prism_nest','prism_lens','prism_weaver','weaver_eye','shard_spider','錾制石英块','找到棱镜台正南第三格的紫水晶块，站在上面面朝北，持透镜右键棱镜台。')]
lands={
    'cinder_bastion':('熔渊龙骨','穿过矿道，沿熔渊上白色脊骨铺成的长堤走向发光的龙颅。熔脉上方的玻璃可以安全踏过。要徒步返回地表，从外门向南走，在东侧登上黑石阶梯，折返四次后从西口出井。','magma_block','龙息卷着火刺，地裂翻出岩锥。地面的岩浆块会烫伤你，潜行经过或用镐挖走。'),
    'bell_abbey':('管风琴中殿','穿过书库，沿彩窗与长椅之间的红毯，前往管风琴下的三座钟台。','chiseled_deepslate','注意铜摆与坠下的巨钟。两格高的石柱可以当掩体，也能用镐挖开。'),
    'thorn_manor':('冰瀑花谷','沿花篱穿过樱树林，过木桥就能看见冰瀑。小心脚下的冻溪和桥头的荆棘。','rose_briar','毒蔷薇从脚下张开，藤蔓沿地面伸向你。女爵留下的浆果丛会刺伤穿行者，成熟后可以采果。'),
    'prism_nest':('云上断岛','带好雪原罗盘，沿玻璃悬桥穿过断岛，朝黑晶巨蛛的六只眼睛前进，在悬茧下迎战织母。用罗盘返回主世界，别从断岛跳下。','cobweb','织母能自由穿过蛛网。拿剑清网可以取线，用剪刀能完整收回原版蜘蛛网。')}
routes=['snow_compass','troll_horn','royal_decree','divine_mirror']+[d[1] for d in domains]
weapons=['seismic_maul','rime_cleaver','dawn_saber','corona_staff','aurora_glaive','cloud_staff',
         'ember_rapier','magma_axe','solar_disc','phoenix_rod','flare_lance',
         'moon_scythe','graviton_mace','eclipse_dagger','winter_chime','arc_wand']
materials=['crag_ingot','sunsteel_ingot','boreal_gem','ember_ingot','lunar_prism']
armor=[s+'_'+t for s in ['crag','sunsteel','boreal','ember','lunar'] for t in ['helmet','chestplate','leggings','boots']]
order=routes+materials+weapons+armor
recipes={f.relative_to(data/'recipes').with_suffix('').as_posix():read(f)
         for f in (data/'recipes').rglob('*.json')}
assert set(order)<=set(recipes)
def entry(name):
    rec=recipes[name]
    result=key_of(rec['result'])
    qty=rec['result'].get('count',1) if isinstance(rec['result'],dict) else rec.get('count',1)
    if 'pattern' in rec:
        method='工作台'
        keys=[key_of(rec['key'][c]) if c!=' ' else '' for row in rec['pattern'] for c in row.ljust(3)]
    elif 'ingredients' in rec:
        method='无序合成'
        keys=[key_of(d) for d in rec['ingredients']]
    else:
        method={'stonecutting':'切石机','smelting':'熔炉','blasting':'高炉','smoking':'烟熏炉',
                'campfire_cooking':'营火','thawing':'解冻炉'}[key_of(rec['type'])]
        keys=[key_of(rec['ingredient'])]
    grid=''.join(icon(k) for k in keys+['']*(9-len(keys)))
    costs=' · '.join(title(k)+' ×'+str(n) for k,n in Counter(keys).items() if k)
    info=lang.get('item.ice_world.'+result+'.info','')
    if name in armor:info=lang['armor.ice_world.'+name.split('_')[0]]
    family='启程' if name in routes else '材料' if name in materials else '武器' if name in weapons else '盔甲' if name in armor else '建筑'
    if name.startswith('food/') or method in ('营火','烟熏炉','解冻炉') or 'thawing' in name or result.startswith(('raw_venison','cooked_','thawing_','frostroot')):family='食物'
    elif name.startswith('mining/') or result.startswith('raw_'):family='矿物'
    elif name.startswith(('flora/','rime_','stripped_rime_')) and name!='rime_cleaver' or result.endswith(('_seeds','_wood','_log')):family='林业'
    elif result.endswith(('_pickaxe','_hoe','_axe','_shovel','_sword')) and result not in weapons:family='工具'
    if result in ('royal_crystal_rod','crystal_bow','millennial_ice_sword'):family='武器'
    if rec.get('cookingtime'):method+=f" · {rec['cookingtime']/20:g} 秒"
    count=' ×'+str(qty) if qty>1 else ''
    return f'<article data-cat="{family}" data-key="{result} {" ".join(dict.fromkeys(keys))}"><div class="recipe">{grid}</div><div><small>{method}</small><h4>{icon(result)}{title(result)}{count}</h4><p>{costs}</p><p>{info}</p></div></article>'
allrecipes=''.join(entry(k) for k in order+sorted(set(recipes)-set(order)))
bosses=[
 ('獠牙石堡','frost_troll','420','岩垒守卫','巨魔獠牙','巨魔高 30 格。拉开距离时留意他手中凝聚的冰岩，近身则绕到背后避开扇形横扫。双拳砸地后，震波从脚下向外推至 14 格，等波峰逼近再跳。外圈会升起两至三格高的<b>浮冰</b>，从缺口穿过，也可以带精准采集工具回收。',[('tusk_keep','獠牙石堡'),('seals','号角战鼓'),('tusk_hall','巨兽裂谷'),('troll_in','破冰降临'),('troll','巨魔近景'),('troll_cast','巨魔出招'),('troll_out','冰躯崩碎')]),
 ('金顶王宫','ice_emperor','270','甲胄戟卫','帝王印玺、千年冰剑、冰晶弓','3.65 格内，帝王左右横斩后接突刺，命中附加缓慢和霜蚀。弧形剑气还会向前飞出约 11 格，队友要错开站位。<br>一退远，他立刻换弓，每 11 刻一发。中箭会被冰缚，并受到霜蚀和虚弱。箭矢落地 11 刻后会刺出冰锥。离落点至少 2.15 格，再借柱廊靠近。',[('golden_court','金顶王宫'),('royal_seal','剑弓试炼'),('royal_hall','金顶朝堂'),('emperor_in','御剑登场'),('emperor','千年冰剑'),('emperor_cast','弧形剑气'),('bow','冰晶弓'),('emperor_arrow','冰箭连射'),('emperor_out','王冠陨落')]),
 ('浮空神殿','snow_goddess','920','六翼神卫','凛冬之心','雪原唯一的真神，两阶段身高均为 <b>1.95 格</b>。9 秒降临后，她以无翼之姿贴地悬浮，免疫投射物。杖尖展开法阵，7 刻后射出冰爆雪球。横移避开落点周围的 9×9 区域，躲过爆炸、霜蚀和虚弱，等她侧身绕近再挥剑。<br>留在神殿可见证 22 秒的星核陨落。按潜行可退出运镜。在辅助功能中将屏幕扭曲效果调至零，可关闭自动运镜与全屏闪光。',[('sky_sanctum','浮空神殿'),('sky_seal','星盘'),('sky_hall','弦月浮岛'),('goddess_in','极光降临'),('goddess','无翼之姿'),('staff','杖尖法阵'),('growing','神格觉醒'),('ascent','升空展翼'),('divine','凛冬真身'),('eclipse','永夜'),('storm','全境暴雪'),('shelter','屋檐避风'),('goddess_out','星核陨落')])]
secrets=[
 ('第一进二层木廊有 4 箱，第二进三层另有 2 箱。','第二进底层的左右外廊，各找一块'+title('inscribed_frost_bricks')+'，按下即可打开同侧密室。'),
 ('先上第一进二层找 4 箱，第二进的二层外阁另有 2 箱。','登上第二进二层，左右外廊各有两块錾制石英块。解开机关，进入藏书密室。'),
 ('前方空岛的星仪台有 4 箱，后方空岛的天桥另有 2 箱。','沿天桥抵达后侧上层星仪台。两侧各找三块紫水晶块，逐侧开启星仪密室。')]
ritual_extras=['裂谷尽头立着巨兽的头骨。第三声鼓响，巨魔从断肋之间苏醒。','在宫灯下，面朝红毯尽头的王座，剑台在左，弓台在右。试炼不会消耗剑和弓。','浮岛北侧悬着一轮弦月。保持仰望，中途不要离开星盘。']
def crest(entity):
    name=lang['entity.ice_world.'+entity]
    atlas=uri(assets/'textures/gui'/(entity+'.png'))
    return f'<div class="crest" role="img" aria-label="{name}专属血条" style="--atlas:url({atlas})"><b>{name}</b></div>'
def album(entity,scenes):
    images=''.join(f'<figure>{capture(key,description)}</figure>' for key,description in scenes)
    controls=''.join(f'<button class="{"on" if n==0 else ""}">{description}</button>' for n,(key,description) in enumerate(scenes))
    return f'<div class="gallery">{crest(entity)}{images}<div class="controls">{controls}</div></div>'
def palace(i,b):
    location,entity,hp,guard,drop,tips,scenes=b
    ritual=lang['msg.ice_world.ritual_'+routes[i+1]]
    routes_inside=[
        [('tusk_ramp','山门雪坡'),('tusk_feast','长屋宴厅'),('tusk_runes','暗门机关'),('tusk_vault','密室宝箱')],
        [('royal_stairs','侧阁楼梯'),('royal_runes','书墙机关'),('royal_vault','王室秘藏')],
        [('sky_bridge','空中长廊'),('sky_runes','星台机关'),('sky_vault','星仪密室')]]
    scenes=scenes[:3]+routes_inside[i]+scenes[3:]
    treasure,puzzle=secrets[i]
    boss=lang['entity.ice_world.'+entity]
    return f'''<section class="palace">{album(entity,scenes)}
    <div><small>0{i+1} &nbsp; ∕ &nbsp; {location} · {hp} 生命</small><h3>{boss}</h3>
    <p class="rite"><b>{scenes[1][1]}</b>{ritual}。{ritual_extras[i]}</p>
    <p>{tips}</p><p class="loot"><b>守卫</b>{guard} ×20<br><b>战利品</b>{drop}</p>
    <details><summary>宝箱路线与暗门机关</summary><p>{treasure}{puzzle}每侧各有 1 个宝箱。</p>
    <p>看开关上方白色蛙明灯的数量。每一侧单独解谜，按灯数从少到多依次右键下方开关，按错会重置。</p></details>
    {entry(routes[i+1])}</div></section>'''
def maze_maps(site):
    # Decode actual archways from the packed structure rather than regenerating a random maze.
    with (data/'labyrinth'/(site+'.lab')).open('rb') as fp:
        def get(fmt):
            return struct.unpack('>'+fmt,fp.read(struct.calcsize('>'+fmt)))
        palette=[fp.read(get('H')[0]) for _ in range(get('B')[0])]
        chest_id=palette.index(b'minecraft:chest')
        solid=set()
        chests=[]
        for i in range(get('H')[0]):
            x,z,n=get('bbB')
            for y,block in struct.iter_unpack('BB',fp.read(n*2)):
                if y in (2,12):solid.add((x,y,z))
                if block==chest_id:chests.append((x,y,z))
        guards=[get('bbb') for _ in range(get('B')[0])]
    stairs=[(-60,44),(60,44)]
    def plan(floor):
        y=10*floor+2
        walls=[]
        for x in range(-78,79,12):
            for z in range(2,87,12):
                for dx,dz in ((1,0),(0,1)):
                    if x+dx*12>78 or z+dz*12>86:continue
                    if (x+6*dx,y,z+6*dz) in solid:
                        walls.append(f'M{x},{z}l{12*dx},{12*dz}')
                    else:
                        walls.append(f'M{x},{z}l{3*dx},{3*dz}m{6*dx},{6*dz}l{3*dx},{3*dz}')
        start=(0,8 if floor else 80)
        queue=[start]
        paths={start:[(0,0 if floor else 88),start]}
        for x,z in queue:
            for dx,dz in ((0,-6),(6,0),(0,6),(-6,0)):
                nxt=(x+dx*2,z+dz*2)
                if nxt in paths or (x+dx,y,z+dz) in solid:continue
                if -72<=nxt[0]<=72 and 8<=nxt[1]<=80:
                    paths[nxt]=paths[x,z]+[nxt]
                    queue.append(nxt)
        assert len(paths)==91 and all(point in paths for point in stairs),site
        watch=[(x,z) for x,h,z in guards if h==y-1]
        prizes=[(x,z) for x,h,z in chests if h==y-1]
        assert len(watch)==10 and len(prizes)==8,site
        return walls,paths,watch,prizes
    floors=[plan(f) for f in range(2)]
    step=min(stairs,key=lambda p:sum(len(paths[p]) for _,paths,_,_ in floors))
    images=[]
    for (walls,paths,watch,prizes),caption in zip(floors,['一层　由南门入内，找到亮阶','二层　从同侧楼梯出发，向北穿过天桥']):
        path=' '.join(f'{x},{z}' for x,z in paths[step])
        markers=''.join(f'<circle cx="{x}" cy="{z}" r="1.7" fill="#ff778b"/>' for x,z in watch)
        for x,z in prizes:
            markers+=f'<path d="M{x},{z-2.6}l2.6,2.6 -2.6,2.6 -2.6,-2.6Z" fill="#ffcf69"/>'
        for sign in (-1,1):
            markers+=f'<path d="M{sign*60-3},47h6m-5,-3h4m-3,-3h2" stroke="#fff" stroke-width="1.8"/>'
        images.append(f'''<figure><figcaption>{caption}</figcaption>
        <svg viewBox="-81 -1 162 90" role="img" aria-label="{caption}">
        <path d="{"".join(walls)}" stroke="#6582a0" stroke-width="1.4" stroke-linecap="square" fill="none"/>
        <polyline points="{path}" fill="none" stroke="#6ff9ea" stroke-linejoin="round" stroke-width="1.5"/>{markers}</svg></figure>''')
    return f'''<details class="maze"><summary>查看两层迷宫路线与宝箱分布</summary>
    <p>上北下南　<span>━ 推荐路线</span>　<b>◆ 宝箱</b>　<em>● 守卫</em>　白阶为楼梯</p>{"".join(images)}</details>'''

def table_rows(file,columns):
    rows=[]
    for line in (root/'tools'/file).read_text(encoding='utf8').splitlines():
        if not line.startswith('|'):continue
        cells=[v.strip() for v in line.strip('|').split('|')]
        if len(cells)==columns:rows.append(cells)
    return rows[2:]

def spells():
    attacks=table_rows('divine.md',2)
    assert len(attacks)==18
    cards=[]
    photos=[]
    for i,(name,counter) in enumerate(attacks):
        assert name==lang[f'skill.ice_world.divine_{i}']
        scene=capture('spell'+str(i),name) if i>=14 else ''
        cards.append(f'<div class="spell">{scene}<b>{name}</b><p>{counter}</p></div>')
        if i in (4,8,13):photos.append(f'<figure>{capture("spell"+str(i),name)}<figcaption>{name}　↗</figcaption></figure>')
    return f'''<div id="divine"><small>浮空神殿　/　第二阶段</small><h3>真神的十八招</h3>
    <p class="lore">传言埃洛温的一切力量都来自冰雪。她手中的法杖与幻剑，风起时凝形，风息时便归于漫天飞雪。两件兵器都没有实体，玩家无法获得。</p>
    <p>血条降到第一枚金色刻度（460 生命），神格觉醒。<b>11 秒</b>的无敌过场中，法杖破碎，冰晶在掌中重新凝成幻剑，背后展开一对半透明晶翼。自此<b>整个雪原天色转暗，原版雪花随风横扫，雾气把露天战场的视距压到约 5 至 8 格</b>，直至她陨落。</p>
    <p>觉醒后她只持剑。你可以用弓迎击，记得站在殿心 42 格内，与殿心高差不超过 12 格。留意血条下的技能名与施法进度，听施法声并观察她的动作。七位首领都不会在地面画出攻击范围。剑雨、分身与连斩的每一轮都能再次命中。</p>
    <div class="moves featured">{"".join(cards[14:])}</div>
    <details><summary>凛冬真身　∕　其余十招与躲法</summary><div class="moves">{"".join(cards[:10])}</div></details>
    <p>降到第二枚金色刻度（230 生命）时，晶翼变色，永夜降临。雪神获得 5 秒抗性，出招更快，解锁四种新招式。</p>
    <details><summary>永夜　∕　四种追加攻击与躲法</summary><div class="moves night">{"".join(cards[10:14])}</div></details>
    <div class="samples">{"".join(photos)}</div>
    </div>'''

def labyrinth():
    wardens=table_rows('wardens.md',4)
    rewards=table_rows('wardens.md',3)
    halls=[]
    for i,((site,key,entity,reward,guard,altar,rite),(name,hp,tips,drop),(loot,effect,delay)) in enumerate(zip(domains,wardens,rewards,strict=True)):
        assert loot==drop==title(reward) and name==lang['entity.ice_world.'+entity]
        location=lang['structure.ice_world.'+site]
        terrain,approach,hazard,remedy=lands[site]
        scenes=[(site,location),(site+'_hall','连廊'),(site+'_arena',terrain),(entity+'_in','登场'),(entity,name),(entity+'_cast','战技'),(entity+'_out','陨落')]
        if site=='prism_nest':scenes.append(('cobweb','战后蛛网'))
        halls.append(f'''<section class="palace"><div class="folio">{album(entity,scenes)}{maze_maps(site)}</div>
        <div><small>0{i+4} &nbsp; ∕ &nbsp; {location} · {hp} 生命</small><h3>{name}</h3>
        <p class="approach"><b>{terrain}</b>　{approach}</p>
        <p class="rite"><b>{altar} · {lang['entity.ice_world.'+guard]}守卫</b>{rite}</p>
        <p>{tips}</p>
        <p class="hazard"><b>{title(hazard)}</b>　{remedy}</p>
        <div class="prize"><h4>{icon(reward)}{loot}<small>冷却 {delay}</small></h4><p>{effect}</p></div>
        {entry(key)}</div></section>''')
    return ''.join(halls)

biomes=[(lang['biome.ice_world.'+p.stem],read(p)) for p in sorted((data/'worldgen/biome').glob('*.json'))]
foods=['苹果 · 获得速度','甜浆果 · 刨出矿物','生鳕鱼 · 获得夜视','小麦 · 成年可挤奶','胡萝卜','甜浆果','生鳕鱼','生鲑鱼','骨头','小麦','小麦 · 可剪毛','蜜脾','小麦种子','生鲑鱼','鸡蛋','甜菜根']
foes=['扑咬与减速','黑暗法阵','抵御投射物并击飞','扑咬吸血','中毒与反伤','地面爆发与挖掘疲劳','长戟突刺与虚弱','散射与发光标记','突刺后回跳','钳击减速','漂浮与发光','短暂失明','吸血减速','蓄力法阵减速']
animals=['rime_stag','amber_marmot','lantern_owl','glacier_yak','snowshoe_hare','moon_fox','crown_penguin','snow_leopard','winter_wolf','musk_ox','cloud_ram','dawn_bear','aurora_crane','ice_seal','pine_marten','quartz_ibex']
monsters=['shard_hound','drift_wraith','basalt_keeper','shale_maw','fissure_beetle','slag_shaman','gilt_halberdier','vermilion_archer','mirror_blade','clockwork_crab','seraph_guard','lunar_moth','aurora_jelly','prism_oracle']
neutral={'glacier_yak','snow_leopard','winter_wolf','musk_ox','dawn_bear','quartz_ibex'}
entries=[(k,'中立' if k in neutral else '友好',v) for k,v in zip(animals,foods,strict=True)]
entries.extend((k,'敌对',v) for k,v in zip(monsters,foes,strict=True))
entries.extend(read(root/'tools/ecology_book.json'))
weights={}
for bio,biome in biomes:
    for category in ('creature','monster'):
        for item in biome['spawners'][category]:
            weights.setdefault(key_of(item['type']),{})[bio]=item['weight']
assert len(entries)==len(weights) and {k for k,_,_ in entries}==set(weights)
def hunt(key):
    table=data/'loot_tables/entities'/(key+'.json')
    if not table.is_file():return ''
    def meat(node):
        if isinstance(node,list):
            for entry in node:yield from meat(entry)
        if isinstance(node,dict):
            if node.get('type')=='minecraft:item':
                name=key_of(node['name'])
                if name.startswith(('frozen_','raw_')) or name in ('mutton','rabbit'):yield name
            for item in node.values():yield from meat(item)
    item=next(meat(read(table)),None)
    return ' · 雪原掉落'+title(item) if item else ''

def beasts():
    rows=[]
    for category in ('友好','中立','敌对'):
        for key,kind,note in entries:
            if kind!=category:continue
            locations=weights[key]
            place='、'.join(n for n,w in locations.items() if w==max(locations.values()))
            rows.append(f'<div class="animal" data-cat="{kind}" data-key="{key}" data-habitat="{",".join(locations)}"><b>{lang["entity.ice_world."+key]}<small>{kind}</small></b><span>{note.rstrip("。")}{hunt(key)}</span><em>{place}</em></div>')
    return ''.join(rows)
def gallery():
    art=root/'art'
    photos=[(art/(k+'.png'),name) for k,name in [('wildlife','原野生物'),('fauna','雪原动物'),('fiends','暗处的敌人')]]
    for scene,caption in [('friends','友好生物'),('neutral','中立生物'),('foes','敌对生物')]:
        src=shots/f'shot-{scene}.png'
        if src.is_file() or src.with_suffix(".webp").is_file():photos.append((src,caption+' · 实拍'))
        else:print('Missing wildlife group photo:',src)
    return ''.join('<figure>'+picture(p,name)+'<figcaption>'+name+'　↗</figcaption></figure>' for p,name in photos)
def techniques():
    samples=[('ice_blade','millennial_ice_sword'),('phoenix','phoenix_rod'),('tide','graviton_mace'),
        ('ember','ember_rapier'),('moon','moon_scythe'),('bell','winter_chime'),('axe','magma_axe'),('disc','solar_disc')]
    images=[]
    buttons=[]
    for scene,weapon in samples:
        if not any((shots/f'shot-{scene}.{fmt}').is_file() for fmt in ('png','webp')):
            print('Missing weapon photo:',scene)
            continue
        caption=title(weapon)
        info=lang['skill.ice_world.glacier'] if weapon=='millennial_ice_sword' else lang['item.ice_world.'+weapon+'.info']
        images.append(f'<figure>{capture(scene,caption)}<figcaption>{icon(weapon)}<b>{caption}</b><span>{info}</span></figcaption></figure>')
        buttons.append('<button'+(' class="on"' if not buttons else '')+'>'+caption+'</button>')
    if not images:return ''
    return '<div class="gallery techniques">'+''.join(images)+'<div class="controls">'+''.join(buttons)+'</div></div>'
blocks=''.join(f'<div>{icon(k.split(".")[-1])}{v}</div>' for k,v in lang.items() if k.startswith('block.ice_world.') and k.split('.')[-1] not in {'troll_ridge','wyrm_crust','knell_pillar','rose_briar','mirror_web'})
template=(root/'tools/guide.html').read_text(encoding='utf8')
keys={'INVENTORY':capture('inventory','雪原武库 · 旧有 58 件物品重绘'),
      'CROPS':capture('crops','四类植物的生长阶段'), 'ORE':capture('mines','矿石、深层矿和矿物块'),
      'OVEN':capture('furnace','燃料、解冻进度和出炉的生肉'), 'TIMBER':capture('timber','雾凇松木作'),
      'MEAT':capture('food','冻肉、生肉与熟肉'), 'CUTS':capture('cuts','其余生肉与熟肉'),
      'TOOLS':capture('tools','五种材料的原版式工具'), 'HARVEST':capture('harvest','林业、冻肉与矿产'),
      'BOW':capture('full','冰晶弓满弦法阵'),'HERO':uri(shots/'shot-divine.png'),'AUDIO':uri(root/'art/PolarLight.mp3','audio/mpeg'),'RECORDINGS':recordings(),
      'DIVINE':spells(),'LABYRINTH':labyrinth(),
      'COMPASS':entry(routes[0]),'BOSSES':''.join(palace(i,b) for i,b in enumerate(bosses)),
      'ARMOR':capture('armory','宫殿工坊护甲展示'),'BESTIARY':beasts(),'BLOCKS':blocks,
      'GALLERY':gallery(),'TECHNIQUES':techniques(),'SPECIES':str(len(entries)),
      'HABITATS':''.join(f'<option>{name}</option>' for name,_ in biomes),
      'NUMBLOCKS':str(blocks.count('<div>')),
      'SETS':''.join('<div>'+icon(k+'_helmet')+'<span>'+lang['armor.ice_world.'+k]+'</span></div>' for k in ['crag','sunsteel','boreal','ember','lunar']),
      'RECIPES':allrecipes,'COUNTER':str(len(recipes))}
for key,value in keys.items():template=template.replace('@@'+key+'@@',value)
assert '@@' not in template
output.write_text(template,encoding='utf8')

#!/usr/bin/env python3
"""Draws the pictures and writes the models, recipes, loot tables, tags and names of the pack's storage
(com.mintmachine.tweaks.storage). Run it after changing METALS; everything it writes lies in src/main/resources."""
import json, pathlib
from PIL import Image

ROOT = pathlib.Path(__file__).resolve().parent.parent / 'src/main/resources'
ID = 'mintmachine_tweaks'
A, D = ROOT / 'assets' / ID, ROOT / 'data' / ID

# Ramps: outline, dark, mid, light, shine
METALS = {
    'noctite': dict(title='Noctite', path='tech', source='netherite', mods=['create_riftborne'], ingot={'item': 'create_riftborne:noctite_ingot'},
                    multiplier='2,000,000', ramp=['#1b1a33', '#2f2a74', '#4660a0', '#6f9fc0', '#a5e0e6']),
    'martian_steel': dict(title='Martian Steel', path='tech', source='noctite', mods=['northstar'], ingot={'tag': 'c:ingots/martian_steel'},
                          multiplier='3,000,000', ramp=['#1a1d1b', '#39443c', '#5a6b5e', '#8a9c8c', '#c9d8c4']),
    'tungsten': dict(title='Tungsten', path='tech', source='martian_steel', mods=['northstar', 'createmetallurgy'], ingot={'tag': 'c:ingots/tungsten'},
                     multiplier='12,000,000,000', ramp=['#14141b', '#2c3040', '#4c5470', '#7b86a6', '#c6d2ea']),
    'shadow_steel': dict(title='Shadow Steel', path='tech', source='tungsten', mods=['create'], ingot={'tag': 'c:ingots/shadow_steel'},
                         multiplier=None, ramp=['#0b0719', '#221c34', '#43355e', '#7a5fa8', '#c9a6f5']),
    'witherite': dict(title='Witherite', path='boss', source='netherite', mods=['cataclysm'], ingot={'item': 'cataclysm:witherite_ingot'},
                      multiplier='2,000,000', ramp=['#1e2021', '#333c46', '#5c6575', '#8898a1', '#fb5a2a']),
    'cursium': dict(title='Cursium', path='boss', source='witherite', mods=['cataclysm'], ingot={'item': 'cataclysm:cursium_ingot'},
                    multiplier='3,000,000', ramp=['#0a372d', '#13584a', '#1a9e82', '#39d2b2', '#a6fff0']),
    'ignitium': dict(title='Ignitium', path='boss', source='cursium', mods=['cataclysm'], ingot={'item': 'cataclysm:ignitium_ingot'},
                     multiplier='12,000,000,000', ramp=['#320505', '#8b2501', '#d17800', '#fc9600', '#ffff84']),
    'awakened_supremium': dict(title='Awakened Supremium', path='magic', source='gaia', mods=['mysticalagriculture'],
                               ingot={'tag': 'c:ingots/awakened_supremium'}, multiplier=None, ramp=['#704100', '#a05d00', '#d37b00', '#ffa82e', '#fff0b0']),
}
# Storage of other mods that a step of ours, or ours to Elementium, starts from
SOURCES = {
    'netherite': dict(title='Netherite', mods=[], block='sophisticatedstorage:netherite_%s', backpack='sophisticatedbackpacks:netherite_backpack',
                      stack={'tag': f'{ID}:netherite_stack_upgrades'}, ramp=['#171415', '#2c2729', '#453d40', '#5f5659', '#837a7d']),
    'gaia': dict(title='Gaia', mods=['botania'], block='botania:gaia_%s', backpack='botania:gaia_backpack', stack=None,
                 ramp=['#141414', '#4a4a50', '#8a8a92', '#c4c4cc', '#ffffff']),
}
# Botania makes these metals' chests, barrels, tanks and backpacks; the limited barrels and shulker boxes are ours
BOTANIAS = {
    'elementium': dict(title='Elementium', path='magic', source='netherite', mods=['botania'], ingot={'tag': 'botania:elementium_ingots'},
                       ramp=['#3f0766', '#7a1892', '#c543a8', '#e084a5', '#f5c7c4']),
    'terrasteel': dict(title='Terrasteel', path='magic', source='elementium', mods=['botania'], ingot={'tag': 'botania:terrasteel_ingots'},
                       ramp=['#001e11', '#0c7227', '#2bb93b', '#6ae862', '#ccffb5']),
    'gaia': dict(title='Gaia', path='magic', source='terrasteel', mods=['botania'], ingot={'item': 'botania:gaia_ingot'}, ramp=SOURCES['gaia']['ramp']),
}
LIMITED = {1: 'I', 2: 'II', 3: 'III', 4: 'IV'}
STEEL = ['#3a3a3e', '#58585e', '#77777f', '#96969e', '#b9b9c1']


def write(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + '\n')


def rgba(c):
    return tuple(int(c[i:i + 2], 16) for i in (1, 3, 5)) + (255,)


def paint(img, rows, ramp, x=0, y=0, flip_x=False, flip_y=False):
    """Rows of digits 0-4 (the ramp); anything else is left as it is."""
    for j, row in enumerate(rows):
        for i, ch in enumerate(row):
            if ch.isdigit():
                px = x + (len(row) - 1 - i if flip_x else i)
                py = y + (len(rows) - 1 - j if flip_y else j)
                img.putpixel((px, py), rgba(ramp[int(ch)]))


def save(img, name):
    path = A / 'textures' / (name + '.png')
    path.parent.mkdir(parents=True, exist_ok=True)
    img.save(path)


# The trim's shape tells the path: a bracket, a ribbed plate or a leaf. The small ones are for the edge of a chest's lid
CORNERS = {
    'tech': (['34331', '4221.', '32...', '31...', '1....'], ['3431', '421.', '31..', '1...']),
    'boss': (['43321', '34210', '32410', '21140', '1000.'], ['4321', '3410', '2140', '100.']),
    'magic': (['13321', '34432', '3432.', '232..', '12...'], ['2331', '3432', '342.', '12..']),
}


def corners(img, x, y, w, h, which, ramp, shape):
    s = len(shape)
    for c in which:
        top, left = c[0] == 't', c[1] == 'l'
        paint(img, shape, ramp, x if left else x + w - s, y if top else y + h - s, not left, not top)


def barrel(metal, ramp, shapes):
    for face in ('side', 'top', 'bottom'):
        img = Image.new('RGBA', (16, 16))
        corners(img, 0, 0, 16, 16, ('tl', 'tr', 'bl', 'br'), ramp, shapes[0])
        save(img, f'block/{metal}_barrel_{face}')


def chest(metal, ramp, shapes):
    """The vanilla chest layout: a lid 5 high at the top, a base 10 high from row 19. Its picture stands on its head."""
    large, small = shapes
    # name: width, then for lid top / base bottom and each side (depth, front, depth, back) which vertical edges are outer edges
    halves = {'': (14, 'lr', ('lr', 'lr', 'lr', 'lr')), 'left_': (15, 'r', ('', 'r', 'lr', 'l')), 'right_': (15, 'l', ('lr', 'l', '', 'r'))}
    for name, (w, flat, sides) in halves.items():
        img = Image.new('RGBA', (64, 64))
        corners(img, 14 + w, 0, w, 14, [v + e for v in 'tb' for e in flat], ramp, large)
        corners(img, 14, 19, w, 14, [v + e for v in 'tb' for e in flat], ramp, large)
        x = 0
        for edges, width in zip(sides, (14, w, 14, w)):
            corners(img, x, 14, width, 5, ['b' + e for e in edges], ramp, small)
            corners(img, x, 33, width, 10, ['t' + e for e in edges], ramp, large)
            x += width
        # The lock: 2x4x1 on a single chest, half of it on each half of a double one
        lock = {'': ['.2332.', '134431', '123321', '123321', '012210'], 'left_': ['.23.', '.344', '.233', '.233', '.122'],
                'right_': ['.32.', '13.4', '12.3', '12.3', '01.2']}[name]
        paint(img, lock, ramp)
        save(img, f'entity/chest/{name}{metal}_tier')


def shulker_box(metal, ramp, shapes):
    """The vanilla shulker layout: a lid 12 high at the top, a base 8 high from row 28."""
    img = Image.new('RGBA', (64, 64))
    every, large = ('tl', 'tr', 'bl', 'br'), shapes[0]
    corners(img, 16, 0, 16, 16, every, ramp, large)
    corners(img, 32, 28, 16, 16, every, ramp, large)
    for x in (0, 16, 32, 48):
        corners(img, x, 16, 16, 12, ('tl', 'tr'), ramp, large)
        corners(img, x, 44, 16, 8, ('bl', 'br'), ramp, large)
    save(img, f'entity/shulker_box/{metal}_tier')


def clips(metal, ramp):
    """The metal parts of a backpack. The big area is the frame of a fitted tank or battery, plain steel on every backpack."""
    frame = ['x' * 11 + '.' + 'x' * 5, 'x' * 11 + '.' + 'x' * 8, 'x' * 11 + '.' + 'x' * 4, 'x' * 11 + '.' + 'x' * 2, 'x' * 11]
    frame += ['x' + '.' * 9 + 'x'] * 4 + ['x' * 11] * 5 + ['...' + 'x' * 8]
    solid = {(i, j) for j, row in enumerate(frame) for i, ch in enumerate(row) if ch == 'x'}
    img = Image.new('RGBA', (32, 32))
    for i, j in solid:
        edge = (i, j - 1) not in solid or (i - 1, j) not in solid
        far = (i, j + 1) not in solid or (i + 1, j) not in solid
        img.putpixel((i, j), rgba(STEEL[3 if edge and not far else 1 if far and not edge else 2]))
    paint(img, ['34', '23', '23', '12'], ramp, 0, 14)
    paint(img, ['32'], ramp, 16, 24)
    save(img, f'block/{metal}_clips')


def tier_upgrade(name, old, new):
    """Two chevrons of the new metal rising from a plate of the old one."""
    img = Image.new('RGBA', (16, 16))
    chevron = ['.......00.......', '......0440......', '.....043320.....', '....04322210....', '...0432002210...', '..043200002210..', '..03200..00210..', '...000....000...']
    paint(img, chevron, new, 0, 0)
    paint(img, chevron, new, 0, 4)
    paint(img, ['.00000000000000.', '0433333333333320', '0321111111111110', '.00000000000000.'], old, 0, 12)
    save(img, f'item/{name}')


def stack_upgrade(metal, ramp, shapes):
    """A dark tray in a frame of the metal, with a growing pile of bars."""
    img = Image.new('RGBA', (16, 16))
    paint(img, ['1' * 16] + ['1' + '0' * 14 + '1'] * 14 + ['1' * 16], ramp, 0, 0)
    corners(img, 0, 0, 16, 16, ('tl', 'tr', 'bl', 'br'), ramp, shapes[0])
    paint(img, ['......44......', '......22......', '....443333....', '....322221....', '..4433333333..', '..3222222221..', '44333333333333', '32222222222221'], ramp, 1, 4)
    save(img, f'item/{metal}_stack_upgrade')


SOPHISTICATED = [{'type': 'neoforge:mod_loaded', 'modid': mod} for mod in ('sophisticatedstorage', 'sophisticatedbackpacks')]


def craftable(*needs):
    """Conditions of a recipe: the Sophisticated mods, and of each list of mods at least one."""
    conditions = list(SOPHISTICATED)
    for mods in needs:
        choices = [{'type': 'neoforge:mod_loaded', 'modid': mod} for mod in mods]
        if choices:
            conditions.append(choices[0] if len(choices) == 1 else {'type': 'neoforge:or', 'values': choices})
    return conditions


def models(metal):
    tex = lambda part: f'{ID}:block/{metal}_{part}'
    trim = {'tier': {'textures': {'top': tex('barrel_top'), 'side': tex('barrel_side'), 'bottom': tex('barrel_bottom'), 'top_trim': tex('barrel_top')}}}
    write(A / f'models/block/{metal}_barrel.json', {'loader': 'sophisticatedstorage:barrel', 'parent': 'sophisticatedstorage:block/barrel',
                                                    'flat_top_model': f'{ID}:block/flat/{metal}_barrel', 'model_parts': trim})
    write(A / f'models/block/flat/{metal}_barrel.json', {'loader': 'sophisticatedstorage:barrel', 'parent': 'sophisticatedstorage:block/flat/barrel', 'model_parts': trim})
    turn = {'down': {'x': 180}, 'up': {}, 'north': {'x': 90}, 'east': {'x': 90, 'y': 90}, 'south': {'x': 90, 'y': 180}, 'west': {'x': 90, 'y': 270}}
    write(A / f'blockstates/{metal}_barrel.json', {'variants': {
        f'facing={facing},flat_top={str(flat).lower()}': {'model': f'{ID}:block/{"flat/" if flat else ""}{metal}_barrel', **angle}
        for flat in (False, True) for facing, angle in turn.items()}})
    write(A / f'models/item/{metal}_barrel.json', {'parent': f'{ID}:block/{metal}_barrel'})
    write(A / f'blockstates/{metal}_chest.json', {'variants': {'': {'model': 'sophisticatedstorage:block/chest'}}})
    write(A / f'models/item/{metal}_chest.json', {'parent': 'sophisticatedstorage:item/chest'})
    parts = []
    for form in ('single', 'bottom', 'middle', 'top'):
        write(A / f'models/block/{metal}_tank_{form}.json', {'parent': f'sophisticatedstorage:block/netherite_tank_{form}', 'textures': {
            'tier_side': tex('barrel_side'), 'tier_top': tex('barrel_top'), 'tier_bottom': tex('barrel_bottom')}})
        parts += [{'when': {'form': form, 'show_tier': 'true'}, 'apply': {'model': f'{ID}:block/{metal}_tank_{form}'}},
                  {'when': {'form': form, 'show_tier': 'false'}, 'apply': {'model': f'sophisticatedstorage:block/wood_tank_{form}'}},
                  {'when': {'form': form, 'packed': 'true'}, 'apply': {'model': f'sophisticatedstorage:block/tank_packed_{form}'}}]
    write(A / f'blockstates/{metal}_tank.json', {'multipart': parts})
    write(A / f'models/item/{metal}_tank.json', {'parent': f'{ID}:block/{metal}_tank_single'})
    write(A / f'models/block/{metal}_backpack.json', {'parent': 'sophisticatedbackpacks:block/backpack', 'textures': {'clips': tex('clips')}})
    write(A / f'models/item/{metal}_backpack.json', {'parent': f'{ID}:block/{metal}_backpack'})
    write(A / f'blockstates/{metal}_backpack.json', {'variants': {
        f'facing={f}': {'model': f'{ID}:block/{metal}_backpack', **({'y': y} if y else {})} for f, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270))}})


def box_models(metal, trims):
    """Limited barrels and the shulker box. trims names the mod whose barrel pictures the limited barrels wear."""
    tex = lambda face: f'{trims}:block/{metal}_barrel_{face}'
    trim = {'tier': {'textures': {'top': tex('top'), 'side': tex('side'), 'bottom': tex('bottom'), 'top_trim': tex('top')}}}
    tilt = {'no': {'x': 90}, 'down': {'x': 180}, 'up': {}}
    turn = {'east': {'y': 90}, 'north': {}, 'south': {'y': 180}, 'west': {'y': 270}}
    for kinds in LIMITED:
        name = f'limited_{metal}_barrel_{kinds}'
        write(A / f'models/block/{name}.json', {'loader': 'sophisticatedstorage:limited_barrel', 'parent': f'sophisticatedstorage:block/limited_barrel_{kinds}',
                                                'flat_top_model': f'{ID}:block/flat/{name}', 'model_parts': trim})
        write(A / f'models/block/flat/{name}.json', {'loader': 'sophisticatedstorage:limited_barrel',
                                                     'parent': f'sophisticatedstorage:block/flat/limited_barrel_{kinds}', 'model_parts': trim})
        write(A / f'blockstates/{name}.json', {'variants': {
            f'facing={facing},flat_top={str(flat).lower()},vertical_facing={vertical}': {'model': f'{ID}:block/{"flat/" if flat else ""}{name}', **x, **y}
            for flat in (False, True) for vertical, x in tilt.items() for facing, y in turn.items()}})
        write(A / f'models/item/{name}.json', {'parent': f'{ID}:block/{name}'})
    write(A / f'blockstates/{metal}_shulker_box.json', {'variants': {'': {'model': 'sophisticatedstorage:block/shulker_box'}}})
    write(A / f'models/item/{metal}_shulker_box.json', {'parent': 'sophisticatedstorage:item/shulker_box'})


def flat_item(name):
    write(A / f'models/item/{name}.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'{ID}:item/{name}'}})


def drop(name, functions):
    write(D / f'loot_table/blocks/{name}.json', {'neoforge:conditions': SOPHISTICATED, 'type': 'minecraft:block', 'pools': [
        {'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': f'{ID}:{name}'}], 'functions': functions}]})


KEEP_STORAGE = [{'function': 'minecraft:copy_name', 'source': 'block_entity'}, {'function': 'sophisticatedstorage:copy_storage_data'}]


def loot(metal):
    drop(f'{metal}_chest', KEEP_STORAGE)
    drop(f'{metal}_barrel', KEEP_STORAGE)
    drop(f'{metal}_backpack', [{'function': 'sophisticatedbackpacks:copy_backpack_data'}])
    # A tank drops itself by code, contents and all
    write(D / f'loot_table/blocks/{metal}_tank.json', {'neoforge:conditions': SOPHISTICATED, 'type': 'minecraft:block'})


def before(source):
    """The storage a step starts from: how to name its blocks, its backpack, its stack upgrade, and the mods it needs."""
    if source in SOURCES:
        return SOURCES[source]
    return dict(block=f'{ID}:{source}_%s', backpack=f'{ID}:{source}_backpack', stack={'item': f'{ID}:{source}_stack_upgrade'}, mods=[],
                title=METALS[source]['title'], ramp=METALS[source]['ramp'])


def recipes(source, metal, m, result, upgrade):
    """The recipes from one step to the next. result names what they make: a block of ours or Botania's."""
    src, ingot, conditions = before(source), m['ingot'], craftable(m['mods'], before(source)['mods'])
    ring, cross = ['III', 'ISI', 'III'], [' I ', 'ISI', ' I ']

    def around(name, kind, pattern, middle, made):
        write(D / f'recipe/storage/{name}.json', {'neoforge:conditions': conditions, 'type': kind, 'category': 'misc', 'pattern': pattern,
                                                  'key': {'I': ingot, 'S': middle}, 'result': {'id': made, 'count': 1}})
    for kind, pattern in (('chest', ring), ('barrel', ring), ('tank', cross)):
        around(f'{metal}_{kind}', 'sophisticatedstorage:storage_tier_upgrade', pattern, {'item': src['block'] % kind}, result % kind)
    around(f'{metal}_backpack', 'sophisticatedbackpacks:backpack_upgrade', cross, {'item': src['backpack']}, result % 'backpack')
    around(upgrade, 'minecraft:crafting_shaped', ring, {'item': 'minecraft:lever'}, f'{ID}:{upgrade}')
    # A packed double chest is worth two chests; two rings of ingots do not fit one crafting grid, so it takes two upgrade items
    item = {'item': f'{ID}:{upgrade}'}
    write(D / f'recipe/storage/double_{metal}_chest.json', {
        'neoforge:conditions': conditions, 'type': 'sophisticatedstorage:double_chest_tier_upgrade_shapeless', 'category': 'misc',
        'ingredients': [{'item': src['block'] % 'chest'}, item, item], 'result': {'id': result % 'chest', 'count': 1}})
    if m.get('multiplier', True):
        around(f'{metal}_stack_upgrade', 'minecraft:crafting_shaped', ring, src['stack'], result % 'stack_upgrade')


def boxes(metal):
    return [f'limited_{metal}_barrel_{kinds}' for kinds in LIMITED] + [f'{metal}_shulker_box']


def box_recipes(metal, m):
    """Limited barrels and shulker boxes from the step before, and a shulker box from a chest and two shells."""
    owner = 'sophisticatedstorage' if m['source'] == 'netherite' else ID
    for name, old in zip(boxes(metal), boxes(m['source'])):
        write(D / f'recipe/storage/{name}.json', {
            'neoforge:conditions': craftable(m['mods']), 'type': 'sophisticatedstorage:storage_tier_upgrade', 'category': 'misc', 'pattern': ['III', 'ISI', 'III'],
            'key': {'I': m['ingot'], 'S': {'item': f'{owner}:{old}'}}, 'result': {'id': f'{ID}:{name}', 'count': 1}})
    chest = f'{"botania" if metal in BOTANIAS else ID}:{metal}_chest'
    write(D / f'recipe/storage/{metal}_shulker_box_from_chest.json', {
        'neoforge:conditions': craftable(m['mods']), 'type': 'sophisticatedstorage:shulker_box_from_chest', 'category': 'misc', 'pattern': ['S', 'C', 'S'],
        'key': {'C': {'item': chest}, 'S': {'item': 'minecraft:shulker_shell'}}, 'result': {'id': f'{ID}:{metal}_shulker_box', 'count': 1}})


def shadow_steel():
    """Create only has Shadow Steel in creative; the pack makes it from the other metals of its path."""
    write(D / 'recipe/storage/shadow_steel.json', {
        'neoforge:conditions': [{'type': 'neoforge:mod_loaded', 'modid': mod} for mod in ('create', 'create_riftborne', 'createmetallurgy')],
        'type': 'create:mixing', 'heat_requirement': 'superheated',
        'ingredients': [{'tag': 'c:ingots/tungsten'}, {'item': 'create_riftborne:noctite_ingot'}, {'tag': 'c:ingots/obdurium'},
                        {'type': 'neoforge:single', 'fluid': 'create_riftborne:stabilized_phase_fluid', 'amount': 250}],
        'results': [{'id': 'create:shadow_steel'}]})


def tag(path, values):
    """Adds to a tag file; what other parts of the mod put there stays."""
    path = ROOT / 'data' / path
    kept = json.loads(path.read_text())['values'] if path.exists() else []
    write(path, {'values': [v for v in kept if not ours(v)] + values})


def ours(entry):
    name = entry['id'] if isinstance(entry, dict) else entry
    return any(name.startswith((f'{ID}:{metal}_', f'{ID}:limited_{metal}_')) for metal in {**METALS, **BOTANIAS})


def add_names(names):
    """Puts our names at the end of the language file; the others stay as they are."""
    path = A / 'lang/en_us.json'
    lang = {key: text for key, text in json.loads(path.read_text()).items() if key not in names}
    path.write_text(json.dumps({**lang, **names}, indent=2, ensure_ascii=False) + '\n')


def main():
    message, metal_name = f'message.{ID}.storage.', f'{ID}.storage.metal.'
    names = {f'itemGroup.{ID}.storage': 'Mint & Machine Storage',
             f'item.{ID}.storage_tier_upgrade.tooltip': 'Use on placed %s storage to make it %s. A double chest takes two',
             message + 'wrong_step': 'This only works on %s storage',
             message + 'needs_two': 'A double chest takes two of these',
             message + 'busy': 'Close or unpack it first',
             message + 'linked': 'Linked storage is upgraded at its main block',
             metal_name + 'elementium': 'Elementium', metal_name + 'terrasteel': 'Terrasteel'}
    for name, s in SOURCES.items():
        names[metal_name + name] = s['title']

    def upgrade_item(source, metal, m):
        name = f'{source}_to_{metal}_tier_upgrade'
        tier_upgrade(name, before(source)['ramp'], m['ramp'])
        flat_item(name)
        names[f'item.{ID}.{name}'] = f'{before(source)["title"]} to {m["title"]} Tier Upgrade'
        return name

    for metal, m in METALS.items():
        shapes, t = CORNERS[m['path']], m['title']
        barrel(metal, m['ramp'], shapes); chest(metal, m['ramp'], shapes); clips(metal, m['ramp'])
        models(metal); loot(metal)
        recipes(m['source'], metal, m, f'{ID}:{metal}_%s', upgrade_item(m['source'], metal, m))
        names.update({metal_name + metal: t,
                      f'block.{ID}.{metal}_chest': f'%s%s{t} Chest', f'block.{ID}.{metal}_barrel': f'%s%s{t} Barrel', f'block.{ID}.{metal}_tank': f'{t} Tank',
                      f'block.{ID}.{metal}_backpack': f'{t} Backpack', f'item.{ID}.{metal}_backpack': f'{t} Backpack'})
        if m['multiplier']:
            stack_upgrade(metal, m['ramp'], shapes)
            flat_item(f'{metal}_stack_upgrade')
            names[f'item.{ID}.{metal}_stack_upgrade'] = f'{t} Stack Upgrade'
            names[f'item.{ID}.{metal}_stack_upgrade.tooltip'] = f'Multiplies the number of stacks that can fit in a slot by {m["multiplier"]}'
    # Botania's Elementium straight from netherite
    elementium = BOTANIAS['elementium']
    recipes('netherite', 'elementium', elementium, 'botania:elementium_%s', upgrade_item('netherite', 'elementium', elementium))
    for metal, m in {**METALS, **BOTANIAS}.items():
        t = m['title']
        shulker_box(metal, m['ramp'], CORNERS[m['path']])
        box_models(metal, 'botania' if metal in BOTANIAS else ID)
        box_recipes(metal, m)
        for name in boxes(metal):
            drop(name, KEEP_STORAGE)
        names.update({f'block.{ID}.limited_{metal}_barrel_{kinds}': f'Limited %s%s{t} Barrel {roman}' for kinds, roman in LIMITED.items()})
        names.update({f'{sort}.{ID}.{metal}_shulker_box': f'{t} Shulker Box' for sort in ('block', 'item')})
    # Manasteel is easier to get than netherite, so it is no step: nothing makes its storage any more. What players
    # have stays, and still goes on to Elementium
    write(D / 'mintmachine_tweaks/recipe_edits/storage_without_manasteel.json', {
        'required_mods': ['sophisticatedstorage', 'sophisticatedbackpacks', 'botania'],
        'remove': [{'id': f'botania:sophisticated/{name}'} for name in (
            'manasteel_chest', 'double_manasteel_chest', 'manasteel_barrel', 'manasteel_tank', 'manasteel_backpack', 'manasteel_stack_upgrade',
            'netherite_to_manasteel_tier_upgrade', 'manasteel_to_elementium_tier_upgrade')]})
    # Botania's own recipes take a packed double chest a step up for 2 ingots; a single chest costs 8. Two upgrade items, as for ours
    write(D / 'mintmachine_tweaks/recipe_edits/storage_double_chests.json', {
        'required_mods': ['sophisticatedstorage', 'sophisticatedbackpacks', 'botania'],
        'remove': [{'id': f'botania:sophisticated/double_{metal}_chest'} for metal in BOTANIAS]})
    for old, metal, item, name in (('manasteel', 'elementium', f'{ID}:netherite_to_elementium_tier_upgrade', 'double_elementium_chest_from_manasteel'),
                                   ('elementium', 'terrasteel', 'botania:elementium_to_terrasteel_tier_upgrade', 'double_terrasteel_chest'),
                                   ('terrasteel', 'gaia', 'botania:terrasteel_to_gaia_tier_upgrade', 'double_gaia_chest')):
        write(D / f'recipe/storage/{name}.json', {
            'neoforge:conditions': craftable(['botania']), 'type': 'sophisticatedstorage:double_chest_tier_upgrade_shapeless', 'category': 'misc',
            'ingredients': [{'item': f'botania:{old}_chest'}, {'item': item}, {'item': item}], 'result': {'id': f'botania:{metal}_chest', 'count': 1}})
    shadow_steel()
    add_names(names)

    every = lambda *kinds: [{'id': f'{ID}:{metal}_{kind}', 'required': False} for metal in METALS for kind in kinds
                            if kind != 'stack_upgrade' or METALS[metal]['multiplier']]
    barrels = [{'id': f'{ID}:{name}', 'required': False} for metal in {**METALS, **BOTANIAS} for name in boxes(metal) if name.startswith('limited')]
    shulkers = [{'id': f'{ID}:{metal}_shulker_box', 'required': False} for metal in {**METALS, **BOTANIAS}]
    for reg in ('block', 'item'):
        tag(f'c/tags/{reg}/chests.json', every('chest')); tag(f'c/tags/{reg}/barrels.json', every('barrel'))
    tag('minecraft/tags/block/mineable/axe.json', every('chest', 'barrel') + barrels)
    tag('minecraft/tags/block/mineable/pickaxe.json', every('tank') + shulkers)
    tag('minecraft/tags/block/guarded_by_piglins.json', every('chest', 'barrel') + barrels + shulkers)
    tag('sophisticatedstorage/tags/item/all_storage.json', every('chest', 'barrel', 'tank') + barrels + shulkers)
    tag('carryon/tags/block/block_blacklist.json', every('backpack'))
    for mod in ('sophisticatedstorage', 'sophisticatedbackpacks'):
        tag(f'{mod}/tags/item/upgrade.json', every('stack_upgrade'))
    for mod in ('curios', 'accessories'):
        tag(f'{mod}/tags/item/back.json', every('backpack'))
    write(ROOT / 'data' / ID / 'tags/item/netherite_stack_upgrades.json', {'values': [
        {'id': 'sophisticatedstorage:stack_upgrade_tier_5', 'required': False}, {'id': 'sophisticatedbackpacks:stack_upgrade_tier_4', 'required': False}]})


main()

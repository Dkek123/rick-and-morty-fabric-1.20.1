"""Generate original pixel-art textures for the Rick & Morty-inspired Fabric mod."""
from pathlib import Path
from PIL import Image, ImageDraw
import math

ROOT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/rick_and_morty/textures"
(ROOT / "item").mkdir(parents=True, exist_ok=True)
(ROOT / "block").mkdir(parents=True, exist_ok=True)
(ROOT / "entity").mkdir(parents=True, exist_ok=True)

# Palette
OUTLINE = (24, 31, 45, 255)
WHITE = (230, 239, 239, 255)
LIGHT = (255, 255, 247, 255)
MID = (158, 177, 185, 255)
DARK = (69, 84, 100, 255)
GREEN = (83, 255, 69, 255)
GREEN_DARK = (29, 151, 66, 255)
CYAN = (53, 222, 255, 255)
BLUE = (47, 150, 214, 255)


def new_sprite():
    return Image.new("RGBA", (32, 32), (0, 0, 0, 0))


def draw_portal_gun(frame: int) -> Image.Image:
    im = new_sprite(); d = ImageDraw.Draw(im)
    pulse = [(64, 230, 75, 255), (112, 255, 89, 255), (40, 192, 90, 255)][frame % 3]
    # Grip and rear housing
    d.polygon([(19, 18), (26, 19), (25, 28), (21, 30), (17, 27), (18, 21)], fill=OUTLINE)
    d.polygon([(20, 19), (24, 20), (23, 27), (21, 28), (19, 26)], fill=(185, 197, 200, 255))
    d.line((21, 21, 21, 26), fill=(240, 244, 235, 255), width=1)
    # Main gun body: stepped white sci-fi casing
    d.rectangle((4, 11, 25, 22), fill=OUTLINE)
    d.rectangle((5, 12, 24, 21), fill=WHITE)
    d.rectangle((7, 13, 23, 14), fill=LIGHT)
    d.rectangle((7, 19, 22, 20), fill=(122, 141, 153, 255))
    d.rectangle((3, 14, 6, 19), fill=(83, 101, 117, 255))
    d.rectangle((4, 15, 5, 18), fill=(196, 209, 211, 255))
    # Top green portal capsule
    d.rectangle((15, 5, 22, 13), fill=OUTLINE)
    d.rectangle((16, 5, 21, 12), fill=(29, 128, 83, 255))
    d.rectangle((17, 4, 20, 10), fill=pulse)
    d.rectangle((17, 5, 18, 8), fill=(205, 255, 170, 255))
    d.point((19, 4), fill=(220, 255, 190, 255))
    d.rectangle((17, 11, 20, 12), fill=GREEN_DARK)
    # Three iconic green status lights
    for i, x in enumerate((8, 12, 16)):
        d.rectangle((x-1, 15, x+1, 18), fill=OUTLINE)
        d.rectangle((x-1, 15, x, 17), fill=pulse if i == 0 else GREEN)
        d.point((x-1, 15), fill=(226, 255, 205, 255))
    # Small red status window and details
    d.rectangle((21, 15, 23, 17), fill=(87, 40, 48, 255))
    d.rectangle((21, 15, 22, 16), fill=(244, 88, 82, 255))
    d.line((7, 12, 12, 12), fill=(128, 145, 153, 255))
    d.point((24, 20), fill=LIGHT)
    return im

# Animated item texture: 3 frames, each 32x32.
frames = [draw_portal_gun(i) for i in range(3)]
portal_item = Image.new("RGBA", (32, 32 * len(frames)), (0, 0, 0, 0))
for i, frame in enumerate(frames): portal_item.paste(frame, (0, i * 32))
portal_item.save(ROOT / "item/portal_gun.png")
(ROOT / "item/portal_gun.png.mcmeta").write_text('''{"animation":{"frametime":5,"interpolate":true,"frames":[0,1,2]}}''', encoding="utf-8")

# Freeze ray: long metallic body with a glowing cryo emitter.
im = new_sprite(); d = ImageDraw.Draw(im)
d.polygon([(2, 10), (23, 7), (29, 11), (27, 18), (11, 20), (7, 17), (2, 17)], fill=OUTLINE)
d.polygon([(3, 11), (22, 9), (27, 12), (25, 16), (10, 18), (5, 16)], fill=(109, 141, 161, 255))
d.polygon([(5, 11), (21, 9), (25, 11), (22, 13), (6, 15)], fill=(206, 225, 233, 255))
d.rectangle((20, 10, 27, 15), fill=(47, 93, 120, 255))
d.rectangle((24, 10, 29, 15), fill=CYAN)
d.rectangle((26, 11, 29, 14), fill=(210, 255, 255, 255))
d.rectangle((12, 17, 17, 25), fill=OUTLINE)
d.polygon([(12, 17), (17, 16), (19, 23), (16, 28), (12, 26)], fill=(59, 83, 103, 255))
d.line((13, 18, 16, 24), fill=(173, 205, 216, 255), width=1)
d.rectangle((8, 12, 12, 15), fill=(19, 57, 78, 255))
d.rectangle((9, 12, 11, 14), fill=(63, 227, 255, 255))
d.point((9, 12), fill=(235, 255, 255, 255))
d.line((5, 16, 22, 14), fill=(39, 68, 84, 255), width=1)
d.rectangle((17, 11, 19, 13), fill=(50, 227, 255, 255))
im.save(ROOT / "item/freeze_ray.png")

# Mega seed: rare, faceted green-gold seed.
im = new_sprite(); d = ImageDraw.Draw(im)
d.polygon([(16, 2), (23, 7), (28, 15), (24, 25), (16, 30), (7, 24), (4, 15), (9, 6)], fill=OUTLINE)
d.polygon([(16, 4), (22, 8), (25, 15), (22, 23), (16, 27), (9, 22), (7, 15), (11, 8)], fill=(58, 173, 63, 255))
d.polygon([(16, 5), (21, 9), (17, 15), (10, 13), (12, 8)], fill=(183, 255, 96, 255))
d.polygon([(17, 15), (25, 15), (22, 23), (16, 27), (15, 19)], fill=(31, 110, 67, 255))
d.polygon([(10, 14), (16, 16), (15, 25), (9, 21), (7, 16)], fill=(113, 226, 71, 255))
d.line((13, 7, 17, 10, 18, 14), fill=(238, 255, 152, 255), width=2)
for p in [(6, 10), (25, 8), (27, 19), (9, 25), (19, 4)]: d.point(p, fill=(231, 255, 124, 255))
im.save(ROOT / "item/mega_seed.png")

# Portal fluid vial.
im = new_sprite(); d = ImageDraw.Draw(im)
d.rectangle((12, 3, 19, 7), fill=OUTLINE); d.rectangle((13, 3, 18, 6), fill=(205, 219, 224, 255))
d.polygon([(11, 7), (20, 7), (22, 12), (24, 25), (21, 29), (9, 29), (6, 25), (8, 12)], fill=OUTLINE)
d.polygon([(12, 8), (19, 8), (21, 13), (22, 24), (20, 27), (10, 27), (8, 24), (10, 13)], fill=(175, 207, 211, 255))
d.polygon([(10, 16), (21, 14), (22, 24), (20, 27), (10, 27), (8, 24)], fill=(37, 198, 83, 255))
d.polygon([(11, 18), (15, 16), (14, 25), (10, 24)], fill=(157, 255, 116, 255))
d.line((11, 10, 9, 16, 10, 22), fill=(248, 255, 255, 255), width=2)
d.point((18, 18), fill=(208, 255, 184, 255)); d.point((17, 22), fill=(206, 255, 190, 255))
im.save(ROOT / "item/portal_fluid.png")

# Plumbus: pink alien household device with a stalk and soft lobes.
im = new_sprite(); d = ImageDraw.Draw(im)
d.polygon([(14, 3), (18, 7), (24, 6), (27, 11), (24, 16), (28, 20), (22, 26), (14, 29), (7, 25), (5, 18), (8, 12), (7, 7)], fill=OUTLINE)
d.polygon([(14, 5), (18, 8), (23, 8), (25, 12), (22, 17), (25, 20), (21, 24), (14, 27), (9, 23), (7, 18), (10, 12), (9, 8)], fill=(225, 107, 168, 255))
d.polygon([(14, 6), (17, 9), (13, 15), (9, 14), (10, 9)], fill=(255, 190, 210, 255))
d.polygon([(17, 13), (23, 11), (22, 17), (18, 20), (14, 17)], fill=(171, 63, 137, 255))
d.ellipse((12, 15, 19, 22), fill=(255, 204, 110, 255), outline=OUTLINE)
d.ellipse((14, 17, 17, 20), fill=(255, 242, 165, 255))
d.line((15, 2, 18, 0, 21, 3), fill=(215, 237, 223, 255), width=2)
d.polygon([(8, 20), (4, 23), (9, 25)], fill=(239, 162, 191, 255))
d.polygon([(23, 20), (29, 23), (22, 26)], fill=(194, 74, 151, 255))
d.point((10, 11), fill=(255, 229, 232, 255))
im.save(ROOT / "item/plumbus.png")

# Interdimensional Cable remote.
im = new_sprite(); d = ImageDraw.Draw(im)
d.rounded_rectangle((7, 1, 25, 30), radius=3, fill=OUTLINE)
d.rounded_rectangle((9, 3, 23, 28), radius=2, fill=(48, 55, 74, 255))
d.rectangle((11, 5, 21, 11), fill=(15, 24, 43, 255))
d.rectangle((12, 6, 20, 10), fill=(82, 225, 205, 255))
d.line((13, 8, 16, 7, 19, 9), fill=(234, 255, 235, 255), width=1)
for x,y,c in [(12,15,(255,83,94,255)),(17,14,(101,255,124,255)),(12,21,(254,203,75,255)),(18,21,(109,142,255,255)),(15,26,(238,240,240,255))]:
    d.ellipse((x-2,y-2,x+2,y+2), fill=OUTLINE)
    d.ellipse((x-1,y-1,x+1,y+1), fill=c)
d.line((8, 3, 7, 9), fill=(167, 193, 205, 255), width=1)
im.save(ROOT / "item/cable_remote.png")

# Meeseeks Box: separate front/side/top textures for the cube model.
def box_face(which: str) -> Image.Image:
    im = Image.new("RGBA", (32, 32), (0,0,0,0)); d=ImageDraw.Draw(im)
    if which == "front":
        d.rectangle((0,0,31,31), fill=(27,44,65,255))
        d.rectangle((2,2,29,29), fill=(57,99,128,255))
        d.rectangle((4,4,27,27), fill=(18,34,53,255))
        d.rectangle((6,6,25,24), fill=(29,65,88,255))
        # glowing instruction display
        d.rectangle((8,7,23,17), fill=(7,24,34,255))
        d.rectangle((9,8,22,16), fill=(54,203,211,255))
        d.rectangle((10,9,21,10), fill=(193,255,244,255))
        d.line((10,13,13,12,16,14,20,11), fill=(20,96,120,255), width=2)
        d.rectangle((11,19,20,25), fill=(155,42,52,255))
        d.ellipse((12,19,19,25), fill=(244,82,91,255), outline=OUTLINE)
        d.ellipse((14,20,17,22), fill=(255,197,174,255))
        d.point((5,5), fill=(187,234,248,255)); d.point((26,5), fill=(187,234,248,255))
        d.line((4,28,27,28), fill=(103,180,201,255))
    elif which == "top":
        d.rectangle((0,0,31,31), fill=(25,42,64,255))
        d.rectangle((3,3,28,28), fill=(79,127,154,255))
        d.rectangle((6,6,25,25), fill=(23,49,71,255))
        d.ellipse((8,7,24,23), fill=OUTLINE)
        d.ellipse((10,8,22,21), fill=(211,55,66,255))
        d.ellipse((12,9,20,16), fill=(255,119,108,255))
        d.ellipse((13,10,17,13), fill=(255,224,204,255))
        d.rectangle((12,24,20,26), fill=(86,212,214,255))
    elif which == "bottom":
        d.rectangle((0,0,31,31), fill=(23,35,51,255))
        d.rectangle((3,3,28,28), fill=(75,94,111,255))
        d.rectangle((6,6,25,25), fill=(41,56,71,255))
        for x in (9,16,23): d.rectangle((x-1,10,x+1,22), fill=(21,27,37,255))
        d.line((7,7,24,7), fill=(146,171,184,255))
    else:
        d.rectangle((0,0,31,31), fill=(24,40,61,255))
        d.rectangle((2,2,29,29), fill=(65,113,144,255))
        d.rectangle((5,5,26,26), fill=(33,69,96,255))
        d.line((7,7,24,7), fill=(165,210,220,255), width=1)
        d.line((7,24,24,24), fill=(15,34,55,255), width=2)
        d.rectangle((11,11,20,20), fill=(14,28,46,255))
        d.rectangle((13,13,18,18), fill=(74,202,209,255))
        d.point((14,14), fill=(226,255,247,255))
    return im

for side in ("front", "top", "bottom"):
    box_face(side).save(ROOT / f"block/meeseeks_box_{side}.png")
box_face("side").save(ROOT / "block/meeseeks_box_side.png")

# Classic biped 64x64 skin, laid out on the standard Minecraft player UV map.
skin = Image.new("RGBA", (64,64), (0,0,0,0)); d=ImageDraw.Draw(skin)
base=(72,194,228,255); hi=(134,226,245,255); shadow=(38,139,190,255); deep=(17,62,86,255)

def rect(box, fill): d.rectangle(box, fill=fill)
# Head base faces: front, back, left, right, top, bottom.
rect((8,8,15,15), base); rect((24,8,31,15), shadow)
rect((0,8,7,15), (57,166,210,255)); rect((16,8,23,15), (84,204,233,255))
rect((8,0,15,7), hi); rect((16,0,23,7), shadow)
# subtle head shading
for x in range(8,16):
    d.line((x,8,x,15), fill=base if x<14 else (65,182,218,255))
rect((8,8,8,14), hi); rect((15,9,15,15), shadow)
# face on front (8..15, 8..15): brow, two black eyes, tiny glints, curved smile
# eyebrows
for x in (9,13): d.line((x,9,x+1,9), fill=deep)
# Large expressive black eyes and a clear open smile.
d.rectangle((9,10,10,12), fill=(12,28,39,255))
d.rectangle((13,10,14,12), fill=(12,28,39,255))
d.point((9,10), fill=(255,255,255,255)); d.point((13,10), fill=(255,255,255,255))
d.rectangle((10,13,14,14), fill=(12,42,56,255))
d.line((11,13,13,13), fill=(238,255,238,255), width=1)
d.point((8,13), fill=(97,231,246,255)); d.point((15,13), fill=(51,149,204,255))
# Head overlay: subtle soft blue crown highlight; leave alpha transparent at face front.
rect((40,8,47,15), (0,0,0,0))
# Torso base UV: front (20..27,20..31), back (32..39,20..31), sides.
rect((20,20,27,31), base); rect((32,20,39,31), shadow)
rect((16,20,19,31), shadow); rect((28,20,31,31), (59,175,213,255))
rect((20,16,27,19), hi); rect((28,16,35,19), shadow)
# highlight streak and narrow torso shading
for y in range(21,31):
    d.point((21,y), fill=hi if y<28 else base)
    d.point((26,y), fill=shadow)
# Right arm standard UV
for box,color in [((44,20,47,31),base),((52,20,55,31),shadow),((40,20,43,31),shadow),((48,20,51,31),(61,177,214,255)),((44,16,47,19),hi),((48,16,51,19),shadow)]: rect(box,color)
for y in range(21,31): d.point((44,y), fill=hi if y<27 else base)
# Right leg standard UV
for box,color in [((4,20,7,31),base),((12,20,15,31),shadow),((0,20,3,31),shadow),((8,20,11,31),(60,177,213,255)),((4,16,7,19),hi),((8,16,11,19),shadow)]: rect(box,color)
# Left arm/leg lower UVs are used for the second limbs in the standard 64x64 skin.
for box,color in [((36,52,39,63),base),((44,52,47,63),shadow),((32,52,35,63),shadow),((40,52,43,63),(62,178,214,255)),((36,48,39,51),hi),((40,48,43,51),shadow),
                  ((20,52,23,63),base),((28,52,31,63),shadow),((16,52,19,63),shadow),((24,52,27,63),(62,178,214,255)),((20,48,23,51),hi),((24,48,27,51),shadow)]: rect(box,color)
# Accent shading on limbs
for y in range(53,63):
    d.point((36,y), fill=hi if y<60 else base)
    d.point((20,y), fill=hi if y<60 else base)
# No clothing, gloves or shoes: the character is blue all over.
skin.save(ROOT / "entity/meeseeks.png")

# Animated vertical portal: 8 frames, translucent interior and vivid green/cyan rim.
W=64; H=64; frame_images=[]
for frame in range(8):
    im=Image.new("RGBA",(W,H),(0,0,0,0)); px=im.load()
    phase=frame*math.pi/4
    for y in range(H):
        for x in range(W):
            nx=(x-31.5)/21.5; ny=(y-31.5)/27.0
            r=math.sqrt(nx*nx+ny*ny)
            if r>1.17: continue
            angle=math.atan2(ny,nx)
            if 0.90 <= r <= 1.10:
                glow=max(0.0,1.0-abs(r-1.0)/0.10)
                band=(math.sin(angle*5+phase)+1)/2
                if band>0.67: color=(150,255,103,int(220*glow))
                else: color=(44,225,172,int(235*glow))
                if r<0.94: color=(28,95,85,int(180*glow))
                px[x,y]=color
            elif r<0.90:
                swirl=math.sin(angle*3 - r*18 + phase*1.6)
                wave=math.sin(r*24 + angle*4 - phase)
                alpha=int(75 + 45*(swirl+1)/2)
                if wave>0.25: color=(24,111,91,alpha)
                else: color=(10,43,59,int(alpha*0.82))
                if r>0.78: color=(70,232,146,int(alpha+35))
                px[x,y]=color
            elif r<=1.17:
                a=int(100*(1-(r-1.10)/0.07))
                px[x,y]=(61,255,118,a)
    d=ImageDraw.Draw(im)
    # Inner energy filaments move between animation frames.
    for i in range(5):
        a=phase+i*math.tau/5
        cx=31.5+math.cos(a)*11
        cy=31.5+math.sin(a)*16
        d.ellipse((int(cx-1),int(cy-2),int(cx+1),int(cy+2)), fill=(180,255,188,190))
    frame_images.append(im)
portal=Image.new("RGBA",(W,H*len(frame_images)),(0,0,0,0))
for i,frame in enumerate(frame_images): portal.paste(frame,(0,i*H))
portal.save(ROOT/"entity/portal_gate.png")
(ROOT/"entity/portal_gate.png.mcmeta").write_text('''{"animation":{"frametime":3,"interpolate":true,"frames":[0,1,2,3,4,5,6,7]}}''',encoding="utf-8")
print("Generated item, block and animated entity textures under", ROOT)

# Butter Robot: an original tiny robot icon and a standard 64x64 biped skin.
# The metal chassis, dark display face and butter-yellow joints keep it readable in-game.
bot = new_sprite(); d = ImageDraw.Draw(bot)
# antenna
# head
d.rectangle((8, 4, 23, 18), fill=OUTLINE)
d.rectangle((9, 5, 22, 17), fill=(163, 183, 190, 255))
d.rectangle((11, 7, 20, 15), fill=(17, 26, 40, 255))
d.rectangle((12, 9, 13, 12), fill=(75, 224, 240, 255))
d.rectangle((18, 9, 19, 12), fill=(75, 224, 240, 255))
d.point((12, 9), fill=(238, 255, 255, 255)); d.point((18, 9), fill=(238, 255, 255, 255))
d.line((14, 14, 17, 14), fill=(238, 197, 107, 255), width=1)
d.rectangle((14, 1, 17, 4), fill=OUTLINE); d.rectangle((15, 0, 16, 2), fill=(255, 205, 80, 255))
# neck, torso, chest panel
d.rectangle((13, 18, 18, 21), fill=(104, 119, 131, 255))
d.rectangle((7, 20, 24, 28), fill=OUTLINE)
d.rectangle((8, 21, 23, 27), fill=(123, 145, 157, 255))
d.rectangle((11, 22, 20, 26), fill=(36, 54, 68, 255))
d.rectangle((12, 23, 19, 25), fill=(75, 208, 219, 255))
d.point((13, 23), fill=(227, 255, 251, 255))
# arms and articulated legs
d.line((8, 22, 4, 25, 5, 29), fill=OUTLINE, width=4)
d.line((23, 22, 27, 25, 26, 29), fill=OUTLINE, width=4)
d.line((8, 22, 4, 25, 5, 28), fill=(169, 187, 193, 255), width=2)
d.line((23, 22, 27, 25, 26, 28), fill=(169, 187, 193, 255), width=2)
d.rectangle((12, 28, 14, 30), fill=OUTLINE); d.rectangle((18, 28, 20, 30), fill=OUTLINE)
d.rectangle((11, 30, 15, 31), fill=(85, 104, 119, 255)); d.rectangle((17, 30, 21, 31), fill=(85, 104, 119, 255))
d.point((4, 29), fill=(255, 211, 92, 255)); d.point((26, 29), fill=(255, 211, 92, 255))
bot.save(ROOT / "item/butter_robot.png")

butter = new_sprite(); d = ImageDraw.Draw(butter)
d.polygon([(3, 10), (23, 7), (29, 13), (26, 24), (7, 27), (2, 20)], fill=OUTLINE)
d.polygon([(5, 11), (22, 9), (27, 14), (24, 22), (8, 25), (4, 19)], fill=(248, 208, 85, 255))
d.polygon([(7, 12), (21, 10), (24, 13), (8, 16)], fill=(255, 239, 154, 255))
d.polygon([(8, 17), (25, 14), (24, 22), (8, 25), (5, 19)], fill=(228, 163, 48, 255))
d.line((4, 18, 7, 23, 9, 24), fill=(242, 247, 234, 255), width=2)
d.line((22, 10, 27, 14), fill=(255, 249, 203, 255), width=1)
d.rectangle((11, 17, 18, 20), fill=(255, 225, 113, 255))
butter.save(ROOT / "item/butter.png")

robot_skin = Image.new("RGBA", (64, 64), (0, 0, 0, 0)); d = ImageDraw.Draw(robot_skin)
metal=(155,174,184,255); shine=(221,233,235,255); shade=(89,108,124,255); dark=(24,34,48,255); cyan=(76,216,231,255); yellow=(255,203,81,255)
def r(box, color): d.rectangle(box, fill=color)
# Head UV faces and crown
r((8,8,15,15), metal); r((24,8,31,15), shade); r((0,8,7,15), shade); r((16,8,23,15), metal)
r((8,0,15,7), shine); r((16,0,23,7), shade)
# Main display face, with eye pixels and a small mouth
r((8,8,15,15), dark)
r((9,9,14,14), (34,52,68,255))
r((10,10,10,11), cyan); r((13,10,13,11), cyan)
d.point((10,10), fill=(239,255,255,255)); d.point((13,10), fill=(239,255,255,255))
r((11,13,12,13), yellow)
# antenna base on top of head
r((11,0,12,1), shade); r((11,0,12,0), yellow)
# Torso and shoulders
r((20,20,27,31), metal); r((32,20,39,31), shade); r((16,20,19,31), shade); r((28,20,31,31), metal)
r((20,16,27,19), shine); r((28,16,35,19), shade)
# chest screen
r((22,22,25,27), dark); r((23,23,24,24), cyan); r((23,26,24,26), yellow)
for y in range(21,31):
    d.point((20,y), fill=shine if y<27 else metal)
    d.point((27,y), fill=shade)
# Arms, joints and gloves
for box,color in [((44,20,47,31),metal),((52,20,55,31),shade),((40,20,43,31),shade),((48,20,51,31),metal),((44,16,47,19),shine),((48,16,51,19),shade)]: r(box,color)
for box in [(44,26,47,27),(52,26,55,27)]: r(box,yellow)
# Legs with dark mechanical feet
for box,color in [((4,20,7,31),metal),((12,20,15,31),shade),((0,20,3,31),shade),((8,20,11,31),metal),((4,16,7,19),shine),((8,16,11,19),shade)]: r(box,color)
for box,color in [((36,52,39,63),metal),((44,52,47,63),shade),((32,52,35,63),shade),((40,52,43,63),metal),((36,48,39,51),shine),((40,48,43,51),shade),
                  ((20,52,23,63),metal),((28,52,31,63),shade),((16,52,19,63),shade),((24,52,27,63),metal),((20,48,23,51),shine),((24,48,27,51),shade)]: r(box,color)
for y in range(59,64):
    d.point((36,y), fill=dark); d.point((20,y), fill=dark)
robot_skin.save(ROOT / "entity/butter_robot.png")

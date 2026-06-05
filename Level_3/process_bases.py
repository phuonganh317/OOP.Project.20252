import os
import math
from PIL import Image

res_dir = "src/main/resources/"

water_color = (60, 80, 100) # Dark murky blue
sand_color = (180, 170, 150) # Ruined sand color

obstacles = [
    "coracle_ruin.png",
    "beach_umbrella_ruin.png",
    "sandcastle_ruin.png",
    "beach_chair_ruin.png",
    "coconut_tree_ruin.png"
]

def color_distance(c1, c2):
    return math.sqrt(sum((a - b) ** 2 for a, b in zip(c1, c2)))

for obs in obstacles:
    obs_path = res_dir + obs
    if not os.path.exists(obs_path): continue
    
    img = Image.open(obs_path).convert('RGBA')
    width, height = img.size
    data = list(img.getdata())
    
    # We only care about the bottom 25 pixels where the base actually is!
    bottom_threshold = height - 25
    
    # Find the dominant color in the bottom non-transparent pixels, IGNORE BLACK
    bottom_colors = {}
    for y in range(bottom_threshold, height):
        for x in range(width):
            r, g, b, a = data[y * width + x]
            if a > 200 and not (r < 30 and g < 30 and b < 30) and not (r > 240 and g > 240 and b > 240):
                c = (r, g, b)
                bottom_colors[c] = bottom_colors.get(c, 0) + 1
    
    if not bottom_colors: 
        print(f"No valid base color in {obs}")
        # Just copy original to _water and _sand
        img.save(res_dir + obs.replace(".png", "_water.png"))
        img.save(res_dir + obs.replace(".png", "_sand.png"))
        continue
    
    base_color = max(bottom_colors, key=bottom_colors.get)
    print(f"{obs} - Detected Base Color: {base_color}")
    
    # Create Water version
    water_data = []
    for i, (r, g, b, a) in enumerate(data):
        y = i // width
        # ONLY modify if it's in the bottom 25 pixels, and matches the base color
        if y >= bottom_threshold and a > 0 and color_distance((r,g,b), base_color) < 80 and not (r < 30 and g < 30 and b < 30):
            lum_diff = ((r+g+b)/3.0) - ((base_color[0]+base_color[1]+base_color[2])/3.0)
            nr = int(max(0, min(255, water_color[0] + lum_diff)))
            ng = int(max(0, min(255, water_color[1] + lum_diff)))
            nb = int(max(0, min(255, water_color[2] + lum_diff)))
            water_data.append((nr, ng, nb, a))
        else:
            water_data.append((r,g,b,a))
            
    water_img = Image.new('RGBA', img.size)
    water_img.putdata(water_data)
    water_img.save(res_dir + obs.replace(".png", "_water.png"))
    
    # Create Sand version
    sand_data = []
    for i, (r, g, b, a) in enumerate(data):
        y = i // width
        if y >= bottom_threshold and a > 0 and color_distance((r,g,b), base_color) < 80 and not (r < 30 and g < 30 and b < 30):
            lum_diff = ((r+g+b)/3.0) - ((base_color[0]+base_color[1]+base_color[2])/3.0)
            nr = int(max(0, min(255, sand_color[0] + lum_diff)))
            ng = int(max(0, min(255, sand_color[1] + lum_diff)))
            nb = int(max(0, min(255, sand_color[2] + lum_diff)))
            sand_data.append((nr, ng, nb, a))
        else:
            sand_data.append((r,g,b,a))
            
    sand_img = Image.new('RGBA', img.size)
    sand_img.putdata(sand_data)
    sand_img.save(res_dir + obs.replace(".png", "_sand.png"))
    
print("Successfully generated properly colored bases safely.")

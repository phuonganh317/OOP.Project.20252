from PIL import Image
import os

img_path = "C:/Users/LENOVO/.gemini/antigravity/brain/c05321fb-637f-416c-bc60-9aa1c5066c76/boss_slash_east_1780554466337.png"
out_dir = "src/main/resources/"

img = Image.open(img_path).convert("RGBA")
data = img.getdata()

# Make white background transparent
new_data = []
for item in data:
    if item[0] > 240 and item[1] > 240 and item[2] > 240:
        new_data.append((255, 255, 255, 0))
    else:
        new_data.append(item)

img.putdata(new_data)
img.save(os.path.join(out_dir, "boss_slash_east.png"))

# Mirror image for west
img_flip = img.transpose(Image.FLIP_LEFT_RIGHT)
img_flip.save(os.path.join(out_dir, "boss_slash_west.png"))

print("Boss slash images processed and saved!")

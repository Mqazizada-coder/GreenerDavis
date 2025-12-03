from PIL import Image, ImageDraw, ImageFont

# Install: pip install pillow

def create_placeholder(filename, width, height, color, text):
    img = Image.new('RGB', (width, height), color)
    draw = ImageDraw.Draw(img)
    # Add text in center
    try:
        font = ImageFont.truetype("arial.ttf", 48)
    except:
        font = ImageFont.load_default()
    bbox = draw.textbbox((0, 0), text, font=font)
    text_width = bbox[2] - bbox[0]
    text_height = bbox[3] - bbox[1]
    position = ((width - text_width) // 2, (height - text_height) // 2)
    draw.text(position, text, fill='white', font=font)
    img.save(filename)

# Create backgrounds
create_placeholder('main_welcome.jpg', 1400, 850, (135, 206, 250), 'WELCOME')
create_placeholder('level_select.jpg', 1400, 850, (173, 216, 230), 'CHOOSE LEVEL')
create_placeholder('results_celebration.jpg', 1400, 900, (255, 182, 193), 'RESULTS')

print("✅ Placeholder images created!")
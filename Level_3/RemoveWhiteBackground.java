import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class RemoveWhiteBackground {
    public static void main(String[] args) {
        String[] files = {
            "coracle_ruin.png",
            "beach_umbrella_ruin.png",
            "sandcastle_ruin.png",
            "beach_chair_ruin.png",
            "coconut_tree_ruin.png",
            "beachgoer1.png",
            "beachgoer2.png",
            "laser_gun_2d.png"
        };
        
        String dir = "src/main/resources/";
        
        for (String filename : files) {
            try {
                File inputFile = new File(dir + filename);
                if (!inputFile.exists()) {
                    System.out.println("Skip: " + filename);
                    continue;
                }
                
                BufferedImage image = ImageIO.read(inputFile);
                
                // Create a new image with ARGB (transparency support)
                BufferedImage newImage = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
                
                int tolerance = 230; // Threshold for white (R,G,B > 230)
                
                for (int y = 0; y < image.getHeight(); y++) {
                    for (int x = 0; x < image.getWidth(); x++) {
                        int rgb = image.getRGB(x, y);
                        Color color = new Color(rgb, true); // keep alpha
                        
                        // If pixel is nearly white, make it transparent
                        if (color.getRed() > tolerance && color.getGreen() > tolerance && color.getBlue() > tolerance) {
                            newImage.setRGB(x, y, 0x00FFFFFF); // fully transparent
                        } else {
                            newImage.setRGB(x, y, rgb);
                        }
                    }
                }
                
                ImageIO.write(newImage, "png", inputFile);
                System.out.println("Processed: " + filename);
                
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}

package homework1.task1;

import ij.ImagePlus;
import ij.process.ColorProcessor;
import ij.process.ImageProcessor;
import java.awt.Color;

public class Tricolor {

    public void run(String args) {
        int w = 30, width = 18 * w, height = 9 * w;
        ImageProcessor ip = new ColorProcessor(width, height);

        ip.setColor(new Color(160, 0, 24));
        ip.fillRect(0, 0, width, height / 3);

        ip.setColor(new Color(31, 26, 65));
        ip.fillRect(0, height / 3, width, height / 3);

        ip.setColor(new Color(255, 112, 45));
        ip.fillRect(0, 2 * height / 3, width, height / 3);

        (new ImagePlus("Tricolor", ip)).show();
    }


}

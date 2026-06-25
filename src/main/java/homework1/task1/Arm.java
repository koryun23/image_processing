package homework1.task1;

import ij.ImagePlus;
import ij.plugin.PlugIn;
import ij.process.ColorProcessor;
import ij.process.ImageProcessor;
import java.awt.Color;

public class Arm implements PlugIn {

    @Override
    public void run(String args) {
        int w = 30, width = 18 * w, height = 9 * w;
        ImageProcessor ip = new ColorProcessor(width, height);

        ip.setColor(Color.RED);
        ip.fillRect(0, 0, width, height / 3);

        ip.setColor(Color.BLUE);
        ip.fillRect(0, height / 3, width, height / 3);

        ip.setColor(Color.ORANGE);
        ip.fillRect(0, 2 * height / 3, width, height / 3);

        (new ImagePlus("Arm", ip)).show();
    }
}
package homework1.task1;

import static java.awt.Color.RED;
import static java.awt.Color.orange;

import java.awt.Color;

public class FlagColorsDifferenceEstimator {

    public static void main(String[] args) {
        redDifference();
        blueDifference();
        orangeDifference();
    }

    public static void redDifference() {
        int[] rgbTricolor = {160, 0, 24};
        int[] rgbArm = {255, 0, 0};

        float[] hsbTricolor = new float[3];
        Color.RGBtoHSB(rgbTricolor[0], rgbTricolor[1], rgbTricolor[2], hsbTricolor);

        float[] hsbArm = new float[3];
        Color.RGBtoHSB(rgbArm[0], rgbArm[1], rgbArm[2], hsbArm);

        System.out.println("red differences given below:");
        System.out.println("hue difference between tricolor and arm - " + (hsbTricolor[0] - hsbArm[0]));
        System.out.println("saturation difference between tricolor and arm - " + (hsbTricolor[1] - hsbArm[1]));
        System.out.println("brightness difference between tricolor and arm - " + (hsbTricolor[2] - hsbArm[2]));
    }

    public static void blueDifference() {
        int[] rgbTricolor = {31, 26, 65};
        int[] rgbArm = {0, 0, 255};

        float[] hsbTricolor = new float[3];
        Color.RGBtoHSB(rgbTricolor[0], rgbTricolor[1], rgbTricolor[2], hsbTricolor);

        float[] hsbArm = new float[3];
        Color.RGBtoHSB(rgbArm[0], rgbArm[1], rgbArm[2], hsbArm);

        System.out.println("blue differences given below: ");
        System.out.println("hue difference between tricolor and arm - " + (hsbTricolor[0] - hsbArm[0]));
        System.out.println("saturation difference between tricolor and arm - " + (hsbTricolor[1] - hsbArm[1]));
        System.out.println("brightness difference between tricolor and arm - " + (hsbTricolor[2] - hsbArm[2]));
    }

    public static void orangeDifference() {
        int[] rgbTricolor = {255, 112, 45};
        int[] rgbArm = {255, 200, 0};

        float[] hsbTricolor = new float[3];
        Color.RGBtoHSB(rgbTricolor[0], rgbTricolor[1], rgbTricolor[2], hsbTricolor);

        float[] hsbArm = new float[3];
        Color.RGBtoHSB(rgbArm[0], rgbArm[1], rgbArm[2], hsbArm);

        System.out.println("orange differences given below: ");
        System.out.println("hue difference between tricolor and arm - " + (hsbTricolor[0] - hsbArm[0]));
        System.out.println("saturation difference between tricolor and arm - " + (hsbTricolor[1] - hsbArm[1]));
        System.out.println("brightness difference between tricolor and arm - " + (hsbTricolor[2] - hsbArm[2]));
    }
}

package homework2;

import ij.IJ;
import ij.ImagePlus;
import ij.io.FileSaver;
import ij.plugin.PlugIn;
import ij.process.ByteProcessor;
import ij.process.ImageProcessor;
import java.awt.Rectangle;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Locale;

public class FaceCollageHomework implements PlugIn {

    private static final String PLAYER1_FILE = "player1.jpg";
    private static final String PLAYER2_FILE = "player2.jpg";
    private static final String OUTPUT_FOLDER = "homework2_output";

    // these are the offsets which were used to combine the players' half-faces in collage
    private static final double PLAYER2_SCALE_X = 1.00;
    private static final double PLAYER2_SCALE_Y = 0.95;

    // Positive value moves player 2 downward.
    private static final int PLAYER2_VERTICAL_OFFSET = 3;

    // Positive value moves player 2 left, creating overlap.
    private static final int PLAYER2_HORIZONTAL_OVERLAP = 0; // tried to use this, but it wasn't much help

    private static final double[] PLAYER1_FACE_RECT = {
        0.405, 0.050, 0.170, 0.260
    }; // coordinates were offered by AI when I gave the images to it

    private static final double[] PLAYER2_FACE_RECT = {
        0.390, 0.040, 0.190, 0.275
    }; // coordinates were offered by AI when I gave the images to it

    // these coordinates were also offered by AI
    private static final double INNER_INSET_X = 0.15;
    private static final double INNER_INSET_Y = 0.12;

    @Override
    public void run(String arg) {

        File player1File = new File(PLAYER1_FILE);
        File player2File = new File(PLAYER2_FILE);
        File outputDirectory = new File(OUTPUT_FOLDER);

        try { // put it all in a try catch block just in case

            ByteProcessor gray1 = openGrayscale(player1File);
            ByteProcessor gray2 = openGrayscale(player2File);

            // task 2

            int cutX1 = gray1.getWidth() / 2;

            // Player 2 is slightly off, so I moved its cut twelve pixels to the left
            int cutX2 = gray2.getWidth() / 2 - 12;

            cutX1 = clamp(cutX1, 1, gray1.getWidth() - 1);

            cutX2 = clamp(cutX2, 1, gray2.getWidth() - 1);

            // note that the cuts are purely vertical, so slope is infinity(cut is perpendicular to the horizontal axis)

            savePng(gray1, new File(outputDirectory, "step2_player1_grayscale.png"));
            savePng(gray2, new File(outputDirectory, "step2_player2_grayscale.png"));

            ByteProcessor player1CutLine = drawVerticalCutLine(gray1, cutX1);
            ByteProcessor player2CutLine = drawVerticalCutLine(gray2, cutX2);

            savePng(player1CutLine, new File(outputDirectory, "step2_player1_grayscale_cutline.png"));
            savePng(player2CutLine, new File(outputDirectory, "step2_player2_grayscale_cutline.png"));

            ByteProcessor player1Left = crop(gray1, new Rectangle(0, 0, cutX1, gray1.getHeight()));
            ByteProcessor player1Right =
                crop(gray1, new Rectangle(cutX1, 0, gray1.getWidth() - cutX1, gray1.getHeight()));
            ByteProcessor player2Left = crop(gray2, new Rectangle(0, 0, cutX2, gray2.getHeight()));
            ByteProcessor player2Right =
                crop(gray2, new Rectangle(cutX2, 0, gray2.getWidth() - cutX2, gray2.getHeight()));

            savePng(player1Left, new File(outputDirectory, "step2_player1_left.png"));
            savePng(player1Right, new File(outputDirectory, "step2_player1_right.png"));
            savePng(player2Left, new File(outputDirectory, "step2_player2_left.png"));
            savePng(player2Right, new File(outputDirectory, "step2_player2_right.png"));

            // step 3

            File player1LeftFile = new File(outputDirectory, "step2_player1_left.png");
            File player2RightFile = new File(outputDirectory, "step2_player2_right.png");

            ByteProcessor player1LeftForCollage = openGrayscale(player1LeftFile);
            ByteProcessor player2RightForCollage = openGrayscale(player2RightFile);

            /*
             * Scale player 2 inside its existing canvas.
             */
            player2RightForCollage.setInterpolationMethod(ImageProcessor.BILINEAR);
            player2RightForCollage.setBackgroundValue(255);

            player2RightForCollage.scale(PLAYER2_SCALE_X,
                PLAYER2_SCALE_Y); // I played around and thought this scaling was the best way to match those pictures

            ByteProcessor geometricCollage =
                stitchPieces(player1LeftForCollage, player2RightForCollage, PLAYER2_VERTICAL_OFFSET,
                    PLAYER2_HORIZONTAL_OVERLAP);

            savePng(geometricCollage, new File(outputDirectory, "step3_geometric_collage.png"));

            // step 4

            ByteProcessor histogramGray1 = openGrayscale(player1File);
            ByteProcessor histogramGray2 = openGrayscale(player2File);

            Rectangle outerFaceRectangle1 = normalizedRectangle(PLAYER1_FACE_RECT, histogramGray1.getWidth(), histogramGray1.getHeight());
            Rectangle outerFaceRectangle2 = normalizedRectangle(PLAYER2_FACE_RECT, histogramGray2.getWidth(), histogramGray2.getHeight());

            Rectangle innerFaceRectangle1 = insetRectangle(
                outerFaceRectangle1,
                INNER_INSET_X,
                INNER_INSET_Y,
                histogramGray1.getWidth(),
                histogramGray1.getHeight()
            );

            Rectangle innerFaceRectangle2 = insetRectangle(
                outerFaceRectangle2,
                INNER_INSET_X,
                INNER_INSET_Y,
                histogramGray2.getWidth(),
                histogramGray2.getHeight()
            );

            ByteProcessor annotatedPlayer1 = drawCutLineAndRectangles(
                histogramGray1,
                cutX1,
                outerFaceRectangle1,
                innerFaceRectangle1
            );

            ByteProcessor annotatedPlayer2 = drawCutLineAndRectangles(
                histogramGray2,
                cutX2,
                outerFaceRectangle2,
                innerFaceRectangle2
            );

            savePng(annotatedPlayer1, new File(outputDirectory, "step4_player1_cutline_face_rectangles.png"));
            savePng(annotatedPlayer2, new File(outputDirectory, "step4_player2_cutline_face_rectangles.png"));

            ByteProcessor player1TightFace = crop(histogramGray1, outerFaceRectangle1);
            ByteProcessor player2TightFace = crop(histogramGray2, outerFaceRectangle2);

            savePng(player1TightFace, new File(outputDirectory, "step4_player1_tight_face.png"));
            savePng(player2TightFace, new File(outputDirectory, "step4_player2_tight_face.png"));

            ByteProcessor player1FaceInner = crop(histogramGray1, innerFaceRectangle1);
            ByteProcessor player2FaceInner = crop(histogramGray2, innerFaceRectangle2);

            savePng(player1FaceInner, new File(outputDirectory, "step4_player1_inner_face.png"));
            savePng(player2FaceInner, new File(outputDirectory, "step4_player2_inner_face.png"));

            /*
             * The reason why I used these processors instead of the cropped ones is because
             * the collage I got in the 3rd step was composed by the player1LeftForCollage and
             * player2RightForCollage. I wanted to match those, so that at the very last step
             * both halves of faces have identical intensities. This may be a wrong approach in
             * the scope of this task, but the final resulting collage is what I more or less expect when doing like this
             */
            int[] player1Histogram = player1LeftForCollage.getHistogram();
            int[] player2Histogram = player2RightForCollage.getHistogram();

            writeHistogramsBefore(new File(outputDirectory, "step4_histograms_before.csv"), player1Histogram, player2Histogram);
            // step 5

            int[] intensityMap = matchHistograms(player2Histogram, player1Histogram);

            /*
             * Measure how different the map is from the identity map.
             * This part was offered by AI - at some point, my image form step 6 looked liks the one from step 3,
             * but I expected the intensities of the two halves to be the same in step 6,
             * while being different on step 3.
             *
             */
            int changedMapEntries = 0;
            int maximumMapShift = 0;
            double averageMapShift = 0.0;

            for (int i = 0; i < 256; i++) {

                int shift = Math.abs(intensityMap[i] - i);

                if (shift != 0) {
                    changedMapEntries++;
                }

                maximumMapShift = Math.max(maximumMapShift, shift);
                averageMapShift += shift;
            }

            averageMapShift /= 256.0;
            System.out.println(averageMapShift);

            /*
             * Apply the map to the same Step 4 player-2 inner face
             * whose histogram was used to construct the map.
             */
            ByteProcessor matchedPlayer2InnerFace = applyIntensityMap(player2FaceInner, intensityMap);
            int[] matchedPlayer2Histogram = matchedPlayer2InnerFace.getHistogram();
            savePng(matchedPlayer2InnerFace, new File(outputDirectory, "step5_player2_inner_face_matched.png"));

            ByteProcessor matchedPlayer2TightFace = applyIntensityMap(player2TightFace, intensityMap);
            savePng(matchedPlayer2TightFace, new File(outputDirectory, "step5_player2_tight_face_matched.png"));

            writeIntensityMap(new File(outputDirectory, "step5_intensity_map.csv"), intensityMap);
            writeHistogramsAfter(new File(outputDirectory, "step5_histograms_after.csv"), player1Histogram,
                player2Histogram, matchedPlayer2Histogram);

            // step 6

            ByteProcessor player1LeftMatched = applyIntensityMap(player1LeftForCollage, intensityMap);
            ByteProcessor player2RightMatched = applyIntensityMap(player2RightForCollage, intensityMap);

            savePng(player2RightMatched, new File(outputDirectory, "step6_player2_right_matched.png"));

            /*
             * Count changed pixels.
             * This was also offered by AI, because of the same problem - images from step 6 and 3 were merely the same
             */
            int changedPixels = 0;
            long totalAbsoluteDifference = 0;

            int rightWidth = player2RightForCollage.getWidth();

            int rightHeight = player2RightForCollage.getHeight();

            for (int y = 0; y < rightHeight; y++) {
                for (int x = 0; x < rightWidth; x++) {

                    int before = player2RightForCollage.get(x, y);
                    int after = player2RightMatched.get(x, y);

                    int difference = Math.abs(after - before);

                    if (difference != 0) {changedPixels++;}

                    totalAbsoluteDifference += difference;
                }
            }

            System.out.println(totalAbsoluteDifference);

            /*
             * Rebuild the final collage using exactly the same scale
             * and offsets as Step 3.
             */
            ByteProcessor finalCollage = stitchPieces(player1LeftMatched, player2RightMatched, PLAYER2_VERTICAL_OFFSET, PLAYER2_HORIZONTAL_OVERLAP);
            savePng(finalCollage, new File(outputDirectory, "step6_final_collage.png"));

        } catch (Exception e) {

            e.printStackTrace();
            IJ.handleException(e);
        }
    }

    private static ByteProcessor drawVerticalCutLine(ByteProcessor source, int cutX) {

        ByteProcessor result =
            (ByteProcessor) source.duplicate();

        result.setColor(255);
        result.setLineWidth(2);

        result.drawLine(cutX, 0, cutX, result.getHeight() - 1);

        return result;
    }

    private static ByteProcessor stitchPieces(ByteProcessor leftPiece, ByteProcessor rightPiece,
                                              int rightVerticalOffset, int rightHorizontalOverlap) {

        rightVerticalOffset = Math.max(0, rightVerticalOffset);
        rightHorizontalOverlap = Math.max(0, rightHorizontalOverlap);

        int rightX = leftPiece.getWidth() - rightHorizontalOverlap;
        int rightY = rightVerticalOffset;

        int outputWidth = Math.max(leftPiece.getWidth(), rightX + rightPiece.getWidth());
        int outputHeight = Math.max(leftPiece.getHeight(), rightY + rightPiece.getHeight());

        ByteProcessor result = new ByteProcessor(outputWidth, outputHeight);

        result.setValue(255);
        result.fill();

        result.insert(leftPiece, 0, 0);
        result.insert(rightPiece, rightX, rightY);

        return result;
    }

    private static ByteProcessor drawCutLineAndRectangles(ByteProcessor source, int cutX, Rectangle outerRectangle, Rectangle innerRectangle) {

        ByteProcessor result = (ByteProcessor) source.duplicate();

        result.setColor(255);
        result.setLineWidth(2);

        result.drawLine(cutX, 0, cutX, result.getHeight() - 1);

        /*
         * Outer face rectangle.
         */
        result.setColor(170);
        result.setLineWidth(2);

        result.drawRect(outerRectangle.x, outerRectangle.y, outerRectangle.width, outerRectangle.height);

        /*
         * Inner histogram rectangle.
         */
        result.setColor(80);
        result.setLineWidth(2);

        result.drawRect(innerRectangle.x, innerRectangle.y, innerRectangle.width, innerRectangle.height);

        return result;
    }

    private static long histogramSum(int[] histogram) {

        long sum = 0;

        for (int value : histogram) {
            sum += value;
        }

        return sum;
    }

    // this helper method was tailored by AI
    private static void writeHistogramsBefore(File file, int[] player1Histogram, int[] player2Histogram) throws IOException {

        try (PrintWriter writer = new PrintWriter(file)) {

            writer.println("intensity,player1,player2");

            for (int i = 0; i < 256; i++) {

                writer.println(i + "," + player1Histogram[i] + "," + player2Histogram[i]);
            }
        }
    }

    private static int[] matchHistograms(int[] targetHistogram, int[] referenceHistogram) {

        if (targetHistogram.length
            != referenceHistogram.length) {

            throw new IllegalArgumentException(
                "Histogram sizes must be equal."
            );
        }

        double[] targetCdf = cumulativeDistribution(targetHistogram);
        double[] referenceCdf = cumulativeDistribution(referenceHistogram);

        int[] intensityMap = new int[targetHistogram.length];

        int referenceLevel = 0;

        for (int targetLevel = 0; targetLevel < intensityMap.length; targetLevel++) {

            double targetProbability = targetCdf[targetLevel];
            while (referenceLevel < referenceCdf.length - 1 && referenceCdf[referenceLevel] < targetProbability) {
                referenceLevel++;
            }

            int selectedLevel = referenceLevel;

            /*
             * Select the closer of the two surrounding reference
             * cumulative probabilities.
             */
            if (referenceLevel > 0) {
                double lowerDifference = Math.abs(referenceCdf[referenceLevel - 1] - targetProbability);
                double upperDifference = Math.abs(referenceCdf[referenceLevel] - targetProbability);

                if (lowerDifference <= upperDifference) {
                    selectedLevel = referenceLevel - 1;
                }
            }

            intensityMap[targetLevel] = selectedLevel;
        }

        return intensityMap;
    }

    private static double[] cumulativeDistribution(int[] histogram) {

        long total = histogramSum(histogram);
        double[] cdf = new double[histogram.length];
        long cumulative = 0;

        for (int i = 0; i < histogram.length; i++) {

            cumulative += histogram[i];
            cdf[i] = (double) cumulative / total;
        }

        return cdf;
    }

    private static double cumulativeHistogramDistance(int[] firstHistogram, int[] secondHistogram) {

        double[] firstCdf = cumulativeDistribution(firstHistogram);
        double[] secondCdf = cumulativeDistribution(secondHistogram);

        double sum = 0.0;

        for (int i = 0; i < firstCdf.length; i++) {
            sum += Math.abs(firstCdf[i] - secondCdf[i]);
        }

        return sum / firstCdf.length;
    }

    private static ByteProcessor applyIntensityMap(ByteProcessor source, int[] intensityMap) {

        ByteProcessor result = (ByteProcessor) source.duplicate();
        result.applyTable(intensityMap);
        return result;
    }

    private static ByteProcessor createDifferenceImage(ByteProcessor before, ByteProcessor after, int amplification) {

        ByteProcessor result = new ByteProcessor(before.getWidth(), before.getHeight());

        for (int y = 0; y < before.getHeight(); y++) {
            for (int x = 0; x < before.getWidth(); x++) {

                int difference = Math.abs(before.get(x, y) - after.get(x, y));
                int amplified = Math.min(255, difference * amplification);

                result.set(x, y, amplified);
            }
        }

        return result;
    }

    private static void writeIntensityMap(File file, int[] intensityMap) throws IOException {

        try (PrintWriter writer = new PrintWriter(file)) {
            writer.println("input_intensity,output_intensity");

            for (int i = 0; i < intensityMap.length; i++) {
                writer.println(i + "," + intensityMap[i]);
            }
        }
    }

    private static void writeHistogramsAfter(File file, int[] player1Histogram, int[] player2Before, int[] player2After) throws IOException {

        try (PrintWriter writer = new PrintWriter(file)) {
            writer.println("intensity," + "player1_reference," + "player2_before," + "player2_after");

            for (int i = 0; i < 256; i++) {
                writer.println(i + "," + player1Histogram[i] + "," + player2Before[i] + "," + player2After[i]);
            }
        }
    }

    private static ByteProcessor openGrayscale(File file) {

        ImagePlus image = IJ.openImage(file.getAbsolutePath());
        ByteProcessor grayscale = (ByteProcessor) image.getProcessor().convertToByte(false);
        image.close();

        return grayscale;
    }

    private static void savePng(ImageProcessor processor, File file) {

        ImagePlus image = new ImagePlus(file.getName(), processor.duplicate());
        new FileSaver(image).saveAsPng(file.getPath());
        image.close();

    }

    private static ByteProcessor crop(ByteProcessor source, Rectangle rectangle) {

        ByteProcessor copy = (ByteProcessor) source.duplicate();
        copy.setRoi(rectangle);
        return (ByteProcessor) copy.crop();
    }

    private static Rectangle normalizedRectangle(double[] values, int imageWidth, int imageHeight) {

        int x = (int) Math.round(values[0] * imageWidth);
        int y = (int) Math.round(values[1] * imageHeight);

        int width = (int) Math.round(values[2] * imageWidth);
        int height = (int) Math.round(values[3] * imageHeight);

        x = clamp(x, 0, imageWidth - 1);
        y = clamp(y, 0, imageHeight - 1);

        width = clamp(width, 1, imageWidth - x);
        height = clamp(height, 1, imageHeight - y);

        return new Rectangle(x, y, width, height);
    }

    private static Rectangle insetRectangle(Rectangle source, double insetXFraction, double insetYFraction, int imageWidth, int imageHeight) {

        int insetX = (int) Math.round(source.width * insetXFraction);
        int insetY = (int) Math.round(source.height * insetYFraction);

        int x = source.x + insetX;
        int y = source.y + insetY;

        int width = source.width - 2 * insetX;
        int height = source.height - 2 * insetY;

        x = clamp(x, 0, imageWidth - 1);
        y = clamp(y, 0, imageHeight - 1);

        width = clamp(width, 1, imageWidth - x);
        height = clamp(height, 1, imageHeight - y);

        return new Rectangle(x, y, width, height);
    }

    private static int clamp(int value, int minimum, int maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }

    public static void main(String[] args) {

        new FaceCollageHomework().run("");
    }
}
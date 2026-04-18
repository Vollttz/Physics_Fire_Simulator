import java.awt.Color;
import java.awt.image.BufferedImage;
public class PhysicsCalc {

    int frameSize = 100;
  
    // public PhysicsCalc(int inputValue){
    //     this.frameSize = inputValue;
    // }

    
    int[] palette = new int[256];

    private double[][] density = new double[frameSize][frameSize];  
    private double[][] temperature = new double[frameSize][frameSize];
    private double[][] velocityX = new double[frameSize][frameSize];
    private double[][] velocityY = new double[frameSize][frameSize];

    private double[][] next_density = new double[frameSize][frameSize];
    private double[][] next_temperature = new double[frameSize][frameSize];
    private double[][] next_velocityX = new double[frameSize][frameSize];
    private double[][] next_velocityY = new double[frameSize][frameSize];

    private double[][] divergence = new double[frameSize][frameSize];
    private double[][] pressure = new double[frameSize][frameSize];
    
    
    BufferedImage image = new BufferedImage(frameSize, frameSize, BufferedImage.TYPE_INT_RGB);

    public void renderFirstTime(){

        for (int i = 0; i < 256; i++) {

        float hue = (i / 255.0f) * 0.17f; 
        // Saturation: Starts high (1.0), drops to 0.0 for white hot
        float sat = 1.0f;
        if (i > 100) sat = 1.0f - ((i - 100) / 155.0f);
        // Brightness: Ramps up from 0 to 1
        float bri = Math.min(1.0f, i / 100.0f * 2.0f);

            palette[i] = Color.HSBtoRGB(hue, sat, bri);
        }

    }

    public BufferedImage getImage(){
        return image;
    }

    public void runCalculations() {

        double buoyancyStrength = 0.1;
        int counter = frameSize/5;

        while (counter < 0.8*frameSize){
            counter++;
            temperature[counter][frameSize-2] += 2000;
            density[counter][frameSize-2] += 100;
        }


        for (int i = 0; i < frameSize; i++){
            for (int j = 0; j <frameSize; j++){
                double Force = temperature[i][j] * buoyancyStrength;
                velocityY[i][j] -= Force;
            }
        }

    
        for (int i = 0; i <frameSize; i++){
            for (int j = 0; j <frameSize; j++){

                

                double previous_x = i-velocityX[i][j];
                double previous_y = j-velocityY[i][j];

                // [][] Math.floor(previous_x), Math.floor(previous_y);
                // [][] Math.floor(previous_x +1), Math.floor(previous_y);
                // [][] Math.floor(previous_x), Math.floor(previous_y +1);
                // [][] Math.floor(previous-x), Math.floor(previous_y +1);
          
                if (previous_x < 0) previous_x = 0;
                if (previous_y < 0) previous_y = 0;

                // Prevent looking outside the right/bottom edges
                // We subtract 1.001 to ensure high_x never goes above 99
                if (previous_x > frameSize - 1.001) previous_x = frameSize - 1.001;
                if (previous_y > frameSize - 1.001) previous_y = frameSize - 1.001;

                int low_x = (int) Math.floor(previous_x);
                int low_y = (int) Math.floor(previous_y);

                int high_x = low_x +1;
                int high_y = low_y +1;
                
                double x_strength = previous_x - Math.floor(previous_x);
                double y_strength = previous_y - Math.floor(previous_y);
                int density_avg = 0;
                int temperature_avg = 0;
                int velocityX_avg = 0;
                int velocityY_avg = 0;


                density_avg += (1-x_strength)*density[low_x][low_y];
                density_avg += (x_strength)*density[high_x][low_y];
                density_avg += (1-y_strength)*density[low_x][high_y];
                density_avg += (y_strength)*density[high_x][high_y];

                density_avg /= 4;

                next_density[i][j] = density_avg;

                temperature_avg += (1-x_strength)*temperature[low_x][low_y];
                temperature_avg += (x_strength)*temperature[high_x][low_y];
                temperature_avg += (1-y_strength)*temperature[low_x][high_y];
                temperature_avg += (y_strength)*temperature[high_x][high_y];

                temperature_avg /= 4;

                next_temperature[i][j] = temperature_avg;

                velocityX_avg -= (1-x_strength)*velocityX[low_x][low_y];
                velocityX_avg -= (x_strength)*velocityX[high_x][low_y];
                velocityX_avg -= (1-y_strength)*velocityX[low_x][high_y];
                velocityX_avg -= (y_strength)*velocityX[high_x][high_y];

                velocityX_avg /= 4;

                next_velocityX[i][j] = velocityX_avg;

                velocityY_avg -= (1-x_strength)*velocityY[low_x][low_y];
                velocityY_avg -= (x_strength)*velocityY[high_x][low_y];
                velocityY_avg -= (1-y_strength)*velocityY[low_x][high_y];
                velocityY_avg -= (y_strength)*velocityY[high_x][high_y];

                velocityY_avg /= 4;

                next_velocityY[i][j] = velocityY_avg;
            }

        }

        for (int i = 0; i < frameSize; i++) {
            System.arraycopy(next_density[i], 0, density[i], 0, frameSize);
            System.arraycopy(next_temperature[i], 0, temperature[i], 0, frameSize);
            System.arraycopy(next_velocityX[i], 0, velocityX[i], 0, frameSize);
            System.arraycopy(next_velocityY[i], 0, velocityY[i], 0, frameSize);
        }
        
    }

    public void render() {
    for (int y = 0; y < frameSize; y++) {
        for (int x = 0; x< frameSize; x++) {
            // 1. Retrieve the Temperature
            // We clamp it between 0 and 255 so we don't crash the palette array
            double t = temperature[x][y];
            int colorIndex = (int)Math.min(255, Math.max(0, t));

            // 2. Retrieve the Density (Smoke)
            double d = density[x][y];

            // 3. Logic: If there is no smoke, draw Black.
            // If there is smoke, draw the Color determined by the Temperature.
            if (d < 0.1) {
                image.setRGB(x, y, 0); // Black
            } else {
                image.setRGB(x, y, palette[colorIndex]);
            }
        }
    }
    }

    public void diffusion() {
        for (int k = 0; k< 20; k++){
            for (int i = 0; i <frameSize; i++){
                for (int j = 0; j <frameSize; j++){
                    double diffusionRate = 0.001;
                    double diffusedDensity = 0;
                    double diffusedTemperature = 0;

                    if (i != 0) {
                        diffusedDensity += density[i-1][j];
                        diffusedTemperature += temperature[i-1][j];
                    }
                    
                    if (j != 0) {
                        diffusedDensity+= density[i][j-1];
                        diffusedTemperature += temperature[i][j-1];
                    }

                    if (i < frameSize-1) {
                        diffusedDensity+= density[i+1][j];
                        diffusedTemperature += temperature[i+1][j];
                    }

                    if (j < frameSize-1) {
                        diffusedDensity+= density[i][j+1];
                        diffusedTemperature += temperature[i][j+1];
                    }

                    diffusedDensity = ((diffusedDensity*diffusionRate)
                    + density[i][j])
                    /(1+4*diffusionRate) ;

                    diffusedTemperature = ((diffusedTemperature*diffusionRate)
                    + temperature[i][j])
                    /(1+4*diffusionRate) ;
                    
                    density[i][j] = diffusedDensity;
                    temperature[i][j] = diffusedTemperature;

                }
            }
        }
    }

    public void divergence(){
        for (int i = 0; i < frameSize; i++){
            for (int j = 0; j < frameSize; j++){
                double tempDivergence = 0;
                
                if (i != 0) {
                    tempDivergence += velocityX[i-1][j];
                    }
                
                if (j != 0) {
                    tempDivergence += velocityY[i][j-1];
                }

                if (i < frameSize-1) {
                    tempDivergence -= velocityX[i+1][j];
                }

                if (j < frameSize-1) {
                    tempDivergence -= velocityY[i][j+1];
                }

                divergence[i][j] = tempDivergence;
            }
        }

        for (int k = 0; k< 5; k++){
            for (int i = 0; i < frameSize; i++){
                for (int j = 0; j < frameSize; j++){
                    double tempPressure = 0;
                    
                    if (i != 0) {
                        tempPressure += pressure[i-1][j];
                    }
                    
                    if (j != 0) {
                        tempPressure += pressure[i][j-1];
                    }

                    if (i < frameSize-1) {
                        tempPressure += pressure[i+1][j];
                    }

                    if (j < frameSize-1) {
                        tempPressure += pressure[i][j+1];
                    }

                    pressure[i][j] = (tempPressure-divergence[i][j])/4;
                }
            }
        }
    }

    public void pressureSmoothing(){
        for (int i = 0; i< frameSize; i++){
            for (int j = 0; j< frameSize; j++){
                if (i != 0) {
                    velocityX[i][j] += pressure[i-1][j];
                }
                
                if (j != 0) {
                    velocityY[i][j] += pressure[i][j-1];
                }

                if (i < frameSize-1) {
                    velocityX[i][j] -= pressure[i+1][j];

                }

                if (j < frameSize-1) {
                    velocityY[i][j] -= pressure[i][j+1];
                }

                // velocityX[i][j]/= 2.0;
                // velocityY[i][j]/= 2.0;
            }
        }
    }
    
    public static void main(String[] args) {

        
        // (double density, double temperature, double velocityX, double velocityY, double next_density) {
    }
}
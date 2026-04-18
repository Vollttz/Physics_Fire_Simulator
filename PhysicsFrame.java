import java.awt.Graphics;
import java.awt.image.BufferedImage;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public class PhysicsFrame extends JPanel {

    // double[] density;  
    // double[] temperature;
    // double[] velocity;

    int frameSize = 100;
    BufferedImage image = new BufferedImage(frameSize, frameSize, BufferedImage.TYPE_INT_RGB);

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        // Draw the image, scaling it up to fill the window
        // null is the 'ImageObserver' which we don't need here
        g.drawImage(image, 0, 0, getWidth(), getHeight(), null);
    }



    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                // 1. Create the Window
                JFrame frame = new JFrame("Fire Simulation");
                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                
                // 2. Create the Physics System & the Display Panel
                PhysicsFrame panel = new PhysicsFrame();
                PhysicsCalc calculator = new PhysicsCalc();
                
                // 3. Setup the Panel
                panel.setPreferredSize(new java.awt.Dimension(500, 500)); // Zoomed in view
                frame.add(panel);
                frame.pack();
                frame.setVisible(true);
                
                // 4. Initialize the Color Palette
                calculator.renderFirstTime(); 

                // 5. The Simulation Loop (Runs ~60 times a second)
                // 16ms delay ≈ 60 FPS
                javax.swing.Timer timer = new javax.swing.Timer(16, e -> {
                    
                    // A. Run the Physics
                    calculator.runCalculations();
                    
                    // B. Render the pixels to the image
                    calculator.render();
                    
                    // C. Get the updated image and send it to the panel
                    panel.image = calculator.getImage();
                    
                    // D. Tell the screen to redraw
                    panel.repaint(); 

                    calculator.diffusion();

                    calculator.divergence();

                    calculator.pressureSmoothing();
                    
                });
                
                timer.start();

            }
        });
    }
}

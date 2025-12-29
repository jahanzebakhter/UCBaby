package ui;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.format.DateTimeFormatter;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListDataEvent;
import javax.swing.event.ListDataListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.image.BufferedImage;
import java.awt.*;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;


public class WatchAndMoveFilesSwingUI {
	
	
    public static void main(String[] args) {
        // Ensure the UI is created on the Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                createAndShowGUI();
            }
        });
    }


   
    private static boolean checkExistFolder (String folderPath)
    {

    	  File folderToCheck = new File(folderPath);
			
			if (folderToCheck != null && folderToCheck.exists() && folderToCheck.isDirectory() )
			{
			    	
			return true;
			}
			

			JOptionPane.showMessageDialog(null, "No Source Folders Found at : "+ folderPath	);
			return false;
    	
    }
    
    

	private static void loadDefaultValues()
	{
		srcImageFolderLabel.setText("D:/");
		
		changeSrcImageFolderTf.setText("D:/");
		 

		toggleJCheckBoxAutoCopyImages.setSelected(true);
		
		destImageFolderLabel.setText("C:/Users/Moona/Pictures/Clients");

		changeDestImageFolderTf.setText("C:/Users/Moona/Pictures/Clients"); 
		
				
	}


	
	
	

    public static void openWindowsDestopFileExplorer(String destinatonClientImageFolderStr)
    {
    	 File destinatonClientImageFolder = new File(destinatonClientImageFolderStr);

    	 if (Desktop.isDesktopSupported()) {
             Desktop desktop = Desktop.getDesktop();
             if (destinatonClientImageFolder.exists() && destinatonClientImageFolder.isDirectory()) {
                 try {
                     // Open the directory using the default file browser
                     desktop.open(destinatonClientImageFolder);
                     //System.out.println("Opened folder: " + folderPathString);
                 } catch (IOException e) {
                     System.err.println("An I/O error occurred while trying to open the folder.");
                     e.printStackTrace();
                     
                     JOptionPane.showMessageDialog(null, e.getMessage() );
                     
                 } catch (IllegalArgumentException iae) {
                     System.err.println("The specified path does not exist or is not a directory.");
                     JOptionPane.showMessageDialog(null, iae.getMessage() );
                 }
             } else {
                 System.out.println("Directory not found or is not a directory: " + destinatonClientImageFolder);
                 JOptionPane.showMessageDialog(null, "Directory not found or is not a directory: " + destinatonClientImageFolder );

             }
         } else {
             System.out.println("Desktop API is not supported on this platform.");
             JOptionPane.showMessageDialog(null, "Desktop API is not supported on this platform.");
         }

    
    }
    
	
	
	
	
	
	
	
    private static void createAndShowGUI() {

    	ToolTipManager.sharedInstance().setInitialDelay(0);

        // Create the main window (JFrame)
        JFrame frame = new JFrame("Auto Move Image Files UI to HD");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1500, 1100);
        frame.setLocationRelativeTo(null); // Center the window
		//frame.setLayout(null);
		Font customFont = new Font("Calibri", Font.PLAIN, 14);
		
		
		// Create a panel to hold components
		JPanel panel = new JPanel();
		panel.setLayout(null);

		
		frame.add(panel);

		
		{
			loadButton.setBounds(20, 20, 400, 30); // x, y, width, height
			loadButton.setFont (customFont);
			panel.add(loadButton);
		
		
			// Add an ActionListener to the button
			loadButton.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
						loadDefaultValues();
				}
			});
		
		
		}	
		
		
		
		{
			JLabel label = new JLabel("Current Src Image Folder:");
			label.setBounds(20, 50, 140, 20); // x, y, width, height
			label.setFont(customFont);

			panel.add(label);

		}

		{
			
			srcImageFolderLabel.setBounds(170, 50, 50, 20); // x, y, width, height
			srcImageFolderLabel.setFont(customFont);
			panel.add(srcImageFolderLabel);
		}

		
		
		{
			JLabel label = new JLabel("Change Src Image Folder To:");
			label.setBounds(20, 80, 140, 20); // x, y, width, height
			label.setFont(customFont);

			panel.add(label);

		}
		
		
		
		{
			changeSrcImageFolderTf.setBounds(180, 50, 120, 30); // x, y, width, height
			changeSrcImageFolderTf.setFont(customFont);
			panel.add(changeSrcImageFolderTf);

		}
		
		
		
		
		
		{
			changeSrcImageFolderButton.setBounds(310, 50, 100, 10); // x, y, width, height
			changeSrcImageFolderButton.setFont (customFont);
			panel.add(changeSrcImageFolderButton);
		
		
			// Add an ActionListener to the button
			changeSrcImageFolderButton.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
						
				}
			});
			

		}
		

		
		
		
		{
			JLabel label = new JLabel("Current Dest Image Folder:");
			label.setBounds(450, 50, 140, 20); // x, y, width, height
			label.setFont(customFont);

			panel.add(label);

		}
		

		
		{
			
			destImageFolderLabel.setBounds(170, 50, 100, 20); // x, y, width, height
			destImageFolderLabel.setFont(customFont);
			panel.add(destImageFolderLabel);
		}
		
		
		
		{
			JLabel label = new JLabel("Change Dest Image Folder To:");
			label.setBounds(450, 80, 140, 20); // x, y, width, height
			label.setFont(customFont);

			panel.add(label);

		}

		
		
		

		{
			changeDestImageFolderTf.setBounds(600, 80, 120, 20); // x, y, width, height
			changeDestImageFolderTf.setFont(customFont);
			panel.add(changeDestImageFolderTf);

		}
		
		
	
		
		
		{
			changeDestImageFolderButton.setBounds(730, 80, 100, 20); // x, y, width, height
			changeDestImageFolderButton.setFont (customFont);
			panel.add(changeDestImageFolderButton);
		
		
			// Add an ActionListener to the button
			changeSrcImageFolderButton.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
						
				}
			});
			

		}
		
		
		
	
		{
			JLabel label = new JLabel("Dest Images Copied To:");
			label.setBounds(450, 110, 140, 20); // x, y, width, height
			label.setFont(customFont);

			panel.add(label);

		}


		
		
		
		{
			
			destImageFolderSpecificClientLabel.setBounds(600, 110, 100, 20); // x, y, width, height
			destImageFolderLabel.setFont(customFont);
			panel.add(destImageFolderLabel);
		}
		
		
		


		

		
	

		
       // Make the frame visible
        frame.setVisible(true);
    }
	
	
    
	public static JButton loadButton = new JButton("Load Default Src and Dest Image Folders");
    
    
    public static JLabel srcImageFolderLabel = new JLabel("D:/");

	public static JTextField changeSrcImageFolderTf = new JTextField("D:/");

	public static JButton changeSrcImageFolderButton = new JButton("Apply New Image Src Folder");
    
    

	
	public static JCheckBox toggleJCheckBoxAutoCopyImages = new JCheckBox("Auto Copy Images");

	
    public static JLabel destImageFolderLabel = new JLabel("C:/Users/Moona/Pictures/Clients");

	public static JTextField changeDestImageFolderTf = new JTextField("C:/Users/Moona/Pictures/Clients");

	public static JButton changeDestImageFolderButton = new JButton("Apply New Dest Image Folder");
    
    public static JLabel destImageFolderSpecificClientLabel = new JLabel("C:/Users/Moona/Pictures/Clients/25ABB543_33");
	
	

	
	
    public static  JList<String> jListOfImageFilesCopied = new JList<>(new DefaultListModel<String>()); // Create the JList with an array
	
	public static  JLabel picLabel = new JLabel();

	

}
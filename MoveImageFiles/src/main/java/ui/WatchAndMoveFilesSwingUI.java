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
import javax.swing.text.PlainDocument;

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

    	if (args !=null && args.length > 1)
    	{
    		srcImageFolderLabel.setText(args[0]);
    		changeSrcImageFolderTf.setText(args[ 0 ]);
    		
    		destImageFolderLabel.setText(args[1]);
    		changeDestImageFolderTf.setText(args[1]);
    		
			if (args.length > 2)
				secondDestinationFolder	= args[2];	
    	}
    	
    	SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                createAndShowGUI();
            }
        });
    }


   
    private static boolean checkFolderExists (String folderPath)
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
		WatchAndMoveFilesFromUSB.setSourceFolderPath(srcImageFolderLabel.getText());
		 

		toggleJCheckBoxAutoCopyImages.setSelected(true);
		
		destImageFolderLabel.setText("C:/Users/Moona/Pictures/Clients");
		changeDestImageFolderTf.setText("C:/Users/Moona/Pictures/Clients"); 
		WatchAndMoveFilesFromUSB.setDestinationFolderPath(destImageFolderLabel.getText());
		

				
	}

	public static void filesCopiedToDestination(String destFolderAbsolutePath)
	{
		destImageFolderSpecificClientTf.setText(destFolderAbsolutePath);
		openWindowsDestopFileExplorer(destImageFolderSpecificClientTf.getText());
		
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
    
	
    public static void appendLog(String message) {

    	String paddedRight = String.format("%-" + 65  + "s", message);   	
    	
    	String ts =  "Ts: " + Instant.now();
    	
    	//String paddedLeft = String.format("%" + 40  + "s", ts);   	

    	// Append the new message followed by a newline character
        logArea.append(paddedRight + ts + "\n");
        
        // Automatically scroll to the bottom
        logArea.setCaretPosition(logArea.getDocument().getLength());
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
			loadButton.setBounds(20, 20, 1000, 25); // x, y, width, height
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
			label.setBounds(20, 50, 200, 25); // x, y, width, height
			label.setFont(customFont);

			panel.add(label);

		}

		{
			
			srcImageFolderLabel.setBounds(230, 50, 150, 25); // x, y, width, height
			srcImageFolderLabel.setFont(customFont);
			panel.add(srcImageFolderLabel);
		}

		
		
		{
			JLabel label = new JLabel("Change Src Image Folder To:");
			label.setBounds(20, 80, 200, 25); // x, y, width, height
			label.setFont(customFont);

			panel.add(label);

		}
		
		
		
		{
			changeSrcImageFolderTf.setBounds(230, 80, 100, 25); // x, y, width, height
			changeSrcImageFolderTf.setFont(customFont);
			panel.add(changeSrcImageFolderTf);

		}
		
		
		
		
		
		{
			changeSrcImageFolderButton.setBounds(350, 80, 200, 25); // x, y, width, height
			changeSrcImageFolderButton.setFont (customFont);
			panel.add(changeSrcImageFolderButton);
		
		
			// Add an ActionListener to the button
			changeSrcImageFolderButton.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
					
						srcImageFolderLabel.setText( changeSrcImageFolderTf.getText() );
					     WatchAndMoveFilesFromUSB.setSourceFolderPath(changeSrcImageFolderTf.getText() );
				       
						
				}
			});
			

		}
		

		
		
		
		{
			JLabel label = new JLabel("Current Dest Image Folder:");
			label.setBounds(600, 50, 200, 25); // x, y, width, height
			label.setFont(customFont);

			panel.add(label);

		}
		

		
		{
			
			destImageFolderLabel.setBounds(800, 50, 300, 25); // x, y, width, height
			destImageFolderLabel.setFont(customFont);
			panel.add(destImageFolderLabel);
		}
		
		
		
		{
			JLabel label = new JLabel("Change Dest Image Folder To:");
			label.setBounds(600, 80, 200, 25); // x, y, width, height
			label.setFont(customFont);

			panel.add(label);

		}

		
		
		

		{
			changeDestImageFolderTf.setBounds(800, 80, 200, 25); // x, y, width, height
			changeDestImageFolderTf.setFont(customFont);
			panel.add(changeDestImageFolderTf);

		}
		
		
	
		
		
		{
			changeDestImageFolderButton.setBounds(1020, 80, 200, 25); // x, y, width, height
			changeDestImageFolderButton.setFont (customFont);
			panel.add(changeDestImageFolderButton);
		
		
			// Add an ActionListener to the button
			changeDestImageFolderButton.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
						 destImageFolderLabel.setText(changeDestImageFolderTf.getText()) ;
					     WatchAndMoveFilesFromUSB.setDestinationFolderPath(changeDestImageFolderTf.getText());
					
				}
			});
			

		}
		
		
		
	
		
		{
			JLabel label = new JLabel("Monitor USB Images to Move:");
			label.setBounds(20, 110, 200, 20); // x, y, width, height
			label.setFont(customFont);

			panel.add(label);

		}
		
	

		
		

		{
			toggleJCheckBoxAutoCopyImages .setBounds(230, 110, 20,20); // x, y, width, height
			toggleJCheckBoxAutoCopyImages.setFont(customFont);

			toggleJCheckBoxAutoCopyImages.setToolTipText("Auto check for images on the USB and move them to the Computer");
			panel.add(toggleJCheckBoxAutoCopyImages);
			

			toggleJCheckBoxAutoCopyImages.setSelected(true);
			
			toggleJCheckBoxAutoCopyImages.addItemListener(new ItemListener () {
		            @Override
		            public void itemStateChanged(ItemEvent  itemEvent) {
		                // Get the source of the event and cast it to a JCheckBox
		                JCheckBox source = (JCheckBox) itemEvent.getSource();
		                
		                // Check if the checkbox is selected
		                if (itemEvent.getStateChange() == ItemEvent.SELECTED) {
		                   
		                	WatchAndMoveFilesFromUSB.startTasks
		                		(changeSrcImageFolderTf.getText(), changeDestImageFolderTf.getText(), secondDestinationFolder); 
		                	
		                	
		                	 					
		                } else {
		                	
		                	WatchAndMoveFilesFromUSB.endTasks();

		                }
		            }
		        });			
			
			
		}
	


		
		{
			JLabel label = new JLabel("Dest Images Copied To:");
			label.setBounds(600, 110, 140, 25); // x, y, width, height
			label.setFont(customFont);

			panel.add(label);

		}


		
		
		
		{
			
			destImageFolderSpecificClientTf.setBounds(800, 110, 300, 25); // x, y, width, height
			destImageFolderSpecificClientTf.setEditable(false);
			destImageFolderSpecificClientTf.setFont(customFont);
			panel.add(destImageFolderSpecificClientTf);
		}
		
		
		

		{
			openClientSpecificDestinationFolderButton.setBounds(1120, 110, 150, 25); // x, y, width, height
			openClientSpecificDestinationFolderButton.setFont (customFont);
			panel.add(openClientSpecificDestinationFolderButton);
		
		
			// Add an ActionListener to the button
			openClientSpecificDestinationFolderButton.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
					if (destImageFolderSpecificClientTf.getText() != null 
							&& destImageFolderSpecificClientTf.getText().length() > 0)
					openWindowsDestopFileExplorer(destImageFolderSpecificClientTf.getText());
					
					
				}
			});
			

		}
		
		
		
				
		
		
		
		{	

			PlainDocument doc = (PlainDocument) logArea.getDocument();
			doc.setDocumentFilter(new LimitedLinesDocumentFilter(MAX_LINES, logArea));
			
			logArea.setEditable(false); // Make it read-only
			JScrollPane scrollPane = new JScrollPane(logArea);
			// Optional: set scroll bar policies to always show or as needed
			scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS); 
	
			logArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
			
			scrollPane.setBounds(20, 140, 800,  500);
			// Add the scroll pane to your main container, e.g., a JFrame
			panel.add(scrollPane);		
		
		}
		
		
		
		
       // Make the frame visible
        frame.setVisible(true);
        
    	WatchAndMoveFilesFromUSB.startTasks	(changeSrcImageFolderTf.getText(), changeDestImageFolderTf.getText(), secondDestinationFolder); 
        
        
    }
	
	
    
	public static JButton loadButton = new JButton("Load Default Src and Dest Image Folders");
    
    
    public static JLabel srcImageFolderLabel = new JLabel("D:/");

	public static JTextField changeSrcImageFolderTf = new JTextField("D:/");

	public static JButton changeSrcImageFolderButton = new JButton("Apply New Src Image Folder");
    
    

	
	public static JCheckBox toggleJCheckBoxAutoCopyImages = new JCheckBox("Auto Copy Images");

	
    public static JLabel destImageFolderLabel = new JLabel("C:/Users/Moona/Pictures/Clients");

	public static JTextField changeDestImageFolderTf = new JTextField("C:/Users/Moona/Pictures/Clients");

	public static JButton changeDestImageFolderButton = new JButton("Apply New Dest Image Folder");
    
    public static JTextField destImageFolderSpecificClientTf = new JTextField ("");
	
	public static JButton openClientSpecificDestinationFolderButton = 
			new JButton("View Copied Images");
	

	public static String secondDestinationFolder = null;
	
	
    public static  JList<String> jListOfImageFilesCopied = new JList<>(new DefaultListModel<String>()); // Create the JList with an array
	
	public static  JLabel picLabel = new JLabel();

	
	public static  JTextArea logArea = new JTextArea();


	final static int MAX_LINES = 10000; // Set your desired maximum number of lines	


	
}
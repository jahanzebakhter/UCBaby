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


public class SimpleSwingUI {
	
	public static String srcDriveStr = "Z:";
	//public static String srcDateFolderStr = "20251209";

    public static void main(String[] args) {
        // Ensure the UI is created on the Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                createAndShowGUI();
            }
        });
    }

    private static boolean checkSrcParentFolder ()
    {

    	  File srcParentDateFolder = new File(srcDriveTf.getText() + "/" + 
					srcDateFolderTf.getText() + "/"  );
			
			File[] folders = srcParentDateFolder.listFiles(File::isDirectory);
			
			//System.out.println (srcParentDateFolder.getAbsolutePath());
			//System.out.println (srcParentDateFolder.length());
			
			if (folders == null || folders.length  == 0)
			{
			JOptionPane.showMessageDialog(null, "No Source Folders Found at : "+ 
				srcDriveTf.getText() + "/" + 
				srcDateFolderTf.getText() + "/" 
				);
			return false;
			
			}
			    	
			return true;
    	
    }
    

	private static void loadDefaultValues()
	{
		srcDriveTf.setText("Z:");

		
		srcDateFolderTf.setText(CopyAndConvertImageFiles.getCurrentDate());
		 
		

		destMainFolderTf.setText(CopyAndConvertImageFiles.getDestMainFolder());

		destClientFolderTf.setText(CopyAndConvertImageFiles.getYY() + CopyAndConvertImageFiles.getLocation3Letters());


		srcClientFolderTf.setText("");


      
		if (checkSrcParentFolder() == false )
			return;
		

		loadSrcClientFolders();
		
	}


	private static void loadSrcClientFolders()
	{
		
		File srcParentDateFolder = new File(srcDriveTf.getText() + "/" + 
				srcDateFolderTf.getText() + "/"  );
				
		File[] folders = srcParentDateFolder.listFiles(File::isDirectory);
		
		
		if (folders == null || folders.length < 1)
		{
            JOptionPane.showMessageDialog(null, "No source folders found: " +
            		srcDriveTf.getText() + "/" + 
    				srcDateFolderTf.getText() + "/" 
					);
            return;
            
		}		
		File latestFolder = null;	

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		
		DefaultListModel<String> model = (DefaultListModel<String>) jListOfSrcClientFolders.getModel();
		//ListModel<E> model = jListInstance.getModel();
		
		model.removeAllElements();
		
		Comparator<File> fileNameComparator = (folder1, folder2) -> {
				if (folder2.lastModified() > folder1.lastModified() )
					return 1;
				else
					return -1;
		};
		
		Arrays.sort(folders, fileNameComparator);		
		
		for (File folder : folders)
		{
            //System.out.println(folder.lastModified()  +  "   " + folder.getName());
            model.addElement(folder.getName() + "      " + 
            		sdf.format( new Date (folder.lastModified()) ) );

            if (latestFolder == null)
			{
					latestFolder = folder;
			}
			else
			{
				if (folder.lastModified() > latestFolder.lastModified() )
				{
					latestFolder = folder;	
					//System.out.println("Latest Folder Changed");
				}
			}
	            
		}
		srcClientFolderTf.setText(latestFolder.getName() );

		
		loadImages();

	}
	
	
	private static void loadImages()
	{
		
		 //System.out.println("Feature X is enabled.");
        // Add code here to run when the box is checked
		

		 Stream<String> bmpFileNameStream = CopyAndConvertImageFiles.
											getBmpFiles 
												(srcDriveTf.getText() + "/" + 
												srcDateFolderTf.getText() + "/" +  
												srcClientFolderTf.getText()
												)
												.stream()
												.map(File::getName);


					
		//String[] bmpFileStringArray = bmpFileNameStream.toArray(String[]::new);

		DefaultListModel<String> model = (DefaultListModel<String>) jListOfSrcBMPFiles.getModel();
		//ListModel<E> model = jListInstance.getModel();
		
		model.removeAllElements();
		
		//boolean bmpFilesfound = bmpFileNameStream.anyMatch(element -> true) ;
		// no files found
		bmpFileNameStream.forEach(
				   name -> {
							model.addElement(name) ;
							});
	
		
		if (model.size() < 1)
		{
            JOptionPane.showMessageDialog(null, "No bmp files found in the source folder: " 
            		+srcDriveTf.getText() + "/" + 
					srcDateFolderTf.getText() + "/" +  
					srcClientFolderTf.getText()
					);
            return;
            
		}
		
		File proprietaryVendorDataFile = CopyAndConvertImageFiles.
				getFirstFileWhichDoesNotHaveAnExtension
				(srcDriveTf.getText() + "/" + 
						srcDateFolderTf.getText() + "/" +  
						srcClientFolderTf.getText());
		
		if (proprietaryVendorDataFile != null)

		{
			System.out.println ("Proprietary File Found: " + proprietaryVendorDataFile.getAbsolutePath());
			
			destClientFolderTf.setText( CopyAndConvertImageFiles.
								extractClientIdFromVendorProprietaryBinaryFile(proprietaryVendorDataFile));

		
		}
		else
			
			destClientFolderTf.setText(CopyAndConvertImageFiles.getYY() + CopyAndConvertImageFiles.getLocation3Letters());

		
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
    
	// clear source Image Fields
	private static void clearSourceClientFolderDisplayFields()
	{
		
		DefaultListModel<String> model = (DefaultListModel<String>) jListOfSrcClientFolders.getModel();
		//ListModel<E> model = jListInstance.getModel();
		
		model.removeAllElements();
		
		clearSourceImageDisplayFields();
		
		
	}
	
	// clear source Image Fields
	private static void clearSourceImageDisplayFields()
	{
		
		DefaultListModel<String> model = (DefaultListModel<String>) jListOfSrcBMPFiles.getModel();
		//ListModel<E> model = jListInstance.getModel();
		
		model.removeAllElements();
		
		picLabel.setIcon(null); 
		
		
	}
	
	
	// clear source Image Fields
	private static void clearDestinationCopyFieldsOnly()
	{
		toggleJCheckBoxCopyImages.setSelected(false);
		
	}

	
	
	
	
    private static void createAndShowGUI() {

    	ToolTipManager.sharedInstance().setInitialDelay(0);

        // Create the main window (JFrame)
        JFrame frame = new JFrame("Simple UI Example");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1500, 1100);
        frame.setLocationRelativeTo(null); // Center the window
		//frame.setLayout(null);
		Font customFont = new Font("Arial", Font.BOLD, 16);
		
		
		// Create a panel to hold components
		JPanel panel = new JPanel();
		panel.setLayout(null);

		
		frame.add(panel);
	
		
		{
			JLabel label = new JLabel("Src Folder:");
			label.setBounds(50, 50, 140, 30); // x, y, width, height
			label.setFont(customFont);

			panel.add(label);

		}

		{
			srcDriveTf.setBounds(200, 50, 50, 30); // x, y, width, height
			srcDriveTf.setFont(customFont);
			panel.add(srcDriveTf);


			srcDriveTf.getDocument().addDocumentListener(new DocumentListener() {
	            public void insertUpdate(DocumentEvent e) {
	            	clearSourceClientFolderDisplayFields();
	            }
	            public void removeUpdate(DocumentEvent e) {
	            	clearSourceClientFolderDisplayFields();
	            }
	            
	            public void changedUpdate(DocumentEvent e) {
	                // This method is for attribute changes, not text changes,
	                // and generally not used for plain JTextFields
	            }
	            
	            
	        });
		
		
		}

		{
			JLabel label = new JLabel("/");
			label.setBounds(260, 50, 10, 30); // x, y, width, height
			label.setFont(customFont);
			panel.add(label);
		}


		{
			srcDateFolderTf.setBounds(280, 50, 120, 30); // x, y, width, height
			srcDateFolderTf.setFont(customFont);
			panel.add(srcDateFolderTf);

		

			srcDateFolderTf.getDocument().addDocumentListener(new DocumentListener() {
	            public void insertUpdate(DocumentEvent e) {
	            	clearSourceClientFolderDisplayFields();
	            }
	            public void removeUpdate(DocumentEvent e) {
	            	clearSourceClientFolderDisplayFields();
	            }
	            
	            public void changedUpdate(DocumentEvent e) {
	                // This method is for attribute changes, not text changes,
	                // and generally not used for plain JTextFields
	            }
	            
	          
	        });
		
		}

		{
			JLabel label = new JLabel("/");
			label.setBounds(410, 50, 10, 30); // x, y, width, height
			label.setFont(customFont);
			panel.add(label);
		}


		{
			srcClientFolderTf.setBounds(430, 50, 150, 30); // x, y, width, height
			srcClientFolderTf.setFont(customFont);
			panel.add(srcClientFolderTf);

			srcClientFolderTf.getDocument().addDocumentListener(new DocumentListener() {
	            public void insertUpdate(DocumentEvent e) {
	            	clearSourceImageDisplayFields();
	            }
	            public void removeUpdate(DocumentEvent e) {
	            	clearSourceImageDisplayFields();
	            }
	            
	            public void changedUpdate(DocumentEvent e) {
	                // This method is for attribute changes, not text changes,
	                // and generally not used for plain JTextFields
	            }
	            
	        });
		
		}

		
		{
			loadButton.setBounds(600, 50, 400, 30); // x, y, width, height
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
			JLabel label = new JLabel("Src Cient Folders:");
			label.setBounds(1020, 50, 200, 30); // x, y, width, height
			label.setFont(customFont);
			panel.add(label);
		}

		

		
		
		{
			
			//jListOfSrcBMPFiles.setBounds(70, 200, 200, 100); // x, y, width, height	
			
			 JScrollPane scrollPane = new JScrollPane(jListOfSrcClientFolders);
			 scrollPane.setBounds(1020, 80,  250, 120);
			 
			 panel.add(scrollPane);
			
			 jListOfSrcClientFolders.addListSelectionListener(new ListSelectionListener() {
		            @Override
		            public void valueChanged(ListSelectionEvent listEvent) {
		                // Check if the event is the final one in a series of adjustments
		                if (!listEvent.getValueIsAdjusting()) {
							//System.out.println ("Selected Client Folder value: " + jListOfSrcClientFolders.getSelectedValue());
		                    
		                    if (jListOfSrcClientFolders.getSelectedValue() != null) {
								String selectedClentFolder = jListOfSrcClientFolders.getSelectedValue().
														substring(0, jListOfSrcClientFolders.getSelectedValue().indexOf(' ') );
									
	
		                    	srcClientFolderTf.setText(selectedClentFolder);
		                    	loadImages();
		                    }
							else
								srcClientFolderTf.setText("");
		                }
		            }
		        }
		            
			);

			 
					 
			
		}

		
		
	{
		
		 /*
			
			//jListOfSrcBMPFiles.setBounds(70, 200, 200, 100); // x, y, width, height	
			
			 JScrollPane scrollPane = new JScrollPane(jTableOfSrcClientFolders);
			 scrollPane.setBounds(1250, 80,  200, 100);
			 
			 panel.add(scrollPane);
			
			
			 jTableOfSrcClientFolders.addListSelectionListener(new ListSelectionListener() {
		            @Override
		            public void valueChanged(ListSelectionEvent listEvent) {
		                // Check if the event is the final one in a series of adjustments
		                if (!listEvent.getValueIsAdjusting()) {
		                    String selectedClentFolder = jListOfSrcClientFolders.getSelectedValue();
		                    if (selectedClentFolder != null) {

		                    	srcClientFolderTf.setText(selectedClentFolder);
		                    	loadImages();
		                    }
		                }
		            }
		        }
		            
			);

			 */
					 
			
		}
		
		

		
		

		{
			JLabel label = new JLabel("Dest Folder:");
			label.setBounds(50, 100, 150, 30); // x, y, width, height
			label.setFont(customFont);

			panel.add(label);
		}

		{
			destMainFolderTf.setBounds(200, 100, 200, 30); // x, y, width, height
			destMainFolderTf.setFont(customFont);
			panel.add(destMainFolderTf);

			destMainFolderTf.getDocument().addDocumentListener(new DocumentListener() {
	            public void insertUpdate(DocumentEvent e) {
	            	clearDestinationCopyFieldsOnly();
	            }
	            public void removeUpdate(DocumentEvent e) {
	            	clearDestinationCopyFieldsOnly();
	            }
	            
	            public void changedUpdate(DocumentEvent e) {
	                // This method is for attribute changes, not text changes,
	                // and generally not used for plain JTextFields
	            }
	            
	        });
			
		
		}

		{
			JLabel label = new JLabel("/");
			label.setBounds(410, 100, 10, 30); // x, y, width, height
			label.setFont(customFont);
			panel.add(label);
		}


		{
			destClientFolderTf.setBounds(430, 100, 150, 30); // x, y, width, height
			destClientFolderTf.setFont(customFont);
			panel.add(destClientFolderTf);
			
			destClientFolderTf.getDocument().addDocumentListener(new DocumentListener() {
	            public void insertUpdate(DocumentEvent e) {
	            	clearDestinationCopyFieldsOnly();	            
	            	}
	            public void removeUpdate(DocumentEvent e) {
	            	clearDestinationCopyFieldsOnly();	            
	            	}
	            
	            public void changedUpdate(DocumentEvent e) {
	                // This method is for attribute changes, not text changes,
	                // and generally not used for plain JTextFields
	            }
	            
	           
	        });

			
		}

		
		
		{
			loadSrcClentFolder.setBounds(600, 100, 400, 30); // x, y, width, height
			loadSrcClentFolder.setFont (customFont);
			panel.add(loadSrcClentFolder);
		
		
			// Add an ActionListener to the button
			loadSrcClentFolder.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
					loadSrcClientFolders();
				}
			});
			

		}

		
		
		

		
		
		

		{
			toggleJCheckBoxCopyImages.setBounds(50, 150, 280, 30); // x, y, width, height
			toggleJCheckBoxCopyImages.setFont(customFont);

			toggleJCheckBoxCopyImages.setToolTipText("Confirm Folder Parameters And Load Images before Copying To Target");
			panel.add(toggleJCheckBoxCopyImages);
			
			toggleJCheckBoxCopyImages.setEnabled(false);

			/*
			toggleJCheckBoxCopyImages.addActionListener(new ActionListener() {
		            @Override
		            public void actionPerformed(ActionEvent actionEvent) {
		                // Get the source of the event and cast it to a JCheckBox
		                JCheckBox source = (JCheckBox) actionEvent.getSource();
		                
		                // Check if the checkbox is selected
		                if (source.isSelected()) {
		                   
		                	copyImagesButton.setEnabled(true);
					
							//int index = 0;	                	
		                } else {
		                    //System.out.println("Feature X is disabled.");
		                    // Add code here to run when the box is unchecked
		                	copyImagesButton.setEnabled(false);

		                }
		            }
		        });			
			*/
			
			toggleJCheckBoxCopyImages.addItemListener(new ItemListener () {
		            @Override
		            public void itemStateChanged(ItemEvent  itemEvent) {
		                // Get the source of the event and cast it to a JCheckBox
		                JCheckBox source = (JCheckBox) itemEvent.getSource();
		                
		                // Check if the checkbox is selected
		                if (itemEvent.getStateChange() == ItemEvent.SELECTED) {
		                   
		                	copyImagesButton.setEnabled(true);
					
							//int index = 0;	                	
		                } else {
		                    //System.out.println("Feature X is disabled.");
		                    // Add code here to run when the box is unchecked
		                	copyImagesButton.setEnabled(false);

		                }
		            }
		        });			
			
			
		}



		/*
		{
			// Create a label
			JLabel label = new JLabel("Click the button:");
			label.setBounds(50, 150, 200, 30); // x, y, width, height
			label.setFont(customFont);
			panel.add(label);
		}
		*/
		

		
		{
			// Create a button
			copyImagesButton.setBounds(330, 150, 250, 30); // x, y, width, height
			copyImagesButton.setFont (customFont);
			panel.add(copyImagesButton);
		
		
			// Add an ActionListener to the button
			copyImagesButton.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
					toggleJCheckBoxCopyImages.setSelected(false);
					loadButton.setEnabled(false);
					copyImagesButton.setEnabled(false);
					
					System.out.println(srcDriveTf.getText() + "/" + 
										srcDateFolderTf.getText() + "/" +  
										srcClientFolderTf.getText()
										);
					System.out.println(destMainFolderTf.getText() + "/" + 
										destClientFolderTf.getText()
										);

				      File directory = new File(destMainFolderTf.getText() );

				        // Check if the directory does not exist, then create it
				        if (!directory.exists()) {
				        	JOptionPane.showMessageDialog(null, "No Destination Folder Found at : "+ directory.getAbsolutePath());
							loadButton.setEnabled(true);

				        	return;
				        	
				        }

					
							CopyAndConvertImageFiles.copyImagesFromULSMachineToMachine(
										srcDriveTf.getText() + "/" + 
										srcDateFolderTf.getText() + "/" +  
										srcClientFolderTf.getText(), 
										
										destMainFolderTf.getText() + "/" + 
										destClientFolderTf.getText()
										
										);

							loadButton.setEnabled(true);
							
							openWindowsDestopFileExplorer(destMainFolderTf.getText() + "/" + 
									destClientFolderTf.getText());
							
				}
			});

			copyImagesButton.setEnabled(false);

		}

		
		
		{
			loadImagesButton.setBounds(600, 150, 400, 30); // x, y, width, height
			loadImagesButton.setFont (customFont);
			panel.add(loadImagesButton);
		
		
			// Add an ActionListener to the button
			loadImagesButton.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent actionEvent) {
					
					loadImages();
					
					
				}
			});
			

		}	
		
		



		{
			
			//jListOfSrcBMPFiles.setBounds(70, 200, 200, 100); // x, y, width, height	
			
			 JScrollPane scrollPane = new JScrollPane(jListOfSrcBMPFiles);
			 scrollPane.setBounds(70, 200, 200, 300);
			 
			 panel.add(scrollPane);
			
			 jListOfSrcBMPFiles.addListSelectionListener(new ListSelectionListener() {
		            @Override
		            public void valueChanged(ListSelectionEvent listEvent) {
		                // Check if the event is the final one in a series of adjustments
		                if (!listEvent.getValueIsAdjusting()) {
		                    String selectedImageFile = jListOfSrcBMPFiles.getSelectedValue();
		                    if (selectedImageFile != null) {

		                    	try 
			                	{
				                	File file = new File(srcDriveTf.getText() + "/" + 
											srcDateFolderTf.getText() + "/" +  
											srcClientFolderTf.getText() + "/" +
											selectedImageFile); 
				                    BufferedImage myPicture = ImageIO.read(file);
				                    
				                    ImageIcon icon = new ImageIcon(myPicture);
				                    
				                    picLabel.setSize(icon.getIconWidth(),icon.getIconHeight());

				                    // 3. Create a JLabel to hold the icon
				                    picLabel.setIcon(icon); 
				                    
				                   // = new JLabel(icon);
				                    
				                    
			                	}
			                	catch (Exception e)
			                	{
			                		e.printStackTrace();
			                	}
		                    	
		                    	
		                    	
		                    } else {
			                    // 3. Create a JLabel to hold the icon
			                    picLabel.setIcon(null); 
		                    }
		                }
		            }
		        });

			 
			 
			DefaultListModel<String> model = (DefaultListModel<String>) jListOfSrcBMPFiles.getModel();

				
				model.addListDataListener(new ListDataListener() {
				    @Override
				    public void intervalAdded(ListDataEvent e) {
				        //System.out.println("Items added from index " + e.getIndex0() + " to " + e.getIndex1());
			            toggleJCheckBoxCopyImages.setEnabled(true);

				    }
	
				    @Override
				    public void intervalRemoved(ListDataEvent e) {
				        //System.out.println("Items removed from index " + e.getIndex0() + " to " + e.getIndex1());
				    	
				    	//if (e.get)
				    	ListModel<String> lisModel = (ListModel<String>) e.getSource();
				    	
				    	if (lisModel.getSize() < 1)
				    	{
				    		toggleJCheckBoxCopyImages.setSelected(false);
				    		toggleJCheckBoxCopyImages.setEnabled(false);
				    	}
				    	
				        
				    }
	
				    @Override
				    public void contentsChanged(ListDataEvent e) {
				        //System.out.println("Items changed from index " + e.getIndex0() + " to " + e.getIndex1());
				    }
				});
				 
			
		}


		
		{
			
			picLabel.setBounds(300, 200, 300, 300); // x, y, width, height
			panel.add(picLabel);			
			
		}





        // Make the frame visible
        frame.setVisible(true);
    }
	
	public static JTextField srcDriveTf = new JTextField("Z:");

	public static  JTextField srcDateFolderTf = new JTextField(CopyAndConvertImageFiles.getCurrentDate());
	
	public static 	JTextField srcClientFolderTf = new JTextField();

	public static 	JTextField destMainFolderTf = new JTextField(CopyAndConvertImageFiles.getDestMainFolder());

	public static	JTextField destClientFolderTf = new JTextField(CopyAndConvertImageFiles.getYY() + CopyAndConvertImageFiles.getLocation3Letters());

	// Create a button
	public static JButton loadButton = new JButton("Load Latest Src and Default Dest Folders");

	// Create a button
	//public static JButton loadPreviousClienButton = new JButton("Load Previous Client");

	
    public static  JList<String> jListOfSrcClientFolders = 
    		new JList<>(new DefaultListModel<String>()); // Create the JList with an array
	
    public static  JTable jTableOfSrcClientFolders = new JTable(1, 2);    
    
    
	public static JButton loadImagesButton = new JButton("Manually Load Images From Source Folder");

	
	public static JCheckBox toggleJCheckBoxCopyImages = new JCheckBox("Confirm Folders Before Copying");

	public static  JButton copyImagesButton = new JButton("Copy Images To Dest Folder");

	public static  JButton loadSrcClentFolder = new JButton("Load Src Clients");
	
	  // 1. Create a DefaultListModel (using generics for type safety)
    //public static DefaultListModel<String> listModel = new DefaultListModel<>();
	
    public static  JList<String> jListOfSrcBMPFiles = new JList<>(new DefaultListModel<String>()); // Create the JList with an array
	
	public static  JLabel picLabel = new JLabel();

	

}
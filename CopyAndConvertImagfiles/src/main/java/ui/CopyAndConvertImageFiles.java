package ui;

import javax.imageio.ImageIO;

import java.awt.Desktop;
import java.awt.image.BufferedImage;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.InputStream;
import java.io.IOException;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;


import java.io.FilenameFilter;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.Date;

public class CopyAndConvertImageFiles{



    public static void copyFilesToDestination (File sourceFile, File destinationFile) {
        // Define input and output file paths
        //File input = new File("input_image.bmp");
		File input  = sourceFile;
        
		//File output = new File("output_image.jpg");
		File output = destinationFile;
		
        try {
            // Read the BMP image into a BufferedImage object
            BufferedImage image = ImageIO.read(input);

            if (image == null) {
                System.out.println("Could not read image from " + input.getAbsolutePath());
                return;
            }
            
            // For some images, specifically those with Alpha channels, converting to
            // TYPE_INT_RGB can prevent issues when writing as JPG (which doesn't support alpha)
            if (image.getType() == BufferedImage.TYPE_INT_ARGB) {
                BufferedImage newBufferedImage = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_RGB);
                newBufferedImage.createGraphics().drawImage(image, 0, 0, null);
                image = newBufferedImage;
            }

            // Write the image to the destination as a JPG file
            boolean success = ImageIO.write(image, "jpg", output);

            if (success) {
                System.out.println("Successfully converted " + input.getName() + " to " + output.getName());
            } else {
                System.out.println("Error: No appropriate writer found for the 'jpg' format.");
            }

        } catch (IOException e) {
            System.err.println("An error occurred during file operation: " + e.getMessage());
            e.printStackTrace();
        }
    }






   // Filter to accept only files ending with ".bmp" (case-insensitive)
    private static final FilenameFilter BMP_FILTER = new FilenameFilter() {
        @Override
        public boolean accept(final File dir, final String name) {
            return name.toLowerCase().endsWith(".bmp");
        }
    };

 

    // Filter to accept only files ending which do not have an extension (no index of period .)
     private static final FilenameFilter FILE_NOT_HAVING_AN_EXTENSION_FILTER_AND_PROPRIETARY_VENDOR_DATA 
     = new FilenameFilter() {
         @Override
         public boolean accept(final File dir, final String name) {
        	 //file name starts with I and does not have period or ., that is does not have an extension
             if (name.toUpperCase().charAt(0) == 'I' && name.lastIndexOf('.') == -1)
            	 try {
                	 //If file name after I is an integer, no exception
            		 Integer.parseInt(name.substring(1));
            		 return true;
            	 }
             		catch (NumberFormatException e) {
             			return false; // Parsing failed, it is not an integer
             	}

             return false;
             
         }

         
     };

     
    
    
    public static List<File> getBmpFiles(String directoryPath) {
        File directory = new File(directoryPath);
        List<File> bmpFiles = new ArrayList<>();

        if (directory.isDirectory()) {
            // listFiles(FilenameFilter filter) returns an array of files matching the filter
            File[] files = directory.listFiles(BMP_FILTER);
            if (files != null) {
                for (File file : files) {
                    bmpFiles.add(file);
                }
            }
        }
        return bmpFiles;
    }

    

    public static File getFirstFileWhichDoesNotHaveAnExtension(String directoryPath) {
        File directory = new File(directoryPath);
        List<File> filesWhichDoNotHaveAnExtenstion = new ArrayList<>();

        if (directory.isDirectory()) {
            // listFiles(FilenameFilter filter) returns an array of files matching the filter
            File[] files = directory.listFiles(FILE_NOT_HAVING_AN_EXTENSION_FILTER_AND_PROPRIETARY_VENDOR_DATA);
            if (files != null) {
                for (File file : files) {
                	filesWhichDoNotHaveAnExtenstion.add(file);
                }
            }
        }
        if (filesWhichDoNotHaveAnExtenstion.size() > 0)
        	return filesWhichDoNotHaveAnExtenstion.get(0);
        else 
        	return null;
    }
    
   
    

    
    
    public static String extractClientIdFromVendorProprietaryBinaryFile(File proprietaryVendorDataFile)
    {

        try {
        		InputStream fis = new FileInputStream(proprietaryVendorDataFile);
                 
                //BufferedWriter writer = new BufferedWriter(new FileWriter(textFilePath))
        		StringBuffer clientIdBuffer = new StringBuffer();
        		int bytesToRead = 2500;
            
                byte[] byteDataOfFile = fis.readNBytes(bytesToRead);
                //int count = 0;
                String strBinaryDataOfFile = new String (byteDataOfFile);
                
                //System.out.println("Bytes from the file" +  strBinaryDataOfFile);
                
                
                String regexPattern = getYY() + getLocation3Letters() + "\\d{3}"; 
                
                Pattern pattern = Pattern.compile(regexPattern);
                
                Matcher matcher = pattern.matcher(strBinaryDataOfFile);
                
                if (matcher.find()) 
                       return matcher.group();
                
                /*
                // Read byte by byte
                while ((byteData = fis.read()) != -1 &&  count < 2000) 
                {
                    // Convert byte to 2-digit hex string
                    //String hex = String.format("%02X", byteData);
                	char character = (char) byteData;
                	clientIdBuffer.append(character);
                	//if (character1  == '2')
                    //	writer.write(character1);
                    
                    //count++;

                    // Optional: break lines every 16 bytes for readability
                    //if (count % 16 == 0) {
                        //writer.newLine();
                    //}
                }
                
                */
                
                

                //System.out.println("Conversion complete. Output saved to: " + textFilePath);

            } catch (IOException e) {
                System.err.println("I/O Error: " + e.getMessage());
            }    	
    	
        	return "";
    }
    

public static String getFileNameWithoutExtension(String fileName) {
    int lastDotIndex = fileName.lastIndexOf('.');
    if (lastDotIndex == -1) {
        return fileName; // No extension found
    }
    // Check if the dot is the first character (e.g., ".gitignore")
    if (lastDotIndex == 0) {
        return fileName; // Or return "" depending on desired behavior
    }
    
    // To handle paths, ensure the last dot is after the last directory separator
    int lastSeparatorIndex = Math.max(fileName.lastIndexOf('/'), fileName.lastIndexOf('\\'));
    if (lastSeparatorIndex > lastDotIndex) {
        return fileName; // The dot is part of a folder name, not an extension
    }

    return fileName.substring(0, lastDotIndex);
}

	public static String getCurrentTimeStamp() {
		return new SimpleDateFormat("YYYYMMdd_HHmmss").format(new Date());
	}


	public static String getCurrentDate() {
		return new SimpleDateFormat("YYYYMMdd").format(new Date());
	}

	public static String getYY() {
		return new SimpleDateFormat("YY").format(new Date());
	}
	
	public static String getDestMainFolder() {
		return destMainFolder;
	}

	public static String getLocation3Letters() {
		return location3Letters;
	}
	
	
	public static void copyImagesFromULSMachineToMachine(String fromPath, String toPath)
	{
		

       File directory = new File(toPath );

        // Check if the directory does not exist, then create it
        if (!directory.exists()) {
            boolean wasCreated = directory.mkdirs(); // Use mkdirs() to create parent directories too
            if (wasCreated) {
                System.out.println("Directory created: " + directory.getAbsolutePath());
            } else {
                System.out.println("Failed to create directory.");
            }
        } else {
            System.out.println("Directory already exists.");
        }


		
		
        List<File> files = getBmpFiles(fromPath);
		
		int index = 1;
		DecimalFormat df = new DecimalFormat("000"); 
		//String result; = df.format(number);
		
        System.out.println("Found " + files.size() + " BMP files:");
        for (File file : files) {

			copyFilesToDestination (file, new File (toPath + "/" 
													+ df.format(index++)
													+ "_"  
													+ getCurrentTimeStamp() 
													+ "_"  
													+ getFileNameWithoutExtension(file.getName())
													+ ".jpg"
													) );
            System.out.println(file.getName());
			System.out.println( getFileNameWithoutExtension(file.getName()));	
			
        }
	}
	

    public static void main(String[] args) {
		 // Replace with your folder path
        String sourceFolderPath =   args[0];    //"./path/to/source/folder"; 
        String destinationFolderPath =   destMainFolder + "/" + args[1];    //"./path/to/destination/folder"; 
		
		copyImagesFromULSMachineToMachine(sourceFolderPath, destinationFolderPath);
    }

	private static String destMainFolder = "A:/Images";

	private static String location3Letters = "SUR";



}

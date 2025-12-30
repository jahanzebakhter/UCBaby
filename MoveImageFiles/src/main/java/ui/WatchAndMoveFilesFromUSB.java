package ui;

import java.time.Instant;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static java.nio.file.StandardCopyOption.REPLACE_EXISTING;

import java.io.FilenameFilter;
import java.util.ArrayList;
import java.util.List;
import java.util.Date;

import java.util.concurrent.*;

public class WatchAndMoveFilesFromUSB {

    private static ScheduledExecutorService scheduler;	
	
    private static String s_destinationFolderPath;
    private static String s_sourceFolderPath;
    
	public static void endTasks()  {
		scheduler.shutdown();
		
	}

    public static void setSourceFolderPath (String sourceFolderPath ) {
    	s_sourceFolderPath = sourceFolderPath;
    }
    		
    		
    		
    public static void setDestinationFolderPath (String destinationFolderPath)  {
    	s_destinationFolderPath = destinationFolderPath;
    }

	
	
    public static void startTasks(String sourceFolderPath, String destinationFolderPath, String secondDestinationFolder)  {
		
    	s_sourceFolderPath = sourceFolderPath;
    	s_destinationFolderPath = destinationFolderPath;
		
        scheduler = Executors.newScheduledThreadPool(1);

        Runnable task = () -> 
		{
			WatchAndMoveFilesSwingUI.appendLog( "Running periodic task: ");
			// get current image files from source folder
			List<File> srcFiles = getImageFiles(s_sourceFolderPath);

			
			//only if files are found then proceed with moving the files and creating destination directory
			if (srcFiles == null || srcFiles.size() < 1)
			{
				return;
			}
			WatchAndMoveFilesSwingUI.appendLog( "Number of Image Files: " + srcFiles.size());	
			
			
			String clientIdInFile = srcFiles.get(0).getName().substring(0,
					srcFiles.get(0).getName().indexOf('_') == -1 ? srcFiles.get(0).getName().length() : srcFiles.get(0).getName().indexOf('_') ) ;
			
			
			File destClientSpecificDirectory = new File(s_destinationFolderPath  + "/" + clientIdInFile + "_"+ getCurrentTimeStamp());

			WatchAndMoveFilesSwingUI.appendLog("Dest. Client Folder: " + destClientSpecificDirectory.getAbsolutePath() );

			// Check if the directory does not exist, then create it
			if (!destClientSpecificDirectory.exists()) 
			{
				if (destClientSpecificDirectory.mkdirs() ) 
				{
					WatchAndMoveFilesSwingUI.appendLog("Folder created: " );
				} 
				else 
				{
					WatchAndMoveFilesSwingUI.appendLog("Dest. Folder Failed to create ");
					return;
				}
			} 
			else 
			{
				WatchAndMoveFilesSwingUI.appendLog("Dest. Client Folder already exists." );
			}
			

			int filesCopied = 0;
			for (File srcfile : srcFiles) 
			{
				//System.out.println(srcfile.getName());
				//System.out.println( srcfile.getAbsolutePath());	
				
				Path sourcePath = Paths.get( srcfile.getAbsolutePath());
				Path destinationPath = Paths.get(destClientSpecificDirectory.getAbsolutePath() + "/" + srcfile.getName());

				try 
				{
					// Move the file
					Files.move(sourcePath, destinationPath, REPLACE_EXISTING);
					WatchAndMoveFilesSwingUI.appendLog("File moved successfully!  " + srcfile.getName());
					filesCopied ++;
					
				} 
				catch (IOException e) 
				{
					e.printStackTrace();
					WatchAndMoveFilesSwingUI.appendLog("Failed to move file.  " + srcfile.getAbsolutePath());
				}
				
		
			}
			
			WatchAndMoveFilesSwingUI.appendLog("Total Files Moved" + filesCopied);


			// if any files were copeid
			if (filesCopied < 1)
				return;
				
			// inform the UI that files have been copied
			WatchAndMoveFilesSwingUI.filesCopiedToDestination(destClientSpecificDirectory.getAbsolutePath());
			
			
			if (secondDestinationFolder == null || secondDestinationFolder.length() < 1)
			{
				return;
			}
			
			File secondDestClientSpecificFolder = 
					new File(secondDestinationFolder  + "/" + destClientSpecificDirectory.getName());

			WatchAndMoveFilesSwingUI.appendLog("Dest. 2nd Client Folder: " + secondDestClientSpecificFolder.getAbsolutePath() );

			if (secondDestClientSpecificFolder.exists()) 
			{
				WatchAndMoveFilesSwingUI.appendLog("Dest. 2nd Client Folder already exists." );
					return;
			}

			 try
			 {
			 // Make same client folder
			 Files.copy(Paths.get(destClientSpecificDirectory.getAbsolutePath()), 
			 		Paths.get(secondDestClientSpecificFolder.getAbsolutePath()) );


			   File[] listOfClientDestFiles = destClientSpecificDirectory.listFiles(); // Returns null if the path is not a directory

				
				for (File fileClientDestFile : listOfClientDestFiles) 
				{
					if (fileClientDestFile.isFile()) 
						Files.copy(Paths.get(destClientSpecificDirectory.getAbsolutePath()+ "/" + fileClientDestFile.getName()), 
							Paths.get(secondDestClientSpecificFolder.getAbsolutePath() + "/" + fileClientDestFile.getName()) );

				}


			 }
			catch (Exception e)
			{
				e.printStackTrace();
				WatchAndMoveFilesSwingUI.appendLog("Failed to copy files to destination" );
				WatchAndMoveFilesSwingUI.appendLog("1st Destination Folder: " + destClientSpecificDirectory.getAbsolutePath());
				WatchAndMoveFilesSwingUI.appendLog("2nd Destination Folder: " + secondDestClientSpecificFolder.getAbsolutePath());
				
			}
				
			
			
		};
		
		



		

        // Schedule the task to run every 2 seconds, starting immediately
        ScheduledFuture<?> taskHandle = scheduler.scheduleWithFixedDelay(
            task,        // The task to execute
            2,           // Initial delay
            2,           // Period between executions
            TimeUnit.SECONDS // Time unit for the parameters
        );

        
        
        // In a real application, the main thread would continue working.
        // For this example, we wait a bit and then cancel the task.
        //Thread.sleep(10000); 
        
        //taskHandle.cancel(false); // Stop the periodic execution
        //System.out.println("Task cancelled. Shutting down the executor.");
        //scheduler.shutdown();
    }



    
    
    
    


    public static List<File> getImageFiles(String directoryPath) {
        File directory = new File(directoryPath);
        List<File> imageFilesList = new ArrayList<>();

		//System.out.println("Src Directory Absolutle Path: "  + directory.getAbsolutePath());

        if (directory.isDirectory()) {
        	WatchAndMoveFilesSwingUI.appendLog( "Source Folder Found: " + directory.getAbsolutePath());			
			// Delay before getting all the files. To let the USB drive settle before moving files
        }
        else
        {
        	WatchAndMoveFilesSwingUI.appendLog( "Source Folder Not Found: " + directory.getAbsolutePath());			
        	return null;
        }
        	
        try {
			// Pause the current thread for 3000 milliseconds (3 seconds)
			Thread.sleep(3000); 
			// In modern Java (JDK 19+), you can also use:
			// Thread.sleep(Duration.ofSeconds(3));
		} catch (InterruptedException e) {
			// Handle the interruption, e.g., restore the interrupt status
			Thread.currentThread().interrupt(); 
			System.out.println("Main thread was interrupted!");
		}

        // listFiles(FilenameFilter filter) returns an array of files matching the filter

		File[] txtFiles = directory.listFiles(TEXT_FILTER);
        if (txtFiles != null && txtFiles.length > 0) {
           		WatchAndMoveFilesSwingUI.appendLog("Trigger Text File Found: " + txtFiles[0].getName()  );			
        }
        else
        {
       			WatchAndMoveFilesSwingUI.appendLog("Trigger Text File Not Found: " );
       			return null;
        	
        }
        	

        // listFiles(FilenameFilter filter) returns an array of files matching the filter
		File[] imageFileArray = directory.listFiles(IMAGE_FILTER);
		if (imageFileArray != null) {
			for (File file : imageFileArray) {
				imageFilesList.add(file);
			}
		}

    
        WatchAndMoveFilesSwingUI.appendLog( "Found Images: " + imageFilesList.size());  
        return imageFilesList;
    }



   // Filter to accept only files ending with "image extensions" (case-insensitive)
    private static final FilenameFilter IMAGE_FILTER = new FilenameFilter() {
        @Override
        public boolean accept(final File dir, final String name) {
            return 
				name.toLowerCase().endsWith(".bmp") ||
				name.toLowerCase().endsWith(".jpg") ||
				name.toLowerCase().endsWith(".jpeg")||
				name.toLowerCase().endsWith(".png")||
				name.toLowerCase().endsWith(".gif")||
				name.toLowerCase().endsWith(".tiff")||
				name.toLowerCase().endsWith(".svg")||
				name.toLowerCase().endsWith(".tif");
        }
    };


   // Filter to accept only files ending with ultrasound txt files (case-insensitive)
    private static final FilenameFilter TEXT_FILTER = new FilenameFilter() {
        @Override
        public boolean accept(final File dir, final String name) {
            return 
				name.toLowerCase().endsWith("ultrasoundimages.txt");
        }
    };


public static String getCurrentTimeStamp() {
		return new SimpleDateFormat("yyyyMMdd__HHmmss").format(new Date());
	}

}

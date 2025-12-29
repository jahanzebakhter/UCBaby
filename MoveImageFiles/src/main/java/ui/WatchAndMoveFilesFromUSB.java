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
    public static void main(String[] args) throws InterruptedException {
		
		String sourceFolderPath =   args[0];    //"./path/to/source/folder"; 
        String destinationFolderPath = args[1]  ;  //"./path/to/destination/folder"; 
		
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

        Runnable task = () -> 
		{
			//System.out.println("Running periodic task: " + System.currentTimeMillis());
			// get current image files from source folde
			List<File> srcFiles = getImageFiles(sourceFolderPath);

			System.out.println( "Number of Image Files: " + srcFiles.size() + "   Timestamp:" + Instant.now());	


		


			
			//only if files are found then proceed with moving the files and creating destination directory
			if (srcFiles.size() > 0)
			{
			   File destDirectory = new File(destinationFolderPath  + "/" + getCurrentTimeStamp());

				// Check if the directory does not exist, then create it
				if (!destDirectory.exists()) {
					boolean wasCreated = destDirectory.mkdirs(); // Use mkdirs() to create parent directories too
					if (wasCreated) {
						System.out.println("Directory created: " + destDirectory.getAbsolutePath());
					} else {
						System.out.println("Failed to create directory.");
					}
				} else {
					System.out.println("Directory already exists.");
				}
				
				
				for (File srcfile : srcFiles) {

					//System.out.println(srcfile.getName());
					//System.out.println( srcfile.getAbsolutePath());	

					
					Path sourcePath = Paths.get( srcfile.getAbsolutePath());
					Path destinationPath = Paths.get(destDirectory.getAbsolutePath() + "/" + srcfile.getName());

					try {
						// Move the file
						Files.move(sourcePath, destinationPath, REPLACE_EXISTING);
						System.out.println("File moved successfully!  " + srcfile.getAbsolutePath());
					} catch (IOException e) {
						e.printStackTrace();
						System.err.println("Failed to move file.");
					}
					
			
			}
				
				
				
			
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
			//System.out.println(" It is a directory ");			
			// Delay before getting all the files. To let the USB drive settle before moving files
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

			boolean hasTextFileIndicatingImages = false;
            // listFiles(FilenameFilter filter) returns an array of files matching the filter

			File[] txtFiles = directory.listFiles(TEXT_FILTER);
            if (txtFiles != null) {
                for (File file : txtFiles) {
                    hasTextFileIndicatingImages = true;
                }
            }

			if (hasTextFileIndicatingImages)
			{
            // listFiles(FilenameFilter filter) returns an array of files matching the filter
					File[] imageFileArray = directory.listFiles(IMAGE_FILTER);
					if (imageFileArray != null) {
						for (File file : imageFileArray) {
							imageFilesList.add(file);
						}
					}
			}


        }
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
		return new SimpleDateFormat("YYYY-MM-dd___HH-mm-ss").format(new Date());
	}

}

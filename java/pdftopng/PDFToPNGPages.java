import com.pspdfkit.api.PSPDFKit;
import com.pspdfkit.api.PSPDFKitInitializeException;
import com.pspdfkit.api.PdfDocument;
import com.pspdfkit.api.PdfPage;
import com.pspdfkit.api.providers.FileDataProvider;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * Converts a PDF document into per-page PNG images using PSPDFKit for Java.
 *
 * <h2>What this program does</h2>
 * <ul>
 *   <li>Reads an input PDF path from the first command-line argument.</li>
 *   <li>Opens the PDF with PSPDFKit.</li>
 *   <li>Renders each page to a {@link BufferedImage}.</li>
 *   <li>Writes each page as a PNG file named {@code page-<i>.png} into the same directory as the input PDF.</li>
 * </ul>
 *
 * <h2>Usage</h2>
 * <pre>
 *   java PDFToPNGPages "/path/to/document.pdf"
 * </pre>
 *
 * <h2>Installing PSPDFKit (Gradle)</h2>
 * <p>
 * PSPDFKit is a commercial SDK. Obtain the PSPDFKit for Java SDK and credentials from PSPDFKit.
 * Then add the PSPDFKit Maven repository (and Maven Central) to your {@code build.gradle}:
 * </p>
 * <pre>
 * repositories {
 *     mavenCentral()
 *     maven {
 *         url 'https://my.pspdfkit.com/maven/'
 *     }
 * }
 * </pre>
 *
 * <p>
 * Next, add the PSPDFKit dependency coordinates for your SDK version as documented by PSPDFKit.
 * (Artifact name/version can vary depending on your PSPDFKit package/version.)
 * </p>
 *
 * <h2>Runtime notes</h2>
 * <ul>
 *   <li>Initialize PSPDFKit once before using the API (this sample uses {@link PSPDFKit#initializeTrial()} for trial mode).</li>
 *   <li>Some PSPDFKit distributions may require native libraries to be present on the library path; follow PSPDFKit’s docs for your version.</li>
 * </ul>
 */
public class PDFToPNGPages {

    public static void main(String[] args) throws Exception {
        // 1) Read the input PDF path from the first CLI argument.
        // Example:
        //   java PDFToPNGPages "/path/to/doc.pdf"
        if (args.length < 1 || args[0] == null || args[0].isBlank()) {
            System.err.println("Usage: java PDFToPNGPages <input-pdf-path>");
            System.exit(2);
        }

        // 2) Initialize PSPDFKit once before opening/rendering any documents.
        initializePSPDFKit();

        long startMs = System.currentTimeMillis();

        File inputFile = new File(args[0]);
        if (!inputFile.exists() || !inputFile.isFile()) {
            throw new IllegalArgumentException("Input file does not exist or is not a file: " + inputFile.getAbsolutePath());
        }

        // 3) Output images are written next to the input file (same directory).
        File outputDir = inputFile.getParentFile();
        if (outputDir == null) {
            // This can happen if the input path has no parent (rare).
            outputDir = new File(".").getAbsoluteFile();
        }

        // 4) Open the PDF, iterate pages, render each page, and write a PNG per page.
        //    Files will be named: page-<i>.png where i is the 0-based page index.
        try (PdfDocument document = PdfDocument.open(new FileDataProvider(inputFile))) {
            int pageCount = document.getPageCount();
            System.out.println("Document: " + inputFile.getAbsolutePath());
            System.out.println("Pages: " + pageCount);
            System.out.println("Output directory: " + outputDir.getAbsolutePath());

            for (int i = 0; i < pageCount; i++) {
                // Render the page into a BufferedImage.
                PdfPage page = document.getPage(i);
                BufferedImage bufferedImage = page.renderPage();

                // Create output file path in the same directory as the input PDF.
                File outputFile = new File(outputDir, "page-" + i + ".png");
                System.out.println("Rendering page " + i + " -> " + outputFile.getAbsolutePath());

                // Write the rendered image as PNG.
                ImageIO.write(bufferedImage, "png", outputFile);
            }
        }

        System.out.println("Time taken: " + (System.currentTimeMillis() - startMs) + "ms");
    }

    private static void initializePSPDFKit() throws PSPDFKitInitializeException {
        // Initializes PSPDFKit in trial mode. This must be called before using PSPDFKit APIs.
        PSPDFKit.initializeTrial();
    }
}

package com.japapohns.japapohnsapi.Receipt;

import javax.print.PrintService;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.util.List;
import java.awt.*;
import java.awt.print.*;

/**
 * Handle printing of receipt text.
 */
public class ReceiptPrinter {

    /**
     * Set up print job and print each line of receipt.
     *
     * @param printer selected printer
     * @param lines receipt text
     * @throws PrinterException if printing fails
     */
    public static void printText(PrintService printer, List<String> lines) throws PrinterException {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setPrintService(printer);
        job.setJobName("Japa Pohn's Receipt");

        job.setPrintable((Graphics g, PageFormat pf, int pageIndex) -> {
            if (pageIndex > 0) {
                return Printable.NO_SUCH_PAGE;
            }

            Graphics2D g2 = (Graphics2D) g;
            g2.translate(pf.getImageableX(), pf.getImageableY());
            g2.setFont(new Font("Monospaced", Font.PLAIN, 12));

            int y = 20;

            for (String line : lines) {
                g2.drawString(line, 10, y);
                y += g2.getFontMetrics().getHeight();
            }

            return Printable.PAGE_EXISTS;
        });

        job.print();
    }
}
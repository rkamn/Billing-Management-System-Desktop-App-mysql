package in.lightbits.billingmanagementsystem;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InvoiceNumberGeneratorTest {
    @TempDir
    Path tempDirectory;

    @Test
    void generatesConsecutiveInvoiceNumbers() throws Exception {
        Path counterFile = tempDirectory.resolve("invoice-counter.txt");

        String first = InvoiceNumberGenerator.generateInvoiceNumber(counterFile.toString());
        String second = InvoiceNumberGenerator.generateInvoiceNumber(counterFile.toString());

        assertEquals(LocalDate.now().getYear() + "000001", first);
        assertEquals(LocalDate.now().getYear() + "000002", second);
        assertEquals("2", Files.readString(counterFile).trim());
    }
}

package com.p1.notificationservice.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;

import com.p1.notificationservice.messaging.OrderConfirmedEvent;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.springframework.stereotype.Service;

@Service
public class InvoicePdfService {

    public byte[] createInvoice(OrderConfirmedEvent event) {
        try (PDDocument document = new PDDocument();
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            int itemIndex = 0;
            boolean totalWritten = false;
            do {
                PDPage page = new PDPage(PDRectangle.LETTER);
                document.addPage(page);

                try (PDPageContentStream content =
                             new PDPageContentStream(document, page)) {
                    writeLine(content, 50, 740, "INVOICE", 18, true);
                    writeLine(content, 50, 710,
                            "Order #" + event.orderId(), 12, false);
                    writeLine(content, 50, 690,
                            "Customer: " + event.email(), 12, false);
                    writeLine(content, 50, 660,
                            "Product                         Qty       Unit price       Line total",
                            10, true);

                    float y = 640;
                    while (itemIndex < event.items().size() && y >= 120) {
                        OrderConfirmedEvent.OrderLine item =
                                event.items().get(itemIndex++);
                        String line = String.format(
                                "%s  |  %d  |  %s  |  %s",
                                item.productName(),
                                item.quantity(),
                                money(item.unitPrice()),
                                money(item.lineTotal()));
                        writeLine(content, 50, y, line, 10, false);
                        y -= 18;
                    }

                    if (itemIndex == event.items().size() && y >= 100) {
                        writeLine(content, 50, y - 16,
                                "Total: " + money(event.totalAmount()),
                                12, true);
                        totalWritten = true;
                    }
                }
            } while (itemIndex < event.items().size() || !totalWritten);

            document.save(output);
            return output.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("Could not generate invoice PDF", e);
        }
    }

    private void writeLine(
            PDPageContentStream content,
            float x,
            float y,
            String value,
            int size,
            boolean bold) throws IOException {
        content.beginText();
        content.setFont(
                bold ? PDType1Font.HELVETICA_BOLD : PDType1Font.HELVETICA,
                size);
        content.newLineAtOffset(x, y);
        content.showText(value.replaceAll("[^\\x20-\\x7E]", " "));
        content.endText();
    }

    private String money(BigDecimal amount) {
        return amount.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString();
    }
}

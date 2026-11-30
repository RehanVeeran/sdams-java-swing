package sdams.ui.student;

import java.awt.Component;
import javax.swing.JOptionPane;
import javax.swing.JTextArea;
import sdams.model.Payment;

/** Extra feature: payment receipt popup. */
public final class ReceiptDialog {
    private ReceiptDialog() { }

    public static void show(Component parent, Payment p, String studentName, String classInfo) {
        String text = "========= SDAMS PAYMENT RECEIPT =========\n"
                + "Payment ID  : " + p.getId() + "\n"
                + "Booking ID  : " + p.getBookingId() + "\n"
                + "Student     : " + studentName + "\n"
                + "Class       : " + classInfo + "\n"
                + "Date        : " + p.getDate() + "\n"
                + "Method      : " + p.getMethod() + "\n"
                + "Amount paid : RM " + String.format("%.2f", p.getAmount()) + "\n"
                + "Status      : " + p.getStatus() + "\n"
                + "=========================================";
        JTextArea area = new JTextArea(text);
        area.setEditable(false);
        area.setFont(new java.awt.Font(java.awt.Font.MONOSPACED, java.awt.Font.PLAIN, 13));
        JOptionPane.showMessageDialog(parent, area, "Receipt", JOptionPane.INFORMATION_MESSAGE);
    }
}

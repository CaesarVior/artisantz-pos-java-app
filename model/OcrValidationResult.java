package model;

public record OcrValidationResult(
        boolean valid,
        boolean ocrUnreadable,
        String message,
        boolean recipientOk,
        boolean dateOk,
        boolean amountOk,
        String parsedRecipient,
        String parsedDate,
        Long parsedAmount) {

    public String summaryDetail() {
        StringBuilder sb = new StringBuilder();
        sb.append(message == null || message.isBlank()
                ? (valid ? "Bukti transfer valid." : "Bukti transfer tidak valid.")
                : message);
        sb.append("\n\nHasil Pengecekan:");
        sb.append("\n- Penerima: ").append(recipientOk ? "OK" : "Tidak cocok");
        if (parsedRecipient != null && !parsedRecipient.isBlank()) {
            sb.append(" (").append(parsedRecipient).append(")");
        }
        sb.append("\n- Tanggal: ").append(dateOk ? "OK" : "Tidak cocok");
        if (parsedDate != null && !parsedDate.isBlank()) {
            sb.append(" (").append(parsedDate).append(")");
        }
        sb.append("\n- Nominal: ").append(amountOk ? "OK" : "Tidak cocok");
        if (parsedAmount != null) {
            sb.append(" (Rp ").append(parsedAmount).append(")");
        }
        return sb.toString();
    }
}

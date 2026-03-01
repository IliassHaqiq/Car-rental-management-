package ma.fstm.ilisi.location.service;

import ma.fstm.ilisi.location.model.Location;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;

import java.io.File;
import java.io.IOException;
import java.time.format.DateTimeFormatter;

public class FactureService {

    public void exporterFacturePdf(Location l, File outFile) throws IOException {
        if (l == null) throw new IllegalArgumentException("Location null");
        if (outFile == null) throw new IllegalArgumentException("Fichier de sortie null");

        DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);

            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                float margin = 50;
                float y = 780;

                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA_BOLD, 18);
                cs.newLineAtOffset(margin, y);
                cs.showText("FACTURE - Location #" + l.getId());
                cs.endText();

                y -= 40;

                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA, 12);
                cs.newLineAtOffset(margin, y);

                String client = l.getClient().getName();
                String veh = l.getVehicule().getMatricule() + " - " + l.getVehicule().getMarque() + " " + l.getVehicule().getModele();

                cs.showText("Client: " + client); cs.newLineAtOffset(0, -18);
                cs.showText("Vehicule: " + veh); cs.newLineAtOffset(0, -18);
                cs.showText("Statut: " + l.getStatut()); cs.newLineAtOffset(0, -18);
                cs.showText("Date debut: " + l.getDateDebut().format(df)); cs.newLineAtOffset(0, -18);
                cs.showText("Date fin:   " + l.getDateFin().format(df)); cs.newLineAtOffset(0, -18);

                String dr = (l.getDateRetour() == null) ? "-" : l.getDateRetour().format(df);
                cs.showText("Date retour: " + dr); cs.newLineAtOffset(0, -24);

                cs.setFont(PDType1Font.HELVETICA_BOLD, 12);
                cs.showText("Montant location: " + String.format("%.2f", l.getMontantTotal())); cs.newLineAtOffset(0, -18);
                cs.setFont(PDType1Font.HELVETICA, 12);
                cs.showText("Penalite retard:  " + String.format("%.2f", l.getPenaliteRetard())); cs.newLineAtOffset(0, -18);
                cs.showText("Coefficient retard: " + String.format("%.2f", l.getCoefRetard())); cs.newLineAtOffset(0, -18);

                cs.setFont(PDType1Font.HELVETICA_BOLD, 14);
                cs.showText("TOTAL A PAYER: " + String.format("%.2f", l.getTotalAPayer()));
                cs.endText();
            }

            doc.save(outFile);
        }
    }
}

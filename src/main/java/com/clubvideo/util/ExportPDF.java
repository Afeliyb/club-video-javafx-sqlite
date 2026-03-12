package com.clubvideo.util;

import com.clubvideo.model.*;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import com.itextpdf.text.pdf.draw.LineSeparator;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ExportPDF {

    private static final BaseColor BLEU_ACCENT = new BaseColor(56, 189, 248);
    private static final BaseColor BLANC       = BaseColor.WHITE;
    private static final BaseColor GRIS_CLAIR  = new BaseColor(192, 204, 224);

    public static File exportAbonnes(List<Abonne> abonnes) throws Exception {
        File file = new File(System.getProperty("user.home") + "/Desktop/rapport_abonnes_" + LocalDate.now() + ".pdf");
        Document doc = new Document(PageSize.A4, 40, 40, 60, 40);
        PdfWriter.getInstance(doc, new FileOutputStream(file));
        doc.open();
        addHeader(doc, "RAPPORT — ABONNÉS DU CLUB", "Total : " + abonnes.size() + " abonné(s)");
        PdfPTable table = createTable(4, new float[]{0.8f,2.5f,2.5f,1.2f}, new String[]{"N°","Nom","Adresse","Quota"});
        for (Abonne a : abonnes)
            addRow(table, String.valueOf(a.getNAbonne()), a.getNomAbonne(),
                   a.getAdresseAbonne()!=null?a.getAdresseAbonne():"-", a.getQuotaText());
        doc.add(table);
        addFooter(doc);
        doc.close();
        return file;
    }

    public static File exportLocations(List<Location> locations) throws Exception {
        File file = new File(System.getProperty("user.home") + "/Desktop/rapport_locations_" + LocalDate.now() + ".pdf");
        Document doc = new Document(PageSize.A4.rotate(), 40, 40, 60, 40);
        PdfWriter.getInstance(doc, new FileOutputStream(file));
        doc.open();
        addHeader(doc, "RAPPORT — LOCATIONS EN COURS", "Total : " + locations.size() + " location(s) active(s)");
        PdfPTable table = createTable(5, new float[]{2f,1f,2.5f,1.5f,1f},
            new String[]{"Abonné","Cassette","Titre","Date","Jours"});
        for (Location l : locations)
            addRow(table, l.getNomAbonne(), String.valueOf(l.getNCassette()),
                   l.getTitreCassette()!=null?l.getTitreCassette():"-",
                   l.getDateLocation()!=null?l.getDateLocation().toString():"-",
                   l.getJoursText());
        doc.add(table);
        addFooter(doc);
        doc.close();
        return file;
    }

    public static File exportCassettes(List<Cassette> cassettes) throws Exception {
        File file = new File(System.getProperty("user.home") + "/Desktop/rapport_cassettes_" + LocalDate.now() + ".pdf");
        Document doc = new Document(PageSize.A4, 40, 40, 60, 40);
        PdfWriter.getInstance(doc, new FileOutputStream(file));
        doc.open();
        int dispo = (int) cassettes.stream().filter(Cassette::isDisponible).count();
        addHeader(doc, "RAPPORT — INVENTAIRE CASSETTES",
            "Total : " + cassettes.size() + "  |  Disponibles : " + dispo + "  |  Louées : " + (cassettes.size()-dispo));
        PdfPTable table = createTable(4, new float[]{0.8f,2.5f,1.5f,1.5f},
            new String[]{"N°","Titre","Prix","Disponible"});
        for (Cassette c : cassettes)
            addRow(table, String.valueOf(c.getNCassette()),
                   c.getTitreName()!=null?c.getTitreName():"-",
                   c.getPrixFormatted(), c.isDisponible()?"Oui":"Non");
        doc.add(table);
        addFooter(doc);
        doc.close();
        return file;
    }

    private static void addHeader(Document doc, String titre, String sub) throws DocumentException {
        Font f1 = new Font(Font.FontFamily.HELVETICA, 9, Font.BOLD, BLEU_ACCENT);
        Font f2 = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD, BLEU_ACCENT);
        Font f3 = new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL, GRIS_CLAIR);
        Paragraph brand = new Paragraph("VIDEOCLUB PRO  —  ESGIS", f1);
        brand.setSpacingAfter(6); doc.add(brand);
        Paragraph t = new Paragraph(titre, f2);
        t.setSpacingAfter(4); doc.add(t);
        Paragraph s = new Paragraph(sub, f3);
        s.setSpacingAfter(4); doc.add(s);
        Paragraph d = new Paragraph("Généré le " + LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")), f3);
        d.setSpacingAfter(16); doc.add(d);
        doc.add(new Chunk(new LineSeparator(1,100,BLEU_ACCENT,Element.ALIGN_LEFT,-2)));
        doc.add(Chunk.NEWLINE);
    }

    private static PdfPTable createTable(int cols, float[] widths, String[] headers) throws DocumentException {
        PdfPTable t = new PdfPTable(cols);
        t.setWidthPercentage(100); t.setWidths(widths); t.setSpacingBefore(14);
        Font hf = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, BLANC);
        for (String h : headers) {
            PdfPCell c = new PdfPCell(new Phrase(h, hf));
            c.setBackgroundColor(new BaseColor(13,32,53));
            c.setPadding(9); c.setBorderColor(new BaseColor(26,58,92)); c.setBorderWidth(0.5f);
            t.addCell(c);
        }
        return t;
    }

    private static void addRow(PdfPTable table, String... vals) {
        Font rf = new Font(Font.FontFamily.HELVETICA, 9, Font.NORMAL, GRIS_CLAIR);
        int row = table.getRows().size();
        BaseColor bg = (row%2==0) ? new BaseColor(8,15,30) : new BaseColor(10,20,37);
        for (String v : vals) {
            PdfPCell c = new PdfPCell(new Phrase(v!=null?v:"-", rf));
            c.setBackgroundColor(bg); c.setPadding(8);
            c.setBorderColor(new BaseColor(13,26,45)); c.setBorderWidth(0.5f);
            table.addCell(c);
        }
    }

    private static void addFooter(Document doc) throws DocumentException {
        doc.add(Chunk.NEWLINE);
        doc.add(new Chunk(new LineSeparator(0.5f,100,new BaseColor(26,58,92),Element.ALIGN_LEFT,-2)));
        Font ff = new Font(Font.FontFamily.HELVETICA, 8, Font.NORMAL, new BaseColor(78,96,128));
        Paragraph fp = new Paragraph(
            "VideoClub Pro  •  ESGIS 2025-2026  •  DA & IABD  •  Groupe : AFELI, ADANDJI, DIALLO, DOE-BRUCE  •  Encadreur : M. AKANATE", ff);
        fp.setAlignment(Element.ALIGN_CENTER); fp.setSpacingBefore(8);
        doc.add(fp);
    }
}

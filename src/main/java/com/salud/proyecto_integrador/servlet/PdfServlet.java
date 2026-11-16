package com.salud.proyecto_integrador.servlet;

import com.itextpdf.kernel.colors.Color;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.HorizontalAlignment;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.itextpdf.layout.properties.VerticalAlignment;
import com.salud.proyecto_integrador.dao.EvaluacionClinicaDAO;
import com.salud.proyecto_integrador.dao.PrescripcionDAO;
import com.salud.proyecto_integrador.dao.MedicamentoDAO;
import com.salud.proyecto_integrador.dao.PacienteDAO;
import com.salud.proyecto_integrador.dao.AlertaClinicaDAO;
import com.salud.proyecto_integrador.model.EvaluacionClinica;
import com.salud.proyecto_integrador.model.Prescripcion;
import com.salud.proyecto_integrador.model.Medicamento;
import com.salud.proyecto_integrador.model.Paciente;
import com.salud.proyecto_integrador.model.AlertaClinica;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@WebServlet(name = "PdfServlet", urlPatterns = {"/pdf"})
public class PdfServlet extends HttpServlet {

    private final EvaluacionClinicaDAO evalDAO = new EvaluacionClinicaDAO();
    private final PrescripcionDAO prescDAO = new PrescripcionDAO();
    private final MedicamentoDAO medDAO = new MedicamentoDAO();
    private final PacienteDAO pacienteDAO = new PacienteDAO();
    private final AlertaClinicaDAO alertaDAO = new AlertaClinicaDAO();

    // ===== Paleta de colores del reporte =====
    private static final DeviceRgb COLOR_PRIMARY   = new DeviceRgb(21, 87, 132);   // azul institucional
    private static final DeviceRgb COLOR_ACCENT    = new DeviceRgb(12, 58, 92);    // acento más oscuro
    private static final DeviceRgb COLOR_HEADER_BG = new DeviceRgb(230, 238, 245); // fondo cabeceras de tabla
    private static final DeviceRgb COLOR_ZEBRA     = new DeviceRgb(248, 250, 252); // filas alternas
    private static final DeviceRgb COLOR_BORDE     = new DeviceRgb(210, 215, 222); // bordes suaves
    private static final DeviceRgb COLOR_MUTED     = new DeviceRgb(120, 120, 120); // texto secundario

    private static final Border BORDER = new SolidBorder(COLOR_BORDE, 0.75f);

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) action = "evaluacion";

        if ("evaluacion".equals(action)) {
            Integer idEvaluacion = Integer.parseInt(req.getParameter("id"));
            byte[] pdfBytes = generarReportePdf(idEvaluacion);

            resp.setContentType("application/pdf");
            resp.setContentLength(pdfBytes.length);
            resp.setHeader("Content-Disposition", "inline; filename=\"reporte_evaluacion_" + idEvaluacion + ".pdf\"");
            resp.getOutputStream().write(pdfBytes);
        }
    }

    public byte[] generarReportePdf(Integer idEvaluacion) throws IOException {
        EvaluacionClinica evaluacion = evalDAO.buscarPorId(idEvaluacion);
        if (evaluacion == null) {
            throw new IllegalArgumentException("Evaluación no encontrada");
        }

        Paciente paciente = pacienteDAO.buscarPorId(evaluacion.getIdPaciente());
        List<Prescripcion> prescripciones = prescDAO.listarPorEvaluacion(idEvaluacion);
        List<AlertaClinica> alertas = alertaDAO.listarPorPaciente(evaluacion.getIdPaciente());
        return generarPdfEvaluacion(evaluacion, paciente, prescripciones, alertas);
    }

    private byte[] generarPdfEvaluacion(EvaluacionClinica eval, Paciente paciente, List<Prescripcion> prescripciones, List<AlertaClinica> alertas) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfWriter writer = new PdfWriter(baos);
        PdfDocument pdf = new PdfDocument(writer);
        Document doc = new Document(pdf);

        String fechaGeneracion = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));

        // ===== ENCABEZADO / MEMBRETE =====
        Table headerBar = new Table(UnitValue.createPercentArray(new float[]{60, 40}));
        headerBar.setWidth(UnitValue.createPercentValue(100));

        Cell celdaLogo = new Cell()
                .add(new Paragraph("NurseLogic").setBold().setFontSize(18).setFontColor(ColorConstants.WHITE))
                .add(new Paragraph("Sistema de Gestión Clínica").setFontSize(9).setFontColor(ColorConstants.WHITE))
                .setBackgroundColor(COLOR_PRIMARY)
                .setBorder(Border.NO_BORDER)
                .setPadding(12)
                .setVerticalAlignment(VerticalAlignment.MIDDLE);

        Cell celdaFecha = new Cell()
                .add(new Paragraph("Reporte generado:").setFontSize(8).setFontColor(ColorConstants.WHITE).setTextAlignment(TextAlignment.RIGHT))
                .add(new Paragraph(fechaGeneracion).setBold().setFontSize(10).setFontColor(ColorConstants.WHITE).setTextAlignment(TextAlignment.RIGHT))
                .setBackgroundColor(COLOR_PRIMARY)
                .setBorder(Border.NO_BORDER)
                .setPadding(12)
                .setVerticalAlignment(VerticalAlignment.MIDDLE);

        headerBar.addCell(celdaLogo);
        headerBar.addCell(celdaFecha);
        doc.add(headerBar);

        doc.add(new Paragraph("\n"));

        // ===== TÍTULO PRINCIPAL =====
        doc.add(new Paragraph("REPORTE CLÍNICO DE EVALUACIÓN")
                .setFontSize(17)
                .setBold()
                .setFontColor(COLOR_PRIMARY)
                .setTextAlignment(TextAlignment.CENTER));

        Table lineaTitulo = new Table(UnitValue.createPercentArray(1));
        lineaTitulo.setWidth(UnitValue.createPercentValue(25));
        lineaTitulo.setHorizontalAlignment(HorizontalAlignment.CENTER);
        lineaTitulo.addCell(new Cell().setHeight(2).setBackgroundColor(COLOR_ACCENT).setBorder(Border.NO_BORDER));
        doc.add(lineaTitulo);

        doc.add(new Paragraph("\n"));

        // SECCIÓN 1: IDENTIFICACIÓN DEL PACIENTE
        agregarSeccion(doc, "1. Identificación del paciente");

        Table tablaPaciente = new Table(UnitValue.createPercentArray(2));
        tablaPaciente.setWidth(UnitValue.createPercentValue(100));

        agregarFilaTabla(tablaPaciente, "Nombres y Apellidos:", paciente.getNombreCompleto());
        agregarFilaTabla(tablaPaciente, "Cédula de Identidad:", paciente.getCedula());
        agregarFilaTabla(tablaPaciente, "Fecha de Nacimiento:", paciente.getFechaNacimiento() != null ? paciente.getFechaNacimiento().toString() : "No registrada");
        agregarFilaTabla(tablaPaciente, "Sexo:", paciente.getSexo() != null ? paciente.getSexo() : "No registrado");
        agregarFilaTabla(tablaPaciente, "Correo Electrónico:", paciente.getEmail() != null ? paciente.getEmail() : "No registrado");
        agregarFilaTabla(tablaPaciente, "Estado en Sistema:", "Activo");

        doc.add(tablaPaciente);
        doc.add(new Paragraph("\n"));

        // SECCIÓN 2: ANTECEDENTES PATOLÓGICOS
        agregarSeccion(doc, "2. Antecedentes patológicos, alergias y diagnósticos CIE-10");

        Table tablaAntecedentes = new Table(UnitValue.createPercentArray(2));
        tablaAntecedentes.setWidth(UnitValue.createPercentValue(100));

        agregarFilaTabla(tablaAntecedentes, "Antecedentes Patológicos:", "Ninguno registrado");
        agregarFilaTabla(tablaAntecedentes, "Alergias Conocidas:", "Ninguna registrada");
        agregarFilaTabla(tablaAntecedentes, "Patologías / Alergias CIE-10:", "(J45) Asma Bronquial");

        doc.add(tablaAntecedentes);
        doc.add(new Paragraph("\n"));

        // SECCIÓN 3: EVALUACIONES CLÍNICAS Y EVOLUCIÓN
        agregarSeccion(doc, "3. Evaluaciones clínicas y evolución");

        doc.add(new Paragraph("Motivo de Consulta:").setFontSize(10).setBold());
        doc.add(new Paragraph(eval.getMotivoConsulta() != null ? eval.getMotivoConsulta() : "No especificado")
                .setFontSize(10).setPaddingLeft(10));

        doc.add(new Paragraph("Diagnóstico Clínico:").setFontSize(10).setBold());
        doc.add(new Paragraph(eval.getDiagnostico() != null ? eval.getDiagnostico() : "No especificado")
                .setFontSize(10).setPaddingLeft(10));

        doc.add(new Paragraph("\n"));

        // SIGNOS VITALES
        doc.add(new Paragraph("Signos vitales y parámetros clínicos").setFontSize(11).setBold().setFontColor(COLOR_PRIMARY));

        Table tablaSignos = new Table(UnitValue.createPercentArray(5));
        tablaSignos.setWidth(UnitValue.createPercentValue(100));

        agregarHeaderTabla(tablaSignos, "Temperatura");
        agregarHeaderTabla(tablaSignos, "P.A. (Sist/Diast)");
        agregarHeaderTabla(tablaSignos, "F. Cardíaca");
        agregarHeaderTabla(tablaSignos, "F. Respirat.");
        agregarHeaderTabla(tablaSignos, "SpO₂");

        agregarCeldaTablaCentrada(tablaSignos, eval.getTemperatura() + " °C");
        agregarCeldaTablaCentrada(tablaSignos, eval.getPresionSistolica() + "/" + eval.getPresionDiastolica() + " mmHg");
        agregarCeldaTablaCentrada(tablaSignos, eval.getFrecuenciaCardiaca() + " lpm");
        agregarCeldaTablaCentrada(tablaSignos, eval.getFrecuenciaRespiratoria() + " rpm");
        agregarCeldaTablaCentrada(tablaSignos, eval.getSaturacionOxigeno() + " %");

        doc.add(tablaSignos);
        doc.add(new Paragraph("\n"));

        // Segunda fila: Glicemia, Peso/Talla, IMC
        Table tablaSignos2 = new Table(UnitValue.createPercentArray(3));
        tablaSignos2.setWidth(UnitValue.createPercentValue(100));

        agregarHeaderTabla(tablaSignos2, "Glicemia");
        agregarHeaderTabla(tablaSignos2, "Peso / Talla");
        agregarHeaderTabla(tablaSignos2, "IMC (Nutrición)");

        agregarCeldaTablaCentrada(tablaSignos2, eval.getGlicemia() + " mg/dL");
        agregarCeldaTablaCentrada(tablaSignos2, eval.getPeso() + " kg / " + eval.getEstatura() + " m");
        agregarCeldaTablaCentrada(tablaSignos2, eval.getImc() + " (" + eval.getClasificacionImc() + ")");

        doc.add(tablaSignos2);
        doc.add(new Paragraph("\n"));

        // ESCALA DE COMA DE GLASGOW
        doc.add(new Paragraph("Escala de Coma de Glasgow (GCS)").setFontSize(11).setBold().setFontColor(COLOR_PRIMARY));

        Table tablaGlasgow = new Table(UnitValue.createPercentArray(3));
        tablaGlasgow.setWidth(UnitValue.createPercentValue(100));

        agregarHeaderTabla(tablaGlasgow, "Apertura Ocular (1-4)");
        agregarHeaderTabla(tablaGlasgow, "Respuesta Verbal (1-5)");
        agregarHeaderTabla(tablaGlasgow, "Respuesta Motora (1-6)");

        agregarCeldaTabla(tablaGlasgow, textoAperturaOcular(eval.getOcular()));
        agregarCeldaTabla(tablaGlasgow, textoRespuestaVerbal(eval.getVerbal()));
        agregarCeldaTabla(tablaGlasgow, textoRespuestaMotora(eval.getMotora()));

        doc.add(tablaGlasgow);
        doc.add(new Paragraph("\n"));

        // Puntaje total de Glasgow, destacado con color institucional
        Table tablaGlasgowTotal = new Table(UnitValue.createPercentArray(1));
        tablaGlasgowTotal.setWidth(UnitValue.createPercentValue(100));

        tablaGlasgowTotal.addCell(new Cell()
                .add(new Paragraph("PUNTAJE TOTAL: " + eval.getTotalGlasgow() + " / 15")
                        .setBold()
                        .setFontColor(ColorConstants.WHITE)
                        .setFontSize(11)
                        .setTextAlignment(TextAlignment.CENTER))
                .setBackgroundColor(COLOR_PRIMARY)
                .setBorder(Border.NO_BORDER)
                .setPadding(8));

        doc.add(tablaGlasgowTotal);
        doc.add(new Paragraph("\n"));

        // Tratamiento
        if (eval.getObservaciones() != null && !eval.getObservaciones().isEmpty()) {
            doc.add(new Paragraph("Tratamiento / Indicaciones Clínicas:").setFontSize(10).setBold());
            doc.add(new Paragraph(eval.getObservaciones()).setFontSize(10).setPaddingLeft(10));
            doc.add(new Paragraph("\n"));
        }

        // SECCIÓN DE ALERTAS CLÍNICAS DEL PACIENTE (solo alertas activas)
        agregarSeccionAlertas(doc, alertas);

        // SECCIÓN 4: HISTORIAL DE CÁLCULOS FARMACOLÓGICOS
        agregarSeccion(doc, "4. Historial de cálculos farmacológicos y perfusión intravenosa");

        if (!prescripciones.isEmpty()) {
            Table tablaMed = new Table(UnitValue.createPercentArray(3));
            tablaMed.setWidth(UnitValue.createPercentValue(100));

            agregarHeaderTabla(tablaMed, "Medicamento");
            agregarHeaderTabla(tablaMed, "Dosis Prescrita");
            agregarHeaderTabla(tablaMed, "Vía");

            int idxMed = 0;
            for (Prescripcion p : prescripciones) {
                Medicamento med = medDAO.buscarPorId(p.getIdMedicamento());
                if (med != null) {
                    boolean alterna = idxMed % 2 == 1;
                    agregarCeldaTabla(tablaMed, med.getNombre(), alterna);
                    agregarCeldaTabla(tablaMed, p.getDosis(), alterna);
                    agregarCeldaTabla(tablaMed, med.getViaAdministracion() != null ? med.getViaAdministracion() : "—", alterna);
                    idxMed++;
                }
            }

            doc.add(tablaMed);
        } else {
            doc.add(new Paragraph("Sin medicamentos registrados.").setFontSize(10).setItalic());
        }

        doc.add(new Paragraph("\n\n"));

        // FIRMAS
        Table tablaFirmas = new Table(UnitValue.createPercentArray(2));
        tablaFirmas.setWidth(UnitValue.createPercentValue(100));

        Cell celdaFirmaIzq = new Cell()
                .add(new Paragraph("_________________________"))
                .add(new Paragraph("Firma y Sello del Personal de Enfermería").setFontSize(8))
                .setBorder(Border.NO_BORDER);

        Cell celdaFirmaDer = new Cell()
                .add(new Paragraph("_________________________"))
                .add(new Paragraph("Firma y Sello del Médico Tratante").setFontSize(8))
                .setBorder(Border.NO_BORDER);

        tablaFirmas.addCell(celdaFirmaIzq);
        tablaFirmas.addCell(celdaFirmaDer);

        doc.add(tablaFirmas);

        // Pie de página
        doc.add(new Paragraph("\n"));

        Table lineaFooter = new Table(UnitValue.createPercentArray(1));
        lineaFooter.setWidth(UnitValue.createPercentValue(100));
        lineaFooter.addCell(new Cell().setHeight(1).setBackgroundColor(COLOR_BORDE).setBorder(Border.NO_BORDER));
        doc.add(lineaFooter);

        doc.add(new Paragraph("Documento válido en el Sistema NurseLogic. Toda la prescripción y cálculo de infusión debe ser validada antes de su administración.")
                .setFontSize(8)
                .setFontColor(COLOR_MUTED)
                .setTextAlignment(TextAlignment.CENTER)
                .setItalic());

        doc.close();
        return baos.toByteArray();
    }

    private void agregarSeccion(Document doc, String titulo) {
        Table barra = new Table(UnitValue.createPercentArray(new float[]{2, 98}));
        barra.setWidth(UnitValue.createPercentValue(100));

        Cell acento = new Cell().setBackgroundColor(COLOR_ACCENT).setBorder(Border.NO_BORDER);
        Cell texto = new Cell()
                .add(new Paragraph(titulo.toUpperCase())
                        .setBold()
                        .setFontSize(11)
                        .setFontColor(ColorConstants.WHITE))
                .setBackgroundColor(COLOR_PRIMARY)
                .setBorder(Border.NO_BORDER)
                .setPadding(7)
                .setVerticalAlignment(VerticalAlignment.MIDDLE);

        barra.addCell(acento);
        barra.addCell(texto);
        doc.add(barra);
        doc.add(new Paragraph("\n").setFontSize(4));
    }

    private void agregarHeaderTabla(Table tabla, String texto) {
        tabla.addHeaderCell(new Cell()
                .add(new Paragraph(texto).setBold().setFontSize(9).setFontColor(COLOR_PRIMARY).setTextAlignment(TextAlignment.CENTER))
                .setBorder(BORDER)
                .setBackgroundColor(COLOR_HEADER_BG)
                .setPadding(6));
    }

    private void agregarCeldaTabla(Table tabla, String texto) {
        agregarCeldaTabla(tabla, texto, false);
    }

    private void agregarCeldaTabla(Table tabla, String texto, boolean alterna) {
        tabla.addCell(new Cell()
                .add(new Paragraph(texto).setFontSize(9))
                .setBorder(BORDER)
                .setPadding(6)
                .setBackgroundColor(alterna ? COLOR_ZEBRA : ColorConstants.WHITE));
    }

    private void agregarCeldaTablaCentrada(Table tabla, String texto) {
        tabla.addCell(new Cell()
                .add(new Paragraph(texto).setFontSize(10).setBold().setTextAlignment(TextAlignment.CENTER))
                .setBorder(BORDER)
                .setPadding(8));
    }

    private void agregarFilaTabla(Table tabla, String label, String valor) {
        Cell celdaLabel = new Cell()
                .add(new Paragraph(label).setBold().setFontSize(9))
                .setBorder(BORDER)
                .setBackgroundColor(COLOR_HEADER_BG)
                .setPadding(7);

        Cell celdaValor = new Cell()
                .add(new Paragraph(valor).setFontSize(9))
                .setBorder(BORDER)
                .setPadding(7);

        tabla.addCell(celdaLabel);
        tabla.addCell(celdaValor);
    }

    // ===== Sección de Alertas Clínicas (solo alertas con estado ACTIVO) =====

    private void agregarSeccionAlertas(Document doc, List<AlertaClinica> alertas) {
        agregarSeccion(doc, "Alertas clínicas del paciente");

        List<AlertaClinica> activas = new ArrayList<>();
        if (alertas != null) {
            for (AlertaClinica a : alertas) {
                if ("ACTIVO".equals(a.getEstado())) {
                    activas.add(a);
                }
            }
        }

        if (activas.isEmpty()) {
            doc.add(new Paragraph("Sin alertas activas registradas.").setFontSize(10).setItalic());
        } else {
            Table tablaAlertas = new Table(UnitValue.createPercentArray(new float[]{20, 55, 25}));
            tablaAlertas.setWidth(UnitValue.createPercentValue(100));

            agregarHeaderTabla(tablaAlertas, "Nivel");
            agregarHeaderTabla(tablaAlertas, "Mensaje");
            agregarHeaderTabla(tablaAlertas, "Fecha de Registro");

            int idx = 0;
            for (AlertaClinica a : activas) {
                boolean alterna = idx % 2 == 1;

                Cell celdaNivel = new Cell()
                        .add(new Paragraph(a.getNivel() != null ? a.getNivel().toUpperCase() : "—")
                                .setBold()
                                .setFontSize(8)
                                .setFontColor(ColorConstants.WHITE)
                                .setTextAlignment(TextAlignment.CENTER))
                        .setBackgroundColor(hexToColor(a.getColorHex()))
                        .setBorder(BORDER)
                        .setPadding(6);
                tablaAlertas.addCell(celdaNivel);

                agregarCeldaTabla(tablaAlertas, a.getMensaje() != null ? a.getMensaje() : "—", alterna);
                agregarCeldaTabla(tablaAlertas, a.getFechaRegistro() != null ? a.getFechaRegistro().toLocalDate().toString() : "—", alterna);

                idx++;
            }

            doc.add(tablaAlertas);
        }

        doc.add(new Paragraph("\n"));
    }

    private DeviceRgb hexToColor(String hex) {
        if (hex == null || !hex.matches("^#?[0-9A-Fa-f]{6}$")) {
            return new DeviceRgb(108, 117, 125); // gris por defecto
        }
        String h = hex.startsWith("#") ? hex.substring(1) : hex;
        int r = Integer.parseInt(h.substring(0, 2), 16);
        int g = Integer.parseInt(h.substring(2, 4), 16);
        int b = Integer.parseInt(h.substring(4, 6), 16);
        return new DeviceRgb(r, g, b);
    }

    // ===== Mapeo de valores numéricos a texto de la Escala de Glasgow =====
    // (Debe coincidir con las opciones del <select> en evaluaciones/formulario.jsp)

    private String textoAperturaOcular(Byte valor) {
        if (valor == null) return "No evaluado";
        switch (valor) {
            case 4: return "4 – Espontánea";
            case 3: return "3 – A la voz";
            case 2: return "2 – Al dolor";
            case 1: return "1 – Sin respuesta";
            default: return valor + " – No especificado";
        }
    }

    private String textoRespuestaVerbal(Byte valor) {
        if (valor == null) return "No evaluado";
        switch (valor) {
            case 5: return "5 – Orientado";
            case 4: return "4 – Confuso";
            case 3: return "3 – Palabras inapropiadas";
            case 2: return "2 – Sonidos incomprensibles";
            case 1: return "1 – Sin respuesta";
            default: return valor + " – No especificado";
        }
    }

    private String textoRespuestaMotora(Byte valor) {
        if (valor == null) return "No evaluado";
        switch (valor) {
            case 6: return "6 – Obedece órdenes";
            case 5: return "5 – Localiza el dolor";
            case 4: return "4 – Retirada al dolor";
            case 3: return "3 – Flexión patológica";
            case 2: return "2 – Extensión patológica";
            case 1: return "1 – Sin respuesta";
            default: return valor + " – No especificado";
        }
    }
}
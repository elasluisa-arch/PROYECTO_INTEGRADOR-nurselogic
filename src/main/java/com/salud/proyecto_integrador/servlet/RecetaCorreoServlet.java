package com.salud.proyecto_integrador.servlet;

import com.salud.proyecto_integrador.dao.EvaluacionClinicaDAO;
import com.salud.proyecto_integrador.dao.PacienteDAO;
import com.salud.proyecto_integrador.model.EvaluacionClinica;
import com.salud.proyecto_integrador.model.Paciente;
import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Properties;

@WebServlet(name = "RecetaCorreoServlet", urlPatterns = {"/receta"})
public class RecetaCorreoServlet extends HttpServlet {

    private final EvaluacionClinicaDAO evaluacionDAO = new EvaluacionClinicaDAO();
    private final PacienteDAO pacienteDAO = new PacienteDAO();
    private final PdfServlet pdfServlet = new PdfServlet();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Integer idEvaluacion;
        try {
            idEvaluacion = Integer.valueOf(req.getParameter("id"));
        } catch (NumberFormatException ex) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Evaluación inválida");
            return;
        }

        EvaluacionClinica evaluacion = evaluacionDAO.buscarPorId(idEvaluacion);
        if (evaluacion == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Evaluación no encontrada");
            return;
        }

        Paciente paciente = pacienteDAO.buscarPorId(evaluacion.getIdPaciente());
        if (paciente == null || paciente.getEmail() == null || paciente.getEmail().isBlank()) {
            regresarConMensaje(req, resp, idEvaluacion, "El paciente no tiene un correo electrónico registrado.");
            return;
        }

        String host = obtenerConfiguracion("NURSELOGIC_SMTP_HOST");
        String usuario = obtenerConfiguracion("NURSELOGIC_SMTP_USER");
        String clave = obtenerConfiguracion("NURSELOGIC_SMTP_PASSWORD");
        String puerto = obtenerConfiguracion("NURSELOGIC_SMTP_PORT");

        if (host == null || usuario == null || clave == null) {
            regresarConMensaje(req, resp, idEvaluacion,
                    "No se configuró el correo saliente. Solicite la configuración SMTP al administrador.");
            return;
        }

        try {
            byte[] reportePdf = pdfServlet.generarReportePdf(idEvaluacion);
            Properties propiedades = new Properties();
            propiedades.put("mail.smtp.host", host);
            propiedades.put("mail.smtp.port", puerto == null || puerto.isBlank() ? "587" : puerto);
            propiedades.put("mail.smtp.auth", "true");
            propiedades.put("mail.smtp.starttls.enable", "true");

            Session sesion = Session.getInstance(propiedades, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(usuario, clave);
                }
            });

            MimeMessage mensaje = new MimeMessage(sesion);
            mensaje.setFrom(new InternetAddress(usuario));
            mensaje.setRecipients(Message.RecipientType.TO, InternetAddress.parse(paciente.getEmail()));
            mensaje.setSubject("Receta e historial clínico - NurseLogic", "UTF-8");

            MimeBodyPart cuerpo = new MimeBodyPart();
            cuerpo.setText("Estimado/a " + paciente.getNombreCompleto()
                    + ",\n\nAdjuntamos el reporte clínico y receta correspondiente a su evaluación."
                    + "\n\nNurseLogic", "UTF-8");

            MimeBodyPart adjunto = new MimeBodyPart();
            adjunto.setContent(reportePdf, "application/pdf");
            adjunto.setFileName("reporte_evaluacion_" + idEvaluacion + ".pdf");

            MimeMultipart contenido = new MimeMultipart();
            contenido.addBodyPart(cuerpo);
            contenido.addBodyPart(adjunto);
            mensaje.setContent(contenido);

            Transport.send(mensaje);
            regresarConMensaje(req, resp, idEvaluacion, "La receta en PDF fue enviada a " + paciente.getEmail() + ".");
        } catch (Exception ex) {
            regresarConMensaje(req, resp, idEvaluacion, "No se pudo enviar el correo: " + ex.getMessage());
        }
    }

    private void regresarConMensaje(HttpServletRequest req, HttpServletResponse resp,
                                    Integer idEvaluacion, String mensaje) throws IOException {
        req.getSession().setAttribute("flash", mensaje);
        resp.sendRedirect(req.getContextPath() + "/evaluaciones?action=ver&id=" + idEvaluacion);
    }

    private String obtenerConfiguracion(String nombre) {
        String valor = System.getenv(nombre);
        if (valor == null || valor.isBlank()) {
            valor = System.getProperty(nombre);
        }
        return valor;
    }
}

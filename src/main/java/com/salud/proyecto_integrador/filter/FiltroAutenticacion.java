package com.salud.proyecto_integrador.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebFilter(urlPatterns = {"/*"})
public class FiltroAutenticacion implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest  req  = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String uri = req.getRequestURI();
        String ctx = req.getContextPath();

        // ── 1. Rutas públicas (no requieren login) ────────────

        boolean esPublica = uri.equals(ctx + "/login")

                || uri.equals(ctx + "/logout")        // LOGOUT siempre permitido
                || uri.equals(ctx + "/")
                || uri.startsWith(ctx + "/css/")
                || uri.startsWith(ctx + "/js/")
                || uri.startsWith(ctx + "/img/")
                || uri.startsWith(ctx + "/assets/");

        if (esPublica) {
            chain.doFilter(request, response);
            return;
        }

        // ── 2. Verificar que el usuario esté logueado ─────────
        HttpSession session = req.getSession(false);
        boolean logueado = session != null
                && session.getAttribute("usuarioLogueado") != null;

        if (!logueado) {
            resp.sendRedirect(ctx + "/login");
            return;
        }

        // ── 3. Leer el rol desde sesión (guardado por LoginServlet) ────
        //       Así evitamos LazyInitializationException de Hibernate
        String rol = (String) session.getAttribute("rol");
        if (rol == null) rol = "";

        // ── 4. Guardar banderas en el request para usar en JSP ────
        req.setAttribute("rolUsuario", rol);
        req.setAttribute("esAdmin",    rol.equalsIgnoreCase("ADMINISTRADOR"));
        req.setAttribute("esEnfermero",rol.equalsIgnoreCase("ENFERMERO"));

        // ── 5. Verificar permisos por ruta ──────────────────────────────────────

        // ADMINISTRADOR: acceso total — no necesita restricciones
        if (rol.equalsIgnoreCase("ADMINISTRADOR")) {
            chain.doFilter(request, response);
            return;
        }

        // ENFERMERO: no pueden gestionar configuración general ni usuarios
        if (uri.startsWith(ctx + "/usuarios")
                || uri.startsWith(ctx + "/perfiles")
                || uri.startsWith(ctx + "/categorias")
                || uri.startsWith(ctx + "/parametros")) {
            redirigirSinPermiso(req, resp, ctx,
                "Solo el Administrador tiene acceso a la Configuración General del sistema.");
            return;
        }

        // ENFERMERO: permitidos a dashboard, pacientes, patologias, evaluaciones, etc.
        if (rol.equalsIgnoreCase("ENFERMERO")) {
            boolean permitido = uri.startsWith(ctx + "/dashboard")
                    || uri.startsWith(ctx + "/pacientes")
                    || uri.startsWith(ctx + "/patologias")
                    || uri.startsWith(ctx + "/medicamentos")
                    || uri.startsWith(ctx + "/evaluaciones")
                    || uri.startsWith(ctx + "/consultas")
                    || uri.startsWith(ctx + "/alertas")
                    || uri.startsWith(ctx + "/farmacologico")
                    || uri.startsWith(ctx + "/reportes");

            if (!permitido) {
                redirigirSinPermiso(req, resp, ctx,
                    "El Enfermero no tiene acceso a este módulo.");
                return;
            }
        }

        chain.doFilter(request, response);
    }

    /**
     * Redirige al dashboard con un mensaje de acceso denegado.
     */
    private void redirigirSinPermiso(HttpServletRequest req,
                                     HttpServletResponse resp,
                                     String ctx,
                                     String mensaje) throws IOException {
        req.getSession().setAttribute("flash", " Acceso denegado: " + mensaje);
        resp.sendRedirect(ctx + "/dashboard");
    }
}


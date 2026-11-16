package com.salud.proyecto_integrador.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(name = "ConversorServlet", urlPatterns = {"/conversor"})
public class ConversorServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/utilidades/conversor.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String tipo = req.getParameter("tipoConversion");
        String valorStr = req.getParameter("valor");

        if (tipo != null) {
            try {
                String mensaje = "";
                if ("regla_tres".equals(tipo)) {
                    double dosisIndicada = Double.parseDouble(req.getParameter("dosisIndicada"));
                    double volumenPresentacion = Double.parseDouble(req.getParameter("volumenPresentacion"));
                    double dosisPresentacion = Double.parseDouble(req.getParameter("dosisPresentacion"));
                    
                    if (dosisPresentacion > 0) {
                        double resultado = (dosisIndicada * volumenPresentacion) / dosisPresentacion;
                        mensaje = String.format("Se deben administrar %.2f mL", resultado);
                    } else {
                        req.setAttribute("error", "La dosis de presentación debe ser mayor a 0.");
                    }
                } else if (valorStr != null && !valorStr.isEmpty()) {
                    double valor = Double.parseDouble(valorStr);
                    double resultado = 0;
                    switch (tipo) {
                        case "g_a_mg":
                            resultado = valor * 1000;
                            mensaje = valor + " g equivalen a " + resultado + " mg";
                            break;
                        case "mg_a_g":
                            resultado = valor / 1000;
                            mensaje = valor + " mg equivalen a " + resultado + " g";
                            break;
                        case "l_a_ml":
                            resultado = valor * 1000;
                            mensaje = valor + " L equivalen a " + resultado + " ml (o cc)";
                            break;
                        case "ml_a_l":
                            resultado = valor / 1000;
                            mensaje = valor + " ml (o cc) equivalen a " + resultado + " L";
                            break;
                    }
                }
                
                if (!mensaje.isEmpty()) {
                    req.setAttribute("resultado", mensaje);
                }
            } catch (NumberFormatException e) {
                req.setAttribute("error", "Ingrese valores numéricos válidos.");
            }
        }
        
        req.getRequestDispatcher("/WEB-INF/views/utilidades/conversor.jsp").forward(req, resp);
    }
}

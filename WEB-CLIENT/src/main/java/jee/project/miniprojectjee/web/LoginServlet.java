package jee.project.miniprojectjee.web;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import jee.project.miniprojectjee.models.MetierException;
import jee.project.miniprojectjee.models.Utilisateur;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(LoginServlet.class.getName());

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/jsp/auth/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String email = valeur(request.getParameter("email")).trim();
        String password = valeur(request.getParameter("password"));
        String role = valeur(request.getParameter("role"));

        try {
            Utilisateur user = RmiClient.getService().authentifier(email, password, role);
            // on démarre une nouvelle session pour l'utilisateur connecté
            if (request.getSession(false) != null) {
                request.getSession(false).invalidate();
            }
            request.getSession(true).setAttribute("user", user);
            response.sendRedirect(request.getContextPath() + "/" + pageAccueil(user.getRole()));
        } catch (MetierException e) {
            request.getSession(true).setAttribute("error", e.getMessage());
            response.sendRedirect(request.getContextPath() + "/login");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Erreur RMI", e);
            request.getSession(true).setAttribute("error", "Impossible de contacter le serveur RMI. Vérifiez qu'il est démarré (port 1099).");
            response.sendRedirect(request.getContextPath() + "/login");
        }
    }

    private String pageAccueil(String role) {
        if (role.equals("SUPER_ADMIN")) {
            return "admin";
        }
        if (role.equals("RESPONSABLE_CENTRE")) {
            return "responsable";
        }
        if (role.equals("EMPLOYEE")) {
            return "employe";
        }
        return "client";
    }

    private static String valeur(String s) {
        return s == null ? "" : s;
    }
}

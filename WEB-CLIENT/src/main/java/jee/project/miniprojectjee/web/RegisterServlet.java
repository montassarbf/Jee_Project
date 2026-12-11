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

// Seuls les clients peuvent s'inscrire eux-mêmes (les employés et responsables sont créés par leurs supérieurs)
@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(RegisterServlet.class.getName());

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/jsp/auth/register.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String fullName = valeur(request.getParameter("fullName")).trim();
        String email = valeur(request.getParameter("email")).trim();
        String telephone = valeur(request.getParameter("telephone")).trim();
        String password = valeur(request.getParameter("password"));
        String confirmPassword = valeur(request.getParameter("confirmPassword"));

        request.setAttribute("fullName", fullName);
        request.setAttribute("email", email);
        request.setAttribute("telephone", telephone);

        if (!password.equals(confirmPassword)) {
            afficherErreur(request, response, "Les mots de passe ne correspondent pas.");
            return;
        }

        // "Ahmed Gharbi" -> prénom = Ahmed, nom = Gharbi
        String prenom = fullName;
        String nom = fullName;
        int espace = fullName.indexOf(' ');
        if (espace > 0) {
            prenom = fullName.substring(0, espace);
            nom = fullName.substring(espace + 1).trim();
        }

        try {
            RmiClient.getService().inscrireClient(nom, prenom, email, telephone, password);
            request.getSession(true).setAttribute("success", "Compte créé. Vous pouvez maintenant vous connecter.");
            response.sendRedirect(request.getContextPath() + "/login");
        } catch (MetierException e) {
            afficherErreur(request, response, e.getMessage());
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Erreur RMI", e);
            afficherErreur(request, response,
                    "Impossible de contacter le serveur RMI. Vérifiez qu'il est démarré (port 1099).");
        }
    }

    private void afficherErreur(HttpServletRequest request, HttpServletResponse response, String message)
            throws ServletException, IOException {
        request.setAttribute("error", message);
        request.getRequestDispatcher("/WEB-INF/jsp/auth/register.jsp").forward(request, response);
    }

    private static String valeur(String s) {
        return s == null ? "" : s;
    }
}

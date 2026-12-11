package jee.project.miniprojectjee.web;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

import javax.servlet.RequestDispatcher;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.junit.Test;

public class AuthRoutingTest {

    @Test
    public void loginGetForwardsToProtectedJsp() throws Exception {
        String[] forwardedPath = new String[1];
        boolean[] forwarded = new boolean[1];
        LoginServlet servlet = new LoginServlet();

        servlet.doGet(request(new HashMap<String, String>(), forwardedPath, forwarded, null), response(new String[1]));

        assertEquals("/jsp/auth/login.jsp", forwardedPath[0]);
        assertTrue(forwarded[0]);
    }

    @Test
    public void registerGetForwardsToProtectedJsp() throws Exception {
        String[] forwardedPath = new String[1];
        boolean[] forwarded = new boolean[1];
        RegisterServlet servlet = new RegisterServlet();

        servlet.doGet(request(new HashMap<String, String>(), forwardedPath, forwarded, null),
                response(new String[1]));

        assertEquals("/jsp/auth/register.jsp", forwardedPath[0]);
        assertTrue(forwarded[0]);
    }

    @Test
    public void logoutRedirectsToLoginRoute() throws Exception {
        String[] redirect = new String[1];

        new LogoutServlet().doGet(request(new HashMap<String, String>(), null, null, null), response(redirect));

        assertEquals("/app/login", redirect[0]);
    }

    @Test
    public void expiredSessionRedirectsToLoginRoute() throws Exception {
        String[] redirect = new String[1];

        new ClientServlet().doGet(request(new HashMap<String, String>(), null, null, null), response(redirect));

        assertEquals("/app/login", redirect[0]);
    }

    @Test
    public void registrationValidationForwardsBackToRegisterForm() throws Exception {
        Map<String, String> parameters = new HashMap<String, String>();
        parameters.put("fullName", "Test User");
        parameters.put("email", "test@example.com");
        parameters.put("telephone", "12345678");
        parameters.put("password", "password1");
        parameters.put("confirmPassword", "password2");
        String[] redirect = new String[1];
        String[] forwardedPath = new String[1];
        boolean[] forwarded = new boolean[1];

        new RegisterServlet().doPost(request(parameters, forwardedPath, forwarded, session()), response(redirect));

        assertEquals("/jsp/auth/register.jsp", forwardedPath[0]);
        assertTrue(forwarded[0]);
        assertEquals(null, redirect[0]);
    }

    @Test
    public void jspFilesAreUnderPublicJspDirectory() throws IOException {
        Path webapp = Path.of("src/main/webapp");
        assertFalse(Files.exists(webapp.resolve("login.jsp")));
        assertFalse(Files.exists(webapp.resolve("register.jsp")));
        assertTrue(Files.exists(webapp.resolve("jsp/auth/login.jsp")));
        assertTrue(Files.exists(webapp.resolve("jsp/auth/register.jsp")));
        assertFalse(Files.exists(webapp.resolve("WEB-INF").resolve("jsp")));
        assertTrue(Files.readString(webapp.resolve("WEB-INF/web.xml")).contains("<welcome-file>login</welcome-file>"));
        try (Stream<Path> paths = Files.walk(webapp)) {
            assertTrue(paths.filter(path -> path.toString().endsWith(".jsp"))
                    .allMatch(path -> path.startsWith(webapp.resolve("jsp"))));
        }
    }

    private static RequestDispatcher dispatcher(boolean[] forwarded) {
        return (RequestDispatcher) java.lang.reflect.Proxy.newProxyInstance(RequestDispatcher.class.getClassLoader(),
                new Class<?>[] { RequestDispatcher.class }, (proxy, method, args) -> {
                    if (method.getName().equals("forward")) {
                        forwarded[0] = true;
                        return null;
                    }
                    return null;
                });
    }

    private static HttpServletRequest request(Map<String, String> parameters, String[] dispatcherPath,
            boolean[] forwarded, HttpSession session) {
        return (HttpServletRequest) java.lang.reflect.Proxy.newProxyInstance(HttpServletRequest.class.getClassLoader(),
                new Class<?>[] { HttpServletRequest.class }, (proxy, method, args) -> {
                    if (method.getName().equals("getContextPath")) {
                        return "/app";
                    }
                    if (method.getName().equals("getParameter")) {
                        return parameters.get(args[0]);
                    }
                    if (method.getName().equals("getRequestDispatcher")) {
                        dispatcherPath[0] = (String) args[0];
                        return dispatcher(forwarded);
                    }
                    if (method.getName().equals("getSession")) {
                        return session;
                    }
                    return null;
                });
    }

    private static HttpServletResponse response(String[] redirect) {
        return (HttpServletResponse) java.lang.reflect.Proxy.newProxyInstance(HttpServletResponse.class.getClassLoader(),
                new Class<?>[] { HttpServletResponse.class }, (proxy, method, args) -> {
                    if (method.getName().equals("sendRedirect")) {
                        redirect[0] = (String) args[0];
                    }
                    return null;
                });
    }

    private static HttpSession session() {
        return (HttpSession) java.lang.reflect.Proxy.newProxyInstance(HttpSession.class.getClassLoader(),
                new Class<?>[] { HttpSession.class }, (proxy, method, args) -> null);
    }

}

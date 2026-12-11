package jee.project.miniprojectjee.web;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import java.lang.reflect.Proxy;

import javax.servlet.DispatcherType;
import javax.servlet.FilterChain;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletResponse;

import org.junit.Test;

public class JspAccesDirectFilterTest {

    @Test
    public void directRequestReturnsNotFoundWithoutContinuingTheChain() throws Exception {
        int[] status = { -1 };
        boolean[] chainCalled = { false };
        ServletRequest request = (ServletRequest) Proxy.newProxyInstance(ServletRequest.class.getClassLoader(),
                new Class<?>[] { ServletRequest.class }, (proxy, method, args) -> null);
        HttpServletResponse response = (HttpServletResponse) Proxy.newProxyInstance(
                HttpServletResponse.class.getClassLoader(), new Class<?>[] { HttpServletResponse.class },
                (proxy, method, args) -> {
                    if (method.getName().equals("sendError")) {
                        status[0] = (Integer) args[0];
                    }
                    return null;
                });
        FilterChain chain = (req, res) -> chainCalled[0] = true;

        new JspAccesDirectFilter().doFilter(request, response, chain);

        assertEquals(HttpServletResponse.SC_NOT_FOUND, status[0]);
        assertFalse(chainCalled[0]);
    }

    @Test
    public void filterRunsOnlyForBrowserRequestsToJspDirectory() {
        WebFilter mapping = JspAccesDirectFilter.class.getAnnotation(WebFilter.class);

        assertArrayEquals(new String[] { "/jsp/*" }, mapping.urlPatterns());
        assertArrayEquals(new DispatcherType[] { DispatcherType.REQUEST }, mapping.dispatcherTypes());
    }
}

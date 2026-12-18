package com.demo.testng;

import com.demo.servlet.LogoutServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;

public class LogoutServletTestNG {

    @Mock private HttpServletRequest request;
    @Mock private HttpServletResponse response;
    @Mock private HttpSession session;

    private LogoutServlet logoutServlet;

    @BeforeMethod
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        logoutServlet = new LogoutServlet();
        when(request.getContextPath()).thenReturn("");
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_NG_09: doGet có session -> invalidate + redirect /login")
    public void doGet_withSession_invalidatesAndRedirects() throws Exception {
        when(request.getSession(false)).thenReturn(session);

        logoutServlet.doGet(request, response);

        verify(session).invalidate();
        verify(response).sendRedirect("/login");
    }

    @Test(groups = {"regression"}, description = "TC_NG_10: doGet không có session -> chỉ redirect /login")
    public void doGet_noSession_justRedirects() throws Exception {
        when(request.getSession(false)).thenReturn(null);

        logoutServlet.doGet(request, response);

        verify(response).sendRedirect("/login");
    }
}

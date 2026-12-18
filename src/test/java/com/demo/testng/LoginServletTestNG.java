package com.demo.testng;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import com.demo.servlet.LoginServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class LoginServletTestNG {

    @Mock private HttpServletRequest request;
    @Mock private HttpServletResponse response;
    @Mock private HttpSession session;
    @Mock private RequestDispatcher dispatcher;
    @Mock private AuthService authService;

    private LoginServlet loginServlet;

    @BeforeMethod
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        DataStore.getInstance().reset();
        loginServlet = new LoginServlet(authService);
        when(request.getContextPath()).thenReturn("");
        when(request.getRequestDispatcher(anyString())).thenReturn(dispatcher);
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_NG_01: doGet chưa đăng nhập -> forward login.jsp")
    public void doGet_notLoggedIn_forwardsToLogin() throws Exception {
        when(request.getSession(false)).thenReturn(null);

        loginServlet.doGet(request, response);

        verify(request).getRequestDispatcher("/WEB-INF/views/login.jsp");
        verify(dispatcher).forward(request, response);
        verify(response, never()).sendRedirect(anyString());
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_NG_02: doGet đã đăng nhập -> redirect /bikes")
    public void doGet_alreadyLoggedIn_redirectsToBikes() throws Exception {
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(new User(1, "admin", "a@b.c", "x", "ADMIN", true));

        loginServlet.doGet(request, response);

        verify(response).sendRedirect("/bikes");
        verify(dispatcher, never()).forward(any(), any());
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_NG_03: doPost đăng nhập thành công -> session + redirect /bikes")
    public void doPost_loginSuccess() throws Exception {
        User admin = new User(1, "admin", "admin@evbike.vn", "Admin123", "ADMIN", true);
        when(request.getParameter("username")).thenReturn("admin");
        when(request.getParameter("password")).thenReturn("Admin123");
        when(authService.login("admin", "Admin123")).thenReturn(admin);
        when(request.getSession(true)).thenReturn(session);

        loginServlet.doPost(request, response);

        verify(session).setAttribute(eq("currentUser"), eq(admin));
        verify(response).sendRedirect("/bikes");
    }

    @Test(groups = {"regression"}, description = "TC_NG_04: doPost sai thông tin -> set error + forward login.jsp")
    public void doPost_wrongCredentials() throws Exception {
        when(request.getParameter("username")).thenReturn("admin");
        when(request.getParameter("password")).thenReturn("wrong");
        when(authService.login("admin", "wrong")).thenReturn(null);

        loginServlet.doPost(request, response);

        verify(request).setAttribute(eq("error"), anyString());
        verify(request).getRequestDispatcher("/WEB-INF/views/login.jsp");
        verify(dispatcher).forward(request, response);
    }

    @Test(groups = {"regression"}, description = "TC_NG_05: doPost tài khoản khóa -> set error chứa")
    public void doPost_lockedAccount() throws Exception {
        when(request.getParameter("username")).thenReturn("locked");
        when(request.getParameter("password")).thenReturn("Locked123");
        when(authService.login("locked", "Locked123"))
                .thenThrow(new IllegalStateException("Tài khoản đã bị khóa"));

        loginServlet.doPost(request, response);

        ArgumentCaptor<String> errorCaptor = ArgumentCaptor.forClass(String.class);
        verify(request).setAttribute(eq("error"), errorCaptor.capture());
        assertTrue(errorCaptor.getValue().contains("khóa"));
        verify(dispatcher).forward(request, response);
    }
}

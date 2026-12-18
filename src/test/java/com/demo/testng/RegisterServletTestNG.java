package com.demo.testng;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import com.demo.servlet.RegisterServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class RegisterServletTestNG {

    @Mock private HttpServletRequest request;
    @Mock private HttpServletResponse response;
    @Mock private RequestDispatcher dispatcher;
    @Mock private AuthService authService;

    private RegisterServlet registerServlet;

    @BeforeMethod
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        DataStore.getInstance().reset();
        registerServlet = new RegisterServlet(authService);
        when(request.getContextPath()).thenReturn("");
        when(request.getRequestDispatcher(anyString())).thenReturn(dispatcher);
    }

    @Test(groups = {"regression"}, description = "TC_NG_06: doGet -> forward register.jsp")
    public void doGet_forwardsToRegister() throws Exception {
        registerServlet.doGet(request, response);

        verify(request).getRequestDispatcher("/WEB-INF/views/register.jsp");
        verify(dispatcher).forward(request, response);
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_NG_07: doPost đăng ký thành công -> redirect /login?registered=true")
    public void doPost_registerSuccess() throws Exception {
        when(request.getParameter("username")).thenReturn("newuser");
        when(request.getParameter("email")).thenReturn("newuser@evbike.vn");
        when(request.getParameter("password")).thenReturn("Pass123");
        when(request.getParameter("confirmPassword")).thenReturn("Pass123");
        when(authService.register(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(new User(10, "newuser", "newuser@evbike.vn", "Pass123", "USER", true));

        registerServlet.doPost(request, response);

        verify(response).sendRedirect("/login?registered=true");
    }

    @Test(groups = {"regression"}, description = "TC_NG_08: doPost đăng ký thất bại -> set error + forward register.jsp")
    public void doPost_registerFail() throws Exception {
        when(request.getParameter("username")).thenReturn("admin");
        when(request.getParameter("email")).thenReturn("x@y.z");
        when(request.getParameter("password")).thenReturn("Pass123");
        when(request.getParameter("confirmPassword")).thenReturn("Pass123");
        when(authService.register(anyString(), anyString(), anyString(), anyString()))
                .thenThrow(new IllegalArgumentException("Tên đăng nhập đã tồn tại"));

        registerServlet.doPost(request, response);

        verify(request).setAttribute(eq("error"), contains("tồn tại"));
        verify(request).getRequestDispatcher("/WEB-INF/views/register.jsp");
        verify(dispatcher).forward(request, response);
    }
}

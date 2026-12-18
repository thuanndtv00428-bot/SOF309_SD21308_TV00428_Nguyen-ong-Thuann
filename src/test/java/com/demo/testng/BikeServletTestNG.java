package com.demo.testng;

import com.demo.model.Bike;
import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.service.BikeService;
import com.demo.servlet.BikeServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class BikeServletTestNG {

    @Mock private HttpServletRequest request;
    @Mock private HttpServletResponse response;
    @Mock private HttpSession session;
    @Mock private RequestDispatcher dispatcher;
    @Mock private BikeService bikeService;

    private BikeServlet bikeServlet;
    private User loggedInUser;

    @BeforeMethod
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        DataStore.getInstance().reset();
        bikeServlet = new BikeServlet(bikeService);
        loggedInUser = new User(1, "admin", "admin@evbike.vn", "Admin123", "ADMIN", true);
        when(request.getContextPath()).thenReturn("");
        when(request.getRequestDispatcher(anyString())).thenReturn(dispatcher);
    }

    private void mockAuthenticated() {
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(loggedInUser);
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_NG_11: doGet chưa đăng nhập -> redirect /login")
    public void doGet_notAuthenticated_redirectsToLogin() throws Exception {
        when(request.getSession(false)).thenReturn(null);

        bikeServlet.doGet(request, response);

        verify(response).sendRedirect("/login");
        verify(bikeService, never()).findAll();
    }

    @Test(groups = {"regression"}, description = "TC_NG_12: doGet đã đăng nhập -> forward bikes.jsp với danh sách")
    public void doGet_authenticated_forwardsWithBikes() throws Exception {
        mockAuthenticated();
        List<Bike> bikes = Collections.singletonList(
                new Bike(1, "BK-001", "Test", 45000, 90, "Trạm A"));
        when(bikeService.findAll()).thenReturn(bikes);
        when(request.getParameter("keyword")).thenReturn(null);

        bikeServlet.doGet(request, response);

        verify(request).setAttribute(eq("bikes"), eq(bikes));
        verify(request).getRequestDispatcher("/WEB-INF/views/bikes.jsp");
        verify(dispatcher).forward(request, response);
    }

    @Test(groups = {"regression"}, description = "TC_NG_13: doGet với keyword -> gọi search")
    public void doGet_withKeyword_callsSearch() throws Exception {
        mockAuthenticated();
        when(request.getParameter("keyword")).thenReturn("BK-001");
        when(bikeService.search("BK-001")).thenReturn(Collections.emptyList());

        bikeServlet.doGet(request, response);

        verify(bikeService).search("BK-001");
        verify(bikeService, never()).findAll();
    }

    @Test(groups = {"regression"}, description = "TC_NG_14: doPost chưa đăng nhập - Seeded Bug #2 thiếu auth check")
    public void doPost_notAuthenticated_shouldRedirectButMayHaveBug() throws Exception {
        // Theo BR-BIKE-01: mọi POST /bikes phải kiểm tra đăng nhập
        // Seeded Bug #2: doPost thiếu isAuthenticated
        when(request.getSession(false)).thenReturn(null);
        when(request.getParameter("action")).thenReturn("delete");
        when(request.getParameter("id")).thenReturn("1");
        when(bikeService.findAll()).thenReturn(Collections.emptyList());

        bikeServlet.doPost(request, response);

        // Expected theo BUSINESS_RULES: redirect /login, không gọi delete
        // Actual (bug): vẫn gọi delete / forward bikes.jsp
        // Test ghi nhận theo spec — nếu không redirect thì Fail = phát hiện bug
        try {
            verify(response).sendRedirect("/login");
            verify(bikeService, never()).delete(anyInt());
        } catch (AssertionError e) {
            // Document bug: doPost thiếu auth check
            fail("Seeded Bug #2 phát hiện: BikeServlet.doPost() thiếu kiểm tra isAuthenticated. " +
                 "Theo BR-BIKE-01 phải redirect /login khi chưa đăng nhập.");
        }
    }

    @Test(groups = {"regression"}, description = "TC_NG_15: doPost delete khi đã đăng nhập thành công")
    public void doPost_deleteAuthenticated_success() throws Exception {
        mockAuthenticated();
        when(request.getParameter("action")).thenReturn("delete");
        when(request.getParameter("id")).thenReturn("1");
        when(bikeService.findAll()).thenReturn(Collections.emptyList());

        bikeServlet.doPost(request, response);

        verify(bikeService).delete(1);
        verify(request).setAttribute(eq("success"), anyString());
        verify(dispatcher).forward(request, response);
    }
}

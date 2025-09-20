package com.shashi.srv;

import java.io.IOException;
import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import com.shashi.beans.UserBean;
import com.shashi.service.impl.UserServiceImpl;

@WebServlet("/LoginSrv")
public class LoginSrv extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        String userName = request.getParameter("username");
        String password = request.getParameter("password");
        String userType = request.getParameter("usertype").toLowerCase();

        HttpSession session = request.getSession(true); // create session if not exists

        if (userType.equals("admin")) {
            if ("admin@gmail.com".equalsIgnoreCase(userName) && "admin".equals(password)) {
                session.setAttribute("username", userName);
                session.setAttribute("usertype", userType);

                // Use redirect, not forward
                response.sendRedirect("adminViewProduct.jsp");

            } else {
                response.sendRedirect("login.jsp?message=Access Denied, Login as admin!!");
            }

        } else { // customer
            UserServiceImpl udao = new UserServiceImpl();
            if ("valid".equalsIgnoreCase(udao.isValidCredential(userName, password))) {

                UserBean user = udao.getUserDetails(userName, password);
                session.setAttribute("username", userName);
                session.setAttribute("userdata", user);
                session.setAttribute("usertype", userType);

                response.sendRedirect("userHome.jsp"); // redirect to customer home

            } else {
                response.sendRedirect("login.jsp?message=Invalid Credentials!");
            }
        }
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        doPost(request, response);
    }
}

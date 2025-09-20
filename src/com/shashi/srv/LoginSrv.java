package com.shashi.srv;

import java.io.IOException;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.shashi.beans.UserBean;
import com.shashi.service.impl.UserServiceImpl;

@WebServlet("/LoginSrv")
public class LoginSrv extends HttpServlet {
    private static final long serialVersionUID = 1L;

    public LoginSrv() {
        super();
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String email = request.getParameter("username");
        String password = request.getParameter("password");
        String userType = request.getParameter("usertype").toUpperCase(); // always uppercase

        response.setContentType("text/html");

        UserServiceImpl udao = new UserServiceImpl();
        String status = udao.isValidCredential(email, password);

        HttpSession session = request.getSession();

        if (status.equalsIgnoreCase("valid")) {
            // fetch user details from DB
            UserBean user = udao.getUserDetails(email, password);

            if(user == null) {
                RequestDispatcher rd = request.getRequestDispatcher("login.jsp?message=User not found");
                rd.forward(request, response);
                return;
            }

            // verify user type matches selected
            if(!user.getUserType().equalsIgnoreCase(userType)) {
                RequestDispatcher rd = request.getRequestDispatcher("login.jsp?message=Invalid User Type");
                rd.forward(request, response);
                return;
            }

            // store user info in session
            session.setAttribute("userdata", user);
            session.setAttribute("username", user.getUsername());
            session.setAttribute("usertype", user.getUserType().toUpperCase());


            // redirect based on user type
            if(user.getUserType().equalsIgnoreCase("ADMIN")) {
                response.sendRedirect("adminViewProduct.jsp");
            } else {
                response.sendRedirect("userHome.jsp");
            }

        } else {
            // invalid credentials
            RequestDispatcher rd = request.getRequestDispatcher("login.jsp?message=" + status);
            rd.forward(request, response);
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}

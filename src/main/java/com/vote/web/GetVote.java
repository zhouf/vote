/**
 * 
 */
package com.vote.web;

import java.io.IOException;
import java.io.PrintWriter;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.jufeng.database.DBManage;

/**
 * @author Lenovo
 * 2014-4-23
 */
@WebServlet("/GetVote")
public class GetVote extends HttpServlet {

	/**
	 * Constructor of the object.
	 */
	public GetVote() {
		super();
	}

	/**
	 * Destruction of the servlet. <br>
	 */
	public void destroy() {
		super.destroy(); // Just puts "destroy" string in log
		// Put your code here
	}

	/**
	 * The doGet method of the servlet. <br>
	 *
	 * This method is called when a form has its tag value method equals to get.
	 * 
	 * @param request the request send by the client to the server
	 * @param response the response send by the server to the client
	 * @throws ServletException if an error occurred
	 * @throws IOException if an error occurred
	 */
	public void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		this.doPost(request, response);
	}

	/**
	 * The doPost method of the servlet. <br>
	 *
	 * This method is called when a form has its tag value method equals to post.
	 * 
	 * @param request the request send by the client to the server
	 * @param response the response send by the server to the client
	 * @throws ServletException if an error occurred
	 * @throws IOException if an error occurred
	 */
	public void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		request.setCharacterEncoding("UTF-8");
		String voteStr = request.getParameter("r");

		int retVal = 0;
		if (voteStr != null && voteStr.length() > 0) {
		    if ("1".equals(voteStr) || "赞成".equals(voteStr)) {
		        voteStr = "赞成";
		    } else if ("2".equals(voteStr) || "反对".equals(voteStr)) {
		        voteStr = "反对";
		    } else if ("3".equals(voteStr) || "弃权".equals(voteStr)) {
		        voteStr = "弃权";
		    } else {
		        System.out.println("非法的 voteStr 值: " + voteStr);
		        retVal = -1;
		    }

		    // 只有合法值才入库
		    if (retVal != -1) {
		        String sql = "INSERT INTO VOTES(RESULT) VALUES('" + voteStr + "')";
		        System.out.println("vote: " + voteStr);
		        retVal = DBManage.doUpdate(sql);
		    }
		}

		response.setContentType("text/plain");
		response.setCharacterEncoding("utf-8");
		PrintWriter out = response.getWriter();
		out.print("vote finished!" + retVal);
		out.flush();
		out.close();
	}

	/**
	 * Initialization of the servlet. <br>
	 *
	 * @throws ServletException if an error occurs
	 */
	public void init() throws ServletException {
		// Put your code here
	}

}

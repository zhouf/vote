package com.vote.web;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;

import com.jufeng.database.DBManage;

/**
 * 初始化数据表的创建与数据的写入
 * 应用启动时（loadOnStartup=0）读取 /WEB-INF/init.sql 并逐条执行。
 */
@WebServlet(urlPatterns = { "/install" }, loadOnStartup = 0)
public class InitServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	/**
	 * 容器在启动阶段调用 init()，此时已经可以拿到 ServletContext。
	 * 不要在构造函数里做资源初始化——那时还没有 ServletConfig/ServletContext。
	 */
	@Override
	public void init() throws ServletException {
		// "/" 表示 Web 应用根目录，WEB-INF 下的资源对客户端不可见，但服务端可读取
		InputStream is = getServletContext().getResourceAsStream("/WEB-INF/init.sql");
		if (is == null) {
			throw new ServletException("找不到初始化脚本 /WEB-INF/init.sql");
		}

		List<String> sqlList = getInitSqlList(is);

		Connection conn = DBManage.getConnection();
		if (conn == null) {
			throw new ServletException("获取数据库连接失败，无法初始化数据库");
		}
		try (Statement stmt = conn.createStatement()) {
			for (String sql : sqlList) {
				int ret = stmt.executeUpdate(sql);
				System.out.println("[" + ret + "]" + sql);
			}
		} catch (SQLException e) {
			throw new ServletException("执行 init.sql 失败", e);
		} finally {
			DBManage.closeConnection(conn);
		}
	}

	/**
	 * 逐行解析初始化脚本：跳过空行和以 # 开头的注释行，兼容行尾分号。
	 */
	public List<String> getInitSqlList(InputStream is) {
		List<String> retList = new ArrayList<String>();
		try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, "UTF-8"))) {
			String line;
			while ((line = reader.readLine()) != null) {
				line = line.trim();
				if (line.isEmpty() || line.startsWith("#")) {
					continue;
				}
				if (line.endsWith(";")) {
					line = line.substring(0, line.length() - 1).trim();
				}
				retList.add(line);
			}
		} catch (IOException e) {
			throw new RuntimeException("读取 init.sql 失败", e);
		}
		return retList;
	}
}

<%@ page language="java" import="java.util.*" pageEncoding="UTF-8"%>
<%@ page import="com.vote.util.VoteUtil" %>
<%@ page import="com.vote.entity.VoteItem" %>
<%
String path = request.getContextPath();
String basePath = request.getScheme()+"://"+request.getServerName()+":"+request.getServerPort()+path+"/";

List<VoteItem> voteList = VoteUtil.getVoteItems();
%>

<%-- 这是一个为移动端开发的投票界面 --%>
<!DOCTYPE html>
<html>
  <head>
    <base href="<%=basePath%>">
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>在线投票</title>
    <meta http-equiv="pragma" content="no-cache">
    <meta http-equiv="cache-control" content="no-cache">
    <meta http-equiv="expires" content="0">
    <link rel="stylesheet" type="text/css" href="styles.css">
  </head>

  <body>
    <div class="container">
      <h2>在线投票</h2>
      <hr/>
      <table>
        <caption>请投票</caption>
        <%for(VoteItem v : voteList){%>
        <tr>
          <td>
            <a class="btn" href="WebVote?r=<%=v.getId()%>"><%=v.getLabel()%></a>
          </td>
        </tr>
        <%}%>
      </table>
    </div>
  </body>
</html>

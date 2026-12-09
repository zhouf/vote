# votesrv

教学演示用的投票服务（Go 版本），由原 JSP + HSQLDB 应用移植而来。
数据只保存在内存中，服务重启后清零，不做持久化；无需数据库和 HTML 页面。

## 运行环境

- Go 1.21 及以上（本机验证版本为 go1.27.2）

## 运行方法

在项目目录下执行：

```bash
cd D:\path_to\votesrv

# 方式一：直接运行源码
go run . -port 8080

# 方式二：先编译再运行
go build -o votesrv.exe .
.\votesrv.exe -port 8080
```

`-port` 可省略，默认监听 `8080`。启动后控制台会打印监听地址和接口列表。

## 接口

### 1. 投票接口 `/GetVote`

GET 和 POST 均可，`r` 参数可放在查询串或表单中。

| r 取值 | 含义 |
| --- | --- |
| `1` 或 `赞成` | 赞成 |
| `2` 或 `反对` | 反对 |
| `3` 或 `弃权` | 弃权 |

响应为纯文本，与原 Java 版本一致：`vote finished!1`（成功）、`vote finished!-1`（非法取值）、`vote finished!0`（缺少参数）。
接口路径与原 JSP 版本一致，Android 客户端无需修改地址。

示例：

```bash
curl "http://127.0.0.1:8080/GetVote?r=1"
curl -X POST -d "r=2" "http://127.0.0.1:8080/GetVote"
```

### 2. 查看统计接口 `/GetResults`

返回 JSON，包含总票数和三个选项的票数（0 票的选项也会列出）。

```bash
curl "http://127.0.0.1:8080/GetResults"
```

响应示例：

```json
{"total":4,"results":[{"label":"赞成","count":2},{"label":"反对","count":1},{"label":"弃权","count":1}]}
```

## 控制台日志

每次接口被访问时，控制台都会打印一行访问日志，包含时间戳、客户端 IP、请求接口和 HTTP 方法，例如：

```
[2026-12-09 15:12:30] 客户端IP=127.0.0.1 请求接口=/GetVote 方法=GET
```

客户端经过反向代理时，优先读取 `X-Forwarded-For`、`X-Real-IP` 请求头获取真实 IP。
投票时还会额外打印投票选项或非法取值提示。

## 源码结构

- `main.go`：HTTP 路由、投票接口、统计接口、访问日志
- `store.go`：并发安全的内存投票仓库
- `go.mod`：模块定义，无第三方依赖
